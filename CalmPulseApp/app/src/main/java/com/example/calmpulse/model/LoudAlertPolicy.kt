package com.example.calmpulse.model

/**
 * Decides when to send the "it is loud" notification.
 *
 * - The noise has to stay above the threshold for the whole hold time, so one clap or a slammed door does nothing.
 *   Once above, it counts as loud until it falls [hysteresisDb] below the threshold (no flickering at the edge).
 * - While it stays loud, nothing more is sent: one notification per episode.
 * - After the environment has been calm for at least [calmHoldMs] *without interruption*, a new one is allowed.
 *   A short dip does not count as "calmed down": the episode simply continues.
 *
 * It is a pure state machine driven by timestamps, so it needs no timers and is easy to test. The threshold and
 * the hold time come with every measurement, so a new [Sensitivity] takes effect at once.
 */
class LoudAlertPolicy(private val calmHoldMs: Long, private val hysteresisDb: Float = 3f) {
    private var alertedInThisEpisode = false
    private var isLoud = false
    private var loudSince: Long? = null
    private var calmSince: Long? = null

    /** Call with every measurement. Returns true when a notification should be sent now. */
    fun shouldNotify(db: Float, thresholdDb: Float, holdMs: Long, nowMs: Long): Boolean {
        isLoud = db >= if (isLoud) thresholdDb - hysteresisDb else thresholdDb

        // A long enough calm ends the episode.
        calmSince?.let { if (nowMs - it >= calmHoldMs) alertedInThisEpisode = false }

        if (!isLoud) {
            loudSince = null
            if (calmSince == null) calmSince = nowMs
            return false
        }

        calmSince = null
        val since = loudSince ?: nowMs.also { loudSince = it }
        if (alertedInThisEpisode || nowMs - since < holdMs) return false

        alertedInThisEpisode = true
        return true
    }
}
