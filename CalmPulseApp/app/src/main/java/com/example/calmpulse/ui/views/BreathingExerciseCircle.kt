package com.example.calmpulse.ui.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.calmpulse.ui.theme.BreathingCharcoal
import com.example.calmpulse.ui.theme.BreathingPrimaryText
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.SensoryOrbGradient

/**
 * The circle of the breathing exercise: a flat, dark green circle (same look as the Home circle, see the Figma
 * reference) with the current cue in the middle. [size] is its diameter; the cue ([text]) is meant to change
 * with the breathing phase, e.g. "Breathe In... 4s".
 */
@Composable
fun BreathingExerciseCircle(
    modifier: Modifier = Modifier,
    text: String = "Breathe In... 4s",
    size: Dp = 300.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .background(SensoryOrbGradient[1], CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 32.dp),
            color = BreathingPrimaryText,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121314)
@Composable
private fun BreathingExerciseCirclePreview() {
    CalmPulseTheme {
        Box(
            modifier = Modifier.background(BreathingCharcoal).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            BreathingExerciseCircle()
        }
    }
}
