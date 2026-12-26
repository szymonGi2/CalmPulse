package com.example.calmpulse.model

import androidx.annotation.StringRes
import com.example.calmpulse.R

/**
 * How early the app reacts to noise (docs/skills/sensory-logic.md). It does not change what the main screen shows
 * ([NoiseLevel]), only when the "it is loud" notification is sent: the noise has to stay above [thresholdDb] for
 * [holdMs]. The values are a starting point and need calibration on real phones.
 */
enum class Sensitivity(@StringRes val labelRes: Int, val thresholdDb: Float, val holdMs: Long) {
    LOW(R.string.sensitivity_low, thresholdDb = 85f, holdMs = 10_000),
    MEDIUM(R.string.sensitivity_medium, thresholdDb = 75f, holdMs = 6_000),
    HIGH(R.string.sensitivity_high, thresholdDb = 65f, holdMs = 3_000);

    companion object {
        val DEFAULT = MEDIUM

        /** The stored name back to a value; anything unknown (or nothing stored yet) gives [DEFAULT]. */
        fun fromName(name: String?): Sensitivity = entries.firstOrNull { it.name == name } ?: DEFAULT
    }
}
