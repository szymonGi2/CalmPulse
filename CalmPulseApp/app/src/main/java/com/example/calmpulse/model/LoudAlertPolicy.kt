package com.example.calmpulse.model

/**
 * Decides when to send the "it is loud" notification.
 *
 * - The first time the environment becomes loud, a notification is sent.
 * - While it stays loud (also [NoiseLevel.LOUD] -> [NoiseLevel.VERY_LOUD]), nothing more is sent: one per episode.
 * - After the environment has been calm (below [NoiseLevel.LOUD]) for at least [calmHoldMs] *without interruption*,
 *   the next time it gets loud a new notification is allowed.
 * - A short dip below the threshold does not count as "calmed down": the episode simply continues.
 *
 * Unlike a plain cooldown, the time that matters is the time spent being calm, not the time since the last alert.
 * It is a pure state machine driven by timestamps, so it needs no timers and is easy to test.
 */
class LoudAlertPolicy(private val calmHoldMs: Long) {
    private var alertedInThisEpisode = false
    private var calmSince: Long? = null

    /** Call on every level change. Returns true when a notification should be sent now. */
    fun shouldNotify(level: NoiseLevel, nowMs: Long): Boolean {
        if (!level.isLoud) {
            if (calmSince == null) calmSince = nowMs
            return false
        }

        val calmForMs = calmSince?.let { nowMs - it }
        calmSince = null

        val sameEpisode = alertedInThisEpisode && (calmForMs == null || calmForMs < calmHoldMs)
        if (sameEpisode) return false

        alertedInThisEpisode = true
        return true
    }
}
