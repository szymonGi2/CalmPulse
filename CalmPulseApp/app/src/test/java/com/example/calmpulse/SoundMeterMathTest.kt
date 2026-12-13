package com.example.calmpulse

import com.example.calmpulse.model.SoundMeter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class SoundMeterMathTest {
    private val offset = SoundMeter.CALIBRATION_OFFSET_DB

    private fun sine(amplitude: Int, size: Int = 4410) =
        ShortArray(size) { (amplitude * sin(2.0 * PI * 440.0 * it / 44100.0)).toInt().toShort() }

    @Test
    fun silence_givesTheMinimum_notNaNOrInfinity() {
        val db = SoundMeter.computeDb(ShortArray(4410), 4410)
        assertEquals(SoundMeter.MIN_DB, db, 0f)
        assertFalse(db.isNaN())
    }

    @Test
    fun emptyChunk_givesTheMinimum_withoutDividingByZero() {
        assertEquals(SoundMeter.MIN_DB, SoundMeter.computeDb(ShortArray(0), 0), 0f)
        assertEquals(SoundMeter.MIN_DB, SoundMeter.computeDb(ShortArray(100), 0), 0f)
    }

    @Test
    fun negativeOrTooLargeCount_isHandledSafely() {
        val samples = sine(10_000, 100)
        assertEquals(SoundMeter.MIN_DB, SoundMeter.computeDb(samples, -5), 0f)
        // a count larger than the buffer is limited to the buffer, no ArrayIndexOutOfBounds
        val db = SoundMeter.computeDb(samples, 1_000_000)
        assertTrue(db in SoundMeter.MIN_DB..SoundMeter.MAX_DB)
    }

    @Test
    fun fullScaleSquareWave_isTheCalibrationOffset() {
        val loud = ShortArray(4410) { if (it % 2 == 0) Short.MAX_VALUE else Short.MIN_VALUE }
        assertEquals(offset, SoundMeter.computeDb(loud, loud.size), 0.5f)
    }

    @Test
    fun halvingTheAmplitude_lowersTheLevelBySixDb() {
        val a = SoundMeter.computeDb(sine(20_000), 4410)
        val b = SoundMeter.computeDb(sine(10_000), 4410)
        assertEquals(6.02f, a - b, 0.1f)
    }

    @Test
    fun resultIsAlwaysWithinTheAllowedRange() {
        val random = java.util.Random(1)
        repeat(500) {
            val samples = ShortArray(441) { (random.nextInt(65536) - 32768).toShort() }
            val db = SoundMeter.computeDb(samples, samples.size)
            assertTrue("db=$db", db in SoundMeter.MIN_DB..SoundMeter.MAX_DB)
        }
        listOf(Short.MIN_VALUE, Short.MAX_VALUE, 0.toShort(), 1.toShort(), (-1).toShort()).forEach { v ->
            val db = SoundMeter.computeDb(ShortArray(441) { v }, 441)
            assertTrue("value=$v db=$db", db in SoundMeter.MIN_DB..SoundMeter.MAX_DB && !db.isNaN())
        }
    }

    @Test
    fun louderSound_neverGivesALowerLevel() {
        var previous = -1f
        for (amplitude in listOf(1, 10, 100, 1_000, 5_000, 20_000, 32_000)) {
            val db = SoundMeter.computeDb(sine(amplitude), 4410)
            assertTrue("amplitude=$amplitude db=$db previous=$previous", db >= previous)
            previous = db
        }
    }
}
