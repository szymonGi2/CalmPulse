package com.example.calmpulse

import com.example.calmpulse.model.NoiseLevel
import org.junit.Assert.assertEquals
import org.junit.Test

// Written against NoiseLevel.minDb, so the tests keep working when the thresholds are tuned.
class NoiseLevelTest {
    private val margin = 3f // default hysteresis of NoiseLevel.resolve

    @Test
    fun fromDb_mapsEachRangeToItsLevel() {
        assertEquals(NoiseLevel.QUIET, NoiseLevel.fromDb(0f))
        NoiseLevel.entries.forEach { level ->
            assertEquals(level, NoiseLevel.fromDb(level.minDb))
            assertEquals(level, NoiseLevel.fromDb(level.minDb + 0.1f))
        }
        NoiseLevel.entries.drop(1).forEach { level ->
            assertEquals(NoiseLevel.entries[level.ordinal - 1], NoiseLevel.fromDb(level.minDb - 0.1f))
        }
        assertEquals(NoiseLevel.VERY_LOUD, NoiseLevel.fromDb(120f))
    }

    @Test
    fun thresholds_areStrictlyIncreasing() {
        NoiseLevel.entries.zipWithNext { a, b -> assert(a.minDb < b.minDb) }
    }

    @Test
    fun resolve_goesUpOnlyAfterPassingBoundaryWithMargin() {
        val boundary = NoiseLevel.MODERATE.minDb
        assertEquals(NoiseLevel.CALM, NoiseLevel.resolve(boundary + margin - 1f, NoiseLevel.CALM))
        assertEquals(NoiseLevel.MODERATE, NoiseLevel.resolve(boundary + margin, NoiseLevel.CALM))
    }

    @Test
    fun resolve_goesDownOnlyAfterDroppingBelowBoundaryWithMargin() {
        val boundary = NoiseLevel.MODERATE.minDb
        assertEquals(NoiseLevel.MODERATE, NoiseLevel.resolve(boundary - margin + 1f, NoiseLevel.MODERATE))
        assertEquals(NoiseLevel.CALM, NoiseLevel.resolve(boundary - margin - 0.1f, NoiseLevel.MODERATE))
    }

    @Test
    fun resolve_staysWhenInsideCurrentRange() {
        assertEquals(NoiseLevel.LOUD, NoiseLevel.resolve(NoiseLevel.LOUD.minDb + 5f, NoiseLevel.LOUD))
    }

    @Test
    fun isLoud_isTrueOnlyFromLoudUpwards() {
        assertEquals(false, NoiseLevel.QUIET.isLoud)
        assertEquals(false, NoiseLevel.CALM.isLoud)
        assertEquals(false, NoiseLevel.MODERATE.isLoud)
        assertEquals(true, NoiseLevel.LOUD.isLoud)
        assertEquals(true, NoiseLevel.VERY_LOUD.isLoud)
    }

    // --- robustness: values that should never happen, but must not crash the app ---

    @Test
    fun fromDb_negativeValue_doesNotCrash() {
        assertEquals(NoiseLevel.QUIET, NoiseLevel.fromDb(-1f))
        assertEquals(NoiseLevel.QUIET, NoiseLevel.fromDb(-120f))
    }

    @Test
    fun fromDb_nanAndInfinity_doNotCrash() {
        assertEquals(NoiseLevel.QUIET, NoiseLevel.fromDb(Float.NaN))
        assertEquals(NoiseLevel.QUIET, NoiseLevel.fromDb(Float.NEGATIVE_INFINITY))
        assertEquals(NoiseLevel.VERY_LOUD, NoiseLevel.fromDb(Float.POSITIVE_INFINITY))
    }

    @Test
    fun resolve_nanAndNegative_doNotCrashAndKeepOrLowerLevel() {
        assertEquals(NoiseLevel.LOUD, NoiseLevel.resolve(Float.NaN, NoiseLevel.LOUD))
        assertEquals(NoiseLevel.QUIET, NoiseLevel.resolve(-50f, NoiseLevel.CALM))
    }

    @Test
    fun resolve_neverMovesMoreThanTheMeasurementJustifies() {
        // From every level, for every measurement: the result is either the current level or the measured one.
        NoiseLevel.entries.forEach { current ->
            for (db in -10..130) {
                val result = NoiseLevel.resolve(db.toFloat(), current)
                val measured = NoiseLevel.fromDb(db.toFloat())
                assert(result == current || result == measured) { "db=$db current=$current result=$result" }
            }
        }
    }

    @Test
    fun resolve_noFlickerWhenNoiseHoversAroundABoundary() {
        // Noise jittering +-2 dB around the LOUD boundary must not make the level change back and forth.
        var level = NoiseLevel.MODERATE
        var changes = 0
        val boundary = NoiseLevel.LOUD.minDb
        repeat(200) { i ->
            val db = boundary + if (i % 2 == 0) 2f else -2f
            val next = NoiseLevel.resolve(db, level)
            if (next != level) changes++
            level = next
        }
        assertEquals(0, changes)
    }
}
