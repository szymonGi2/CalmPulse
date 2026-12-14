---
name: calmpulse-privacy-and-sensors
description: >-
  Enforces CalmPulse's 100% offline privacy guarantees, RAM-only audio pipeline,
  sensor fusion rules (proximity pocket mode, light, DataStore sensitivity), and
  gentle background notification policy. Use this skill when modifying
  SoundMeter, NoiseMonitor, NoiseMonitorService, LoudAlertPolicy, sensors,
  DataStore, AndroidManifest permissions, or Gradle dependencies.
---

# CalmPulse Privacy & Sensor Pipeline

Follow these invariants whenever touching audio, sensors, background services, persistence, permissions, or dependencies in `CalmPulseApp`. Canonical references: `docs/DECISIONS.md` (ADR-001, ADR-002, ADR-006, ADR-008..012) and `docs/skills/sensory-logic.md`.

## Hard Privacy Invariants (Enforced by `PrivacyGuardTest`)

`PrivacyGuardTest.kt` reads `AndroidManifest.xml`, `build.gradle.kts`, `gradle/libs.versions.toml`, and every `.kt` file under `src/main/java` and **fails the unit test build** if any rule is violated:

1. **100% Offline**: Never add `INTERNET`, `ACCESS_NETWORK_STATE`, `ACCESS_WIFI_STATE`, `STORAGE`, or `MEDIA` permissions, nor any network/analytics/crash-reporting/image-loading dependency (`okhttp`, `retrofit`, `ktor`, `volley`, `firebase`, `crashlytics`, `sentry`, `analytics`, `play-services`, `coil`, `glide`, etc.).
2. **Zero Disk Writes**: Never write audio or measurement data to disk (`FileOutputStream`, `FileWriter`, `openFileOutput`, `writeBytes(`, `writeText(`, `MediaRecorder(`, `setOutputFile`, `MediaMuxer`, `RandomAccessFile`, etc.).
3. **Zero `android.util.Log` Calls**: `PrivacyGuardTest.logging_neverPrintsMeasurements` forbids any `Log.d`/`v`/`i`/`w`/`e` call in `src/main/java` so sensitive measurements never leak to logcat.
4. **Manifest Component Guard**: Only `MainActivity` may have `android:exported="true"`. `NoiseMonitorService` must stay `android:exported="false"` with `android:foregroundServiceType="microphone"`.
   - Note: `PrivacyGuardTest.manifest_declaresOnlyTheExpectedPermissions` asserts an exact permission set. If adding a legitimate offline permission (e.g., `ACCESS_NOTIFICATION_POLICY` for DND), update that test explicitly and document it in an ADR.

## Audio & Background Service Rules

1. **RAM-Only Audio (`SoundMeter`, `NoiseMonitor`)**:
   - `SoundMeter.measure()` reads 44.1 kHz mono PCM16 in 100 ms chunks into a single reused buffer, computes RMS -> dBFS -> approximate dB SPL (`CALIBRATION_OFFSET_DB`), and emits only `Float` dB; release `AudioRecord` on flow cancellation.
   - `NoiseMonitor` smooths via EMA (`alpha = 0.2f`) and resolves `NoiseLevel` via `NoiseLevel.resolve()` with `3f` dB hysteresis.
   - `NoiseLevel.fromDb()` must remain a total function (negative/NaN -> `QUIET`).
2. **Explicit User Start (`NoiseMonitorService`, ADR-008, ADR-009)**:
   - App starts muted (`isListening = false`); request `RECORD_AUDIO` (and optional `POST_NOTIFICATIONS` on API 33+) only when the user taps the mute toggle.
   - Only start `NoiseMonitorService` from a visible foreground screen and verify `RECORD_AUDIO` is granted before calling `startForegroundService` (prevents Android 12+ background start crashes).
   - Service uses `START_NOT_STICKY`, stops itself via `onFinished` if the mic closes unexpectedly, and exposes a quiet `IMPORTANCE_LOW` notification with a "Stop" action.
3. **Gentle Loudness Alerts (`LoudAlertPolicy`, ADR-010, ADR-011)**:
   - Channel `loud_environment`: `IMPORTANCE_DEFAULT` (no heads-up), no sound, single short soft vibration (`longArrayOf(0, 180)`), `SoftTerracotta` accent.
   - Re-notify only after the environment stays below `NoiseLevel.LOUD` continuously for `CALM_HOLD_MS` (30 s), enforced via `LoudAlertPolicy`.

## Light, Proximity & Sensitivity Rules (`sensory-logic.md`, ADR-002)

1. **Pocket Rule**: When `Sensor.TYPE_PROXIMITY` reports near (`value < maximumRange`), unregister/disable `Sensor.TYPE_LIGHT` and rely exclusively on audio. Re-enable light analysis after a 1–2 s debounce once uncovered.
2. **Sensitivity Levels (DataStore, default `Medium`)**:
   - `Low`: ~85 dB / ~10,000 lux / ~10 s hold
   - `Medium`: ~75 dB / ~5,000 lux / ~6 s hold
   - `High`: ~65 dB / ~2,500 lux / ~3 s hold
   - Combine smoothed streams via Kotlin `Flow.combine` and require sustained threshold exceedance before alerting.

## Verification Steps

1. Run `.\gradlew.bat :app:testDebugUnitTest` from `CalmPulseApp` to verify `PrivacyGuardTest`, `NoiseLevelTest`, `LoudAlertPolicyTest`, and `SoundMeterMathTest`.
2. If microphone or sensor code changed, run `SoundMeterInstrumentedTest` on an emulator (`calmpulse-verify-and-test`) to verify mic release and zero files created.
