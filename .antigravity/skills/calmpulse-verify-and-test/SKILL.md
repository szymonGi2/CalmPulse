---
name: calmpulse-verify-and-test
description: >-
  Runs CalmPulse's JVM unit tests, Compose UI tests, instrumented microphone
  tests, and Android lint safely. Use this skill whenever verifying changes,
  running Gradle tests, or targeting an Android emulator without touching a
  connected physical phone.
---

# CalmPulse Verification & Test Runner

Run all Gradle commands from `CalmPulseApp/` (the Android project subdirectory, while repository docs live one level up in `CalmPulse/`). Reference: `docs/DECISIONS.md` (ADR-012) and `docs/PROGRESS.md`.

## Steps

1. **Run JVM Unit Tests (Fast, Always Run First)**:
   ```powershell
   .\gradlew.bat :app:testDebugUnitTest
   ```
   - Covers `NoiseLevelTest`, `LoudAlertPolicyTest`, `LoudAlertPolicyEdgeCasesTest`, `SoundMeterMathTest`, and `PrivacyGuardTest`.
   - A failure in `PrivacyGuardTest` means an offline/privacy invariant was broken (manifest permission, Gradle dependency, disk write, or `Log.*` call in `src/main/java`).

2. **Run Android Lint**:
   ```powershell
   .\gradlew.bat :app:lintDebug
   ```
   - Note (ADR-012): `@SuppressLint("InlinedApi")` on `ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE` in `NoiseMonitorService` is intentional because the constant is inlined at compile time and `ServiceCompat` ignores it below API 29.

3. **Run Compose UI & Instrumented Tests Safely**:
   - **CRITICAL**: Always inspect connected devices first and pin `ANDROID_SERIAL` to an emulator so tests never uninstall the app from a developer's physical phone:
     ```powershell
     adb devices
     $env:ANDROID_SERIAL="<emulator-id>"; .\gradlew.bat :app:connectedDebugAndroidTest
     ```
   - Covers `HomeScreenUiTest`, `CalmDownScreenUiTest`, `NavigationUiTest`, `SoundMeterInstrumentedTest` (real mic buffer range, release, zero files written), and `CalmPulseViewModelInstrumentedTest`.

4. **Check Regression Rules (ADR-012)**:
   - UI tests must assert no technical numbers on the Home screen and minimum `48.dp` touch targets.
   - Navigation tests must verify double-tap safety on both "Calm Me Down Now" and exit/back actions.
   - If you fixed a bug, add a unit or Compose UI regression test covering it and verify it fails when the fix is reverted.
