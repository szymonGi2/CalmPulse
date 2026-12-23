package com.example.calmpulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the privacy promises of the app (ADR-001, CLAUDE.md): 100% offline, audio never stored or sent.
 * These tests read the project files, so they fail the build if someone adds a network permission, a network or
 * analytics library, or code that writes audio to disk.
 */
class PrivacyGuardTest {
    // Unit tests run with the module directory (app/) as the working directory.
    private val module = File(".").absoluteFile.let { if (File(it, "src/main").exists()) it else File(it, "app") }
    private val manifest = File(module, "src/main/AndroidManifest.xml").readText()
    private val mainSources = File(module, "src/main/java").walkTopDown().filter { it.extension == "kt" }.toList()

    private val declaredPermissions = Regex("""<uses-permission\s+android:name="([^"]+)"""")
        .findAll(manifest).map { it.groupValues[1] }.toSet()

    @Test
    fun sourcesAreFound() {
        assertTrue("main sources not found in $module", mainSources.size >= 5)
    }

    @Test
    fun manifest_hasNoNetworkPermission() {
        val network = declaredPermissions.filter {
            it.endsWith("INTERNET") || it.endsWith("ACCESS_NETWORK_STATE") || it.endsWith("ACCESS_WIFI_STATE")
        }
        assertTrue("network permissions declared: $network", network.isEmpty())
    }

    @Test
    fun manifest_declaresOnlyTheExpectedPermissions() {
        val expected = setOf(
            "android.permission.RECORD_AUDIO",
            "android.permission.FOREGROUND_SERVICE",
            "android.permission.FOREGROUND_SERVICE_MICROPHONE",
            "android.permission.POST_NOTIFICATIONS",
            "android.permission.VIBRATE", // gentle vibration in quiet mode; no data access
            "android.permission.ACCESS_COARSE_LOCATION", // for the quiet places; the app never reads it (ADR-024)
        )
        assertEquals("unexpected permissions: ${declaredPermissions - expected}", expected, declaredPermissions)
    }

    @Test
    fun sources_neverReadTheLocation() {
        // The permission is only asked for; finding places is done by the map app (ADR-024).
        val forbidden = listOf(
            "requestLocationUpdates", "getLastKnownLocation", "getCurrentLocation", "requestSingleUpdate",
            "LocationListener",
        )
        assertNoneOf(forbidden)
    }

    @Test
    fun manifest_noStoragePermissions() {
        assertFalse(declaredPermissions.any { it.contains("STORAGE") || it.contains("MEDIA") })
    }

    @Test
    fun manifest_serviceIsNotExportedAndIsAMicrophoneService() {
        val service = Regex("""<service[^>]*>""").find(manifest)?.value ?: error("no <service> in the manifest")
        assertTrue("service must not be exported: $service", service.contains("""android:exported="false""""))
        assertTrue(service.contains("""android:foregroundServiceType="microphone""""))
    }

    @Test
    fun manifest_onlyTheLauncherActivityIsExported() {
        val exported = Regex("""<(activity|service|receiver|provider)[^>]*android:exported="true"[^>]*>""")
            .findAll(manifest).map { it.value }.toList()
        assertEquals("exported components: $exported", 1, exported.size)
        assertTrue(exported.single().startsWith("<activity"))
        assertFalse(manifest.contains("usesCleartextTraffic=\"true\""))
        assertFalse(manifest.contains("android:debuggable=\"true\""))
    }

    @Test
    fun sources_doNotUseNetworkApis() {
        val forbidden = listOf("java.net.", "javax.net.", "okhttp", "retrofit", "HttpURLConnection", "WebView", "ktor")
        assertNoneOf(forbidden)
    }

    @Test
    fun sources_doNotWriteAudioOrAnythingToDisk() {
        val forbidden = listOf(
            "FileOutputStream", "FileWriter", "openFileOutput", "writeBytes(", "writeText(",
            "MediaRecorder(", "setOutputFile", "MediaMuxer", "getExternalStorage", "RandomAccessFile",
        )
        assertNoneOf(forbidden)
    }

    @Test
    fun dependencies_haveNoNetworkAnalyticsOrCrashReportingLibraries() {
        val gradle = File(module, "build.gradle.kts").readText() +
            File(module, "../gradle/libs.versions.toml").readText()
        val forbidden = listOf(
            "okhttp", "retrofit", "ktor", "volley", "firebase", "crashlytics", "sentry", "analytics",
            "play-services", "bugsnag", "appcenter", "mixpanel", "amplitude", "coil", "glide",
        )
        val found = forbidden.filter { gradle.contains(it, ignoreCase = true) }
        assertTrue("forbidden dependencies: $found", found.isEmpty())
    }

    @Test
    fun logging_neverPrintsMeasurements() {
        // Debug logs with dB values or audio would leak sensitive information into logcat.
        val offenders = mainSources.filter { Regex("""\bLog\.[dviwe]\(""").containsMatchIn(it.readText()) }
        assertTrue("Log calls in: ${offenders.map { it.name }}", offenders.isEmpty())
    }

    private fun assertNoneOf(forbidden: List<String>) {
        val hits = mainSources.flatMap { file ->
            val text = file.readText()
            forbidden.filter { text.contains(it) }.map { "${file.name}: $it" }
        }
        assertTrue("forbidden API usage: $hits", hits.isEmpty())
    }
}
