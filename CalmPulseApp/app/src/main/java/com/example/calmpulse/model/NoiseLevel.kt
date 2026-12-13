package com.example.calmpulse.model

/**
 * Fixed noise levels, from quietest to loudest.
 *
 * [minDb] is the lower bound (inclusive) of the level in dB (approximate SPL, to be calibrated on a real device).
 * [sizeFactor] is the blob size relative to its maximum (the largest blob is [VERY_LOUD]).
 *
 * The thresholds are independent from the user's sensitivity setting (Low / Medium / High); sensitivity decides
 * when the app *reacts*, the level only describes how loud the environment is.
 */
enum class NoiseLevel(
    val title: String,
    val soundLabel: String,
    val minDb: Float,
    val sizeFactor: Float,
) {
    QUIET(title = "Quiet Environment", soundLabel = "Very low", minDb = 0f, sizeFactor = 0.74f),
    CALM(title = "Calm Environment", soundLabel = "Low", minDb = 35f, sizeFactor = 0.82f),
    MODERATE(title = "Lively Environment", soundLabel = "Moderate", minDb = 55f, sizeFactor = 0.90f),
    LOUD(title = "Loud Environment", soundLabel = "High", minDb = 70f, sizeFactor = 0.96f),
    VERY_LOUD(title = "Very Loud Environment", soundLabel = "Very high", minDb = 85f, sizeFactor = 1.00f);

    companion object {
        /** Maps a measured level in dB to the matching [NoiseLevel]. */
        fun fromDb(db: Float): NoiseLevel = entries.last { db >= it.minDb }
    }
}
