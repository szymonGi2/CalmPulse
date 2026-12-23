package com.example.calmpulse.model

import androidx.annotation.StringRes

/**
 * What the breathing circle says. Kept as data (not as a ready sentence) so the screen can translate it and the
 * text follows the system language.
 */
sealed interface BreathingText {
    /** Before the exercise: "Guided Breathing". */
    data object Idle : BreathingText

    /** The 3, 2, 1 before the exercise starts. */
    data class Countdown(val seconds: Int) : BreathingText

    /** "Breathe in... 4s" - [labelRes] is a string that takes the number of seconds as its only argument. */
    data class Phase(@StringRes val labelRes: Int, val seconds: Int) : BreathingText

    /** The confirmation after the last cycle. */
    data object Done : BreathingText
}
