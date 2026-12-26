package com.example.calmpulse

import com.example.calmpulse.model.LoudAlertPolicy
import com.example.calmpulse.model.Sensitivity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SensitivityTest {

    /** Feeds a steady level every 100 ms and returns when the notification came (null: never). */
    private fun firstAlertMs(sensitivity: Sensitivity, db: Float, durationMs: Long = 60_000): Long? {
        val policy = LoudAlertPolicy(30_000)
        return (0..durationMs step 100).firstOrNull {
            policy.shouldNotify(db, sensitivity.thresholdDb, sensitivity.holdMs, it)
        }
    }

    @Test
    fun theDefaultIsMedium_alsoForAnUnknownStoredValue() {
        assertEquals(Sensitivity.MEDIUM, Sensitivity.DEFAULT)
        assertEquals(Sensitivity.MEDIUM, Sensitivity.fromName(null))
        assertEquals(Sensitivity.MEDIUM, Sensitivity.fromName("nonsense"))
        Sensitivity.entries.forEach { assertEquals(it, Sensitivity.fromName(it.name)) }
    }

    @Test
    fun higherSensitivity_reactsToQuieterNoise_andSooner() {
        val (low, medium, high) = Sensitivity.entries
        assertTrue(low.thresholdDb > medium.thresholdDb && medium.thresholdDb > high.thresholdDb)
        assertTrue(low.holdMs > medium.holdMs && medium.holdMs > high.holdMs)
    }

    @Test
    fun theSameNoise_alertsOnlyWhereTheSensitivityAsksForIt() {
        assertEquals(3_000L, firstAlertMs(Sensitivity.HIGH, db = 70f))
        assertEquals(null, firstAlertMs(Sensitivity.MEDIUM, db = 70f))
        assertEquals(6_000L, firstAlertMs(Sensitivity.MEDIUM, db = 80f))
        assertEquals(null, firstAlertMs(Sensitivity.LOW, db = 80f))
        assertEquals(10_000L, firstAlertMs(Sensitivity.LOW, db = 90f))
    }

    @Test
    fun aShortBang_doesNothing() {
        val policy = LoudAlertPolicy(30_000)
        assertFalse(policy.shouldNotify(95f, 75f, 6_000, 0))
        assertFalse(policy.shouldNotify(95f, 75f, 6_000, 500))
        assertFalse(policy.shouldNotify(40f, 75f, 6_000, 1_000))
        assertFalse(policy.shouldNotify(95f, 75f, 6_000, 6_500)) // the hold starts again
    }

    @Test
    fun aSmallDipUnderTheLimit_doesNotRestartTheHold_butABiggerOneDoes() {
        val small = LoudAlertPolicy(30_000)
        assertFalse(small.shouldNotify(76f, 75f, 6_000, 0))
        assertFalse(small.shouldNotify(73f, 75f, 6_000, 3_000))
        assertTrue(small.shouldNotify(76f, 75f, 6_000, 6_000))

        val big = LoudAlertPolicy(30_000)
        assertFalse(big.shouldNotify(76f, 75f, 6_000, 0))
        assertFalse(big.shouldNotify(71f, 75f, 6_000, 3_000))
        assertFalse(big.shouldNotify(76f, 75f, 6_000, 6_000))
    }

    @Test
    fun choosingAHigherSensitivityWhileItIsNoisy_takesEffectAtOnce() {
        val policy = LoudAlertPolicy(30_000)
        assertFalse(policy.shouldNotify(70f, 85f, 10_000, 0)) // Low: not loud
        assertFalse(policy.shouldNotify(70f, 65f, 3_000, 1_000)) // switched to High
        assertTrue(policy.shouldNotify(70f, 65f, 3_000, 4_000))
    }
}
