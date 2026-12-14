package com.example.calmpulse.ui.views

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.EnvironmentalDetails
import com.example.calmpulse.ui.theme.HomeCharcoal
import com.example.calmpulse.ui.theme.LoudOrbGradient
import com.example.calmpulse.ui.theme.ModerateOrbGradient
import com.example.calmpulse.ui.theme.QuietOrbGradient
import com.example.calmpulse.ui.theme.SensoryOrbGradient
import com.example.calmpulse.ui.theme.SensoryStatus
import com.example.calmpulse.ui.theme.VeryLoudOrbGradient

/** Slow and smooth on purpose - no sudden changes (docs/skills/autism-ux-guidelines.md). */
private const val TRANSITION_MS = 1_800

private val NoiseLevel.circleColor: Color
    get() = when (this) {
        NoiseLevel.QUIET -> QuietOrbGradient[1]
        NoiseLevel.CALM -> SensoryOrbGradient[1]
        NoiseLevel.MODERATE -> ModerateOrbGradient[1]
        NoiseLevel.LOUD -> LoudOrbGradient[1]
        NoiseLevel.VERY_LOUD -> VeryLoudOrbGradient[1]
    }

/**
 * A plain circle with the sensory status inside. Its **size and color follow the noise [level]**: quiet is small
 * and cool, loud is large and warm. [size] is the diameter of the largest circle ([NoiseLevel.VERY_LOUD]); the
 * layout always reserves that space, so nothing around the circle moves when the level changes.
 */
@Composable
fun NoiseCircle(
    modifier: Modifier = Modifier,
    level: NoiseLevel = NoiseLevel.CALM,
    title: String = level.title,
    details: String = "Sound: ${level.soundLabel}",
    size: Dp = 300.dp,
) {
    val diameter by animateDpAsState(size * level.sizeFactor, tween(TRANSITION_MS, easing = FastOutSlowInEasing), label = "size")
    val color by animateColorAsState(level.circleColor, tween(TRANSITION_MS, easing = FastOutSlowInEasing), label = "color")

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier.size(diameter).background(color, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.widthIn(max = diameter * 0.76f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = SensoryStatus,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodyMedium,
                    color = EnvironmentalDetails,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

internal class NoiseLevelPreviewProvider : PreviewParameterProvider<NoiseLevel> {
    override val values = NoiseLevel.entries.asSequence()
}

/** One preview per noise level. */
@Preview(showBackground = true, backgroundColor = 0xFF181A1B)
@Composable
private fun NoiseCirclePreview(@PreviewParameter(NoiseLevelPreviewProvider::class) level: NoiseLevel) {
    CalmPulseTheme {
        Box(
            modifier = Modifier.background(HomeCharcoal).padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            NoiseCircle(level = level)
        }
    }
}
