package com.example.calmpulse

import com.example.calmpulse.model.LoudAlertPolicy
import com.example.calmpulse.model.NoiseLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The loud / calm episodes on their own: a 70 dB limit and no hold time. */
private fun LoudAlertPolicy.shouldNotify(level: NoiseLevel, nowMs: Long) =
    shouldNotify(db = level.minDb + 1f, thresholdDb = 70f, holdMs = 0, nowMs = nowMs)

private val NoiseLevel.isLoud get() = minDb >= NoiseLevel.LOUD.minDb

class LoudAlertPolicyEdgeCasesTest {

    @Test
    fun neverNotifiesWhileTheEnvironmentIsNotLoud() {
        val policy = LoudAlertPolicy(30_000)
        NoiseLevel.entries.filter { !it.isLoud }.forEach {
            assertFalse(policy.shouldNotify(it, 0))
        }
    }

    @Test
    fun calmExactlyAtTheHoldBoundary_countsAsCalmedDown() {
        val policy = LoudAlertPolicy(30_000)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 1_000))
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 31_000)) // exactly 30 s of calm
    }

    @Test
    fun calmJustShortOfTheHold_doesNotCount() {
        val policy = LoudAlertPolicy(30_000)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 1_000))
        assertFalse(policy.shouldNotify(NoiseLevel.LOUD, 30_999))
    }

    @Test
    fun zeroHold_allowsEveryNewLoudEpisode() {
        val policy = LoudAlertPolicy(0)
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 0))
        assertFalse(policy.shouldNotify(NoiseLevel.CALM, 1))
        assertTrue(policy.shouldNotify(NoiseLevel.LOUD, 2))
    }

    @Test
    fun longNight_ofRandomNoise_neverSendsMoreThanOneAlertPerCalmPeriod() {
        // Simulates 24 h of noise levels changing every 5 s and counts the alerts. Each alert must be preceded
        // by at least 30 s of uninterrupted calm (except the very first one).
        val hold = 30_000L
        val policy = LoudAlertPolicy(hold)
        val random = java.util.Random(42)
        var now = 0L
        var calmSince: Long? = null
        var alerts = 0
        repeat(24 * 3600 / 5) {
            now += 5_000
            val level = NoiseLevel.entries[random.nextInt(NoiseLevel.entries.size)]
            val notified = policy.shouldNotify(level, now)
            if (!level.isLoud) {
                if (calmSince == null) calmSince = now
            } else {
                if (notified) {
                    alerts++
                    if (alerts > 1) {
                        val calmFor = calmSince?.let { now - it } ?: -1L
                        assertTrue("alert $alerts after only $calmFor ms of calm", calmFor >= hold)
                    }
                }
                calmSince = null
            }
        }
        assertTrue("at least one alert is expected", alerts >= 1)
        println("24 h simulation: $alerts alerts")
    }

    @Test
    fun steadyLoudForHours_sendsExactlyOneAlert() {
        val policy = LoudAlertPolicy(30_000)
        var alerts = 0
        for (i in 0 until 8 * 3600) { // 8 hours, one reading per second
            if (policy.shouldNotify(NoiseLevel.VERY_LOUD, i * 1_000L)) alerts++
        }
        assertEquals(1, alerts)
    }
}
