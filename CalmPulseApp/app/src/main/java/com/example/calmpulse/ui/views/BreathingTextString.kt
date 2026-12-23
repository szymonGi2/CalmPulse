package com.example.calmpulse.ui.views

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.calmpulse.R
import com.example.calmpulse.model.BreathingText

/** The words for the breathing circle, in the language of the system. */
@Composable
fun BreathingText.asString(): String = when (this) {
    BreathingText.Idle -> stringResource(R.string.breathing_idle)
    is BreathingText.Countdown -> seconds.toString()
    is BreathingText.Phase -> stringResource(labelRes, seconds)
    BreathingText.Done -> stringResource(R.string.breathing_done)
}
