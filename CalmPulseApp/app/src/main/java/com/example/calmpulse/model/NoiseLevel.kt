package com.example.calmpulse.model

import androidx.annotation.StringRes
import com.example.calmpulse.R

/**
 * Fixed noise levels, from quietest to loudest.
 *
 * [minDb] is the lower bound (inclusive) of the level in dB (approximate SPL, to be calibrated on a real device).
 * [sizeFactor] is the circle size relative to its maximum (the largest circle is [VERY_LOUD]).
 *
 * The thresholds are independent from the user's sensitivity setting (Low / Medium / High); sensitivity decides
 * when the app *reacts*, the level only describes how loud the environment is.
 *
 * [titleRes] and [soundLabelRes] are string resources (translated), never literal texts.
 */
enum class NoiseLevel(
    @StringRes val titleRes: Int,
    @StringRes val soundLabelRes: Int,
    val minDb: Float,
    val sizeFactor: Float,
) {
    QUIET(titleRes = R.string.noise_quiet_title, soundLabelRes = R.string.noise_quiet_sound, minDb = 0f, sizeFactor = 0.74f),
    CALM(titleRes = R.string.noise_calm_title, soundLabelRes = R.string.noise_calm_sound, minDb = 35f, sizeFactor = 0.82f),
    MODERATE(titleRes = R.string.noise_moderate_title, soundLabelRes = R.string.noise_moderate_sound, minDb = 55f, sizeFactor = 0.90f),
    LOUD(titleRes = R.string.noise_loud_title, soundLabelRes = R.string.noise_loud_sound, minDb = 70f, sizeFactor = 0.96f),
    VERY_LOUD(titleRes = R.string.noise_loud_title, soundLabelRes = R.string.noise_loud_sound, minDb = 85f, sizeFactor = 1.00f);

    /** True from [LOUD] upwards - the levels that trigger the "it is loud" notification. */
    val isLoud: Boolean get() = ordinal >= LOUD.ordinal

    companion object {
        /**
         * Maps a measured level in dB to the matching [NoiseLevel]. Total function: values below the first
         * threshold (negative) and NaN give [QUIET], so a broken measurement can never crash the app.
         */
        fun fromDb(db: Float): NoiseLevel = entries.lastOrNull { db >= it.minDb } ?: QUIET

        /**
         * Like [fromDb], but with hysteresis: the level changes only after [db] moves [hysteresisDb] past the
         * boundary. This stops the level (and the circle) flickering when the noise hovers around a threshold.
         */
        fun resolve(db: Float, current: NoiseLevel, hysteresisDb: Float = 3f): NoiseLevel {
            val candidate = fromDb(db)
            return when {
                candidate.ordinal > current.ordinal ->
                    if (db >= candidate.minDb + hysteresisDb) candidate else current
                candidate.ordinal < current.ordinal ->
                    if (db < current.minDb - hysteresisDb) candidate else current
                else -> current
            }
        }
    }
}
