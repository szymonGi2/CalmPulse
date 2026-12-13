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
}
