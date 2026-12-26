package com.example.calmpulse

import com.example.calmpulse.model.LoudAlertPolicy
import com.example.calmpulse.model.NoiseLevel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The loud / calm episodes on their own: a 70 dB limit and no hold time. */
private fun LoudAlertPolicy.shouldNotify(level: NoiseLevel, nowMs: Long) =
    shouldNotify(db = level.minDb + 1f, thresholdDb = 70f, holdMs = 0, nowMs = nowMs)

class LoudAlertPolicyTest {
    private val hold = 30_000L

    @Test
    fun firstLoudLevel_notifies() {
        val policy = LoudAlertPolicy(hold)
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 0))
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 1_000))
    }

    @Test
    fun staysLoud_notifiesOnlyOnce() {
        val policy = LoudAlertPolicy(hold)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.VERY_LOUD, 10_000))
        assertFalse(policy.shouldNotify(NoiseLevel.LOUD, 600_000))
    }

    @Test
    fun shortDipBelowThreshold_doesNotCountAsCalmedDown() {
        val policy = LoudAlertPolicy(hold)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.MODERATE, 5_000))
        assertFalse(policy.shouldNotify(NoiseLevel.LOUD, 15_000)) // calm for only 10 s
    }

    @Test
    fun calmForLongEnough_thenLoudAgain_notifiesAgain() {
        val policy = LoudAlertPolicy(hold)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.MODERATE, 5_000))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 20_000)) // still calm, calmSince stays at 5 s
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 40_000)) // calm for 35 s >= 30 s
    }

    @Test
    fun afterNewAlert_nextEpisodeNeedsFullCalmPeriodAgain() {
        val policy = LoudAlertPolicy(hold)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 1_000))
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 40_000))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 41_000))
        assertFalse(policy.shouldNotify(NoiseLevel.LOUD, 50_000)) // calm for only 9 s
    }
}
