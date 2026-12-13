package com.example.calmpulse

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.SoundMeter
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Before
import org.junit.Test
import java.io.File

/** Runs the real microphone path on a device/emulator and checks the privacy promises at run time. */
class SoundMeterInstrumentedTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context: Context = instrumentation.targetContext

    @Before
    fun grantMicrophone() {
        instrumentation.uiAutomation.grantRuntimePermission(context.packageName, Manifest.permission.RECORD_AUDIO)
        assumeTrue(
            "no RECORD_AUDIO permission",
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    private fun measure(count: Int): List<Float> = runBlocking {
        withTimeout(15_000) { SoundMeter().measure().take(count).toList() }
    }

    @Test
    fun emitsValidDbValues() {
        val values = try { measure(5) } catch (e: IllegalStateException) {
            assumeTrue("no usable microphone on this device: ${e.message}", false); return
        }
        assertEquals(5, values.size)
        assertTrue("values: $values", values.all { !it.isNaN() && it in 0f..120f })
    }

    @Test
    fun releasesTheMicrophone_soItCanBeOpenedAgainAndAgain() {
        try { measure(2) } catch (e: IllegalStateException) {
            assumeTrue("no usable microphone on this device: ${e.message}", false); return
        }
        repeat(5) { assertEquals(2, measure(2).size) } // fails if a previous AudioRecord was not released
    }

    /** ADR-001: the audio is analysed in RAM only. Measuring must not leave any file behind. */
    @Test
    fun measuring_writesNothingToStorage() {
        val before = snapshot()
        try { measure(10) } catch (e: IllegalStateException) {
            assumeTrue("no usable microphone on this device: ${e.message}", false); return
        }
        assertEquals("files changed while measuring", before, snapshot())
    }

    private fun snapshot(): Map<String, Long> {
        val roots = listOfNotNull(
            context.filesDir, context.cacheDir, context.codeCacheDir, context.noBackupFilesDir,
            context.getExternalFilesDir(null), context.externalCacheDir,
        )
        return roots.flatMap { root ->
            root.walkTopDown().filter { it.isFile }.map { it.absolutePath to it.length() }.toList()
        }.toMap()
    }
}
