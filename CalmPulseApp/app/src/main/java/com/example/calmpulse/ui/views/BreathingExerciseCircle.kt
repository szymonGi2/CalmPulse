package com.example.calmpulse.ui.views

import com.example.calmpulse.R
import androidx.compose.ui.res.stringResource
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.calmColors

/**
 * The breathing guide from the first Figma mock-up: a filled core with a light rim and two thin rings around it
 * (all concentric, in the theme's ring color), with the current cue ([text]) in the middle, e.g. "Breathe In... 4s".
 *
 * The circles "breathe": [breathScale] is the target size, 0 = small (lungs empty), 1 = large (lungs full). Every
 * change is animated over [animationMillis], so the ViewModel only says *where to go and how long it takes*
 * (inhale: 1f over 4 s, exhale: 0f over its length) and the circles grow and shrink smoothly in that time.
 *
 * [size] is the diameter of the largest state; the layout always reserves that much space, so nothing around
 * the circles moves while they breathe.
 *
 * With [singleLine] (a breathing phase such as "Hold... 3 s") the text stays in one line and gets a smaller font
 * when a language needs more room, so the seconds never drop to a line of their own.
 */
@Composable
fun BreathingExerciseCircle(
    modifier: Modifier = Modifier,
    text: String,
    size: Dp = 300.dp,
    breathScale: Float = 0f,
    animationMillis: Int = 600,
    singleLine: Boolean = false,
) {
    val scale by animateFloatAsState(
        targetValue = breathScale.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = animationMillis, easing = FastOutSlowInEasing),
        label = "breathScale"
    )

    val colors = MaterialTheme.calmColors

    // Outer ring diameter: 80% of [size] when empty, 100% when full. Proportions of the rings as in Figma.
    val outer = size * (MIN_SCALE + (1f - MIN_SCALE) * scale)
    val middle = outer * 0.92f
    val core = outer * CORE_RATIO

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(outer)
                .background(colors.ring.copy(alpha = 0.05f), CircleShape)
                .border(1.dp, colors.ring.copy(alpha = 0.25f), CircleShape)
        )
        Box(
            Modifier
                .size(middle)
                .background(colors.ring.copy(alpha = 0.08f), CircleShape)
                .border(1.dp, colors.ring.copy(alpha = 0.35f), CircleShape)
        )
        Box(
            modifier = Modifier
                .size(core)
                .background(Brush.verticalGradient(colors.breathingCoreGradient), CircleShape)
                .border(1.dp, colors.breathingRim.copy(alpha = 0.6f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val style = MaterialTheme.typography.headlineLarge
            Text(
                text = text,
                // The width follows the smallest core, not the breathing one, so the font size never changes mid-phase.
                modifier = Modifier.width(size * MIN_SCALE * CORE_RATIO * TEXT_WIDTH_RATIO),
                color = colors.textPrimary,
                style = style,
                textAlign = TextAlign.Center,
                maxLines = if (singleLine) 1 else Int.MAX_VALUE,
                autoSize = if (singleLine) {
                    TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = style.fontSize)
                } else {
                    null
                }
            )
        }
    }
}

private const val MIN_SCALE = 0.8f
private const val CORE_RATIO = 0.8f
private const val TEXT_WIDTH_RATIO = 0.9f

@Preview(name = "Empty (start / after exhale)", showBackground = true)
@Preview(name = "Empty, dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun BreathingExerciseCircleEmptyPreview() {
    CalmPulseTheme {
        Box(Modifier.background(MaterialTheme.calmColors.background).padding(24.dp), contentAlignment = Alignment.Center) {
            BreathingExerciseCircle(text = stringResource(R.string.breathing_idle), breathScale = 0f)
        }
    }
}

@Preview(name = "Full (after inhale)", showBackground = true)
@Preview(name = "Full, dark", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun BreathingExerciseCircleFullPreview() {
    CalmPulseTheme {
        Box(Modifier.background(MaterialTheme.calmColors.background).padding(24.dp), contentAlignment = Alignment.Center) {
            BreathingExerciseCircle(text = stringResource(R.string.breathing_hold, 4), breathScale = 1f, singleLine = true)
        }
    }
}
