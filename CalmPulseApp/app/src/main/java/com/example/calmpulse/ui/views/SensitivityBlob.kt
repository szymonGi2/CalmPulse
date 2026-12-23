package com.example.calmpulse.ui.views

import android.provider.Settings
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.theme.LightOrbTint
import com.example.calmpulse.ui.theme.calmColors
import com.example.calmpulse.ui.theme.LoudOrbGradient
import com.example.calmpulse.ui.theme.LoudOrbHalo
import com.example.calmpulse.ui.theme.LoudOrbOutline
import com.example.calmpulse.ui.theme.ModerateOrbGradient
import com.example.calmpulse.ui.theme.ModerateOrbHalo
import com.example.calmpulse.ui.theme.ModerateOrbOutline
import com.example.calmpulse.ui.theme.MutedSage
import com.example.calmpulse.ui.theme.QuietOrbGradient
import com.example.calmpulse.ui.theme.QuietOrbHalo
import com.example.calmpulse.ui.theme.QuietOrbOutline
import com.example.calmpulse.ui.theme.SageHalo
import com.example.calmpulse.ui.theme.SensoryOrbGradient
import com.example.calmpulse.ui.theme.VeryLoudOrbGradient
import com.example.calmpulse.ui.theme.VeryLoudOrbHalo
import com.example.calmpulse.ui.theme.VeryLoudOrbOutline
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import androidx.compose.ui.res.stringResource
import com.example.calmpulse.R

// Calm, subtle motion only (see docs/skills/autism-ux-guidelines.md): one full morph cycle takes 11 s.
private const val MORPH_CYCLE_MS = 11_000
private const val PULSE_CYCLE_MS = 4_500

// Switching between noise levels is deliberately slow and smooth - no sudden jumps.
private const val LEVEL_TRANSITION_MS = 1_800

// Base radius of each control point (1.0 = full radius) - makes the shape organic rather than round.
private val BASE_RADII = floatArrayOf(1.00f, 0.90f, 0.97f, 0.88f, 0.98f, 0.92f, 0.86f)

// How many whole oscillations each point does per morph cycle (integers -> seamless loop) and its phase.
private val FREQUENCIES = intArrayOf(1, 2, 1, 3, 2, 1, 2)
private val PHASES = floatArrayOf(0.00f, 0.15f, 0.40f, 0.65f, 0.25f, 0.80f, 0.50f)

private const val MORPH_AMPLITUDE = 0.06f
private const val SHAPE_PADDING = 1f + MORPH_AMPLITUDE

/** Colors of the blob for a given noise level. */
internal data class BlobColors(
    val gradient: List<Color>,
    val halo: Color,
    val outline: Color,
)

/**
 * Orb colors of a noise level. In light mode the dark orbs are blended with a light tint: the hue of each level
 * stays (cool -> sage -> olive -> terracotta), but the orb is soft and light so that dark text is readable on it.
 */
internal fun blobColorsFor(level: NoiseLevel, light: Boolean): BlobColors {
    val dark = when (level) {
        NoiseLevel.QUIET -> BlobColors(QuietOrbGradient, QuietOrbHalo, QuietOrbOutline)
        NoiseLevel.CALM -> BlobColors(SensoryOrbGradient, SageHalo, MutedSage)
        NoiseLevel.MODERATE -> BlobColors(ModerateOrbGradient, ModerateOrbHalo, ModerateOrbOutline)
        NoiseLevel.LOUD -> BlobColors(LoudOrbGradient, LoudOrbHalo, LoudOrbOutline)
        NoiseLevel.VERY_LOUD -> BlobColors(VeryLoudOrbGradient, VeryLoudOrbHalo, VeryLoudOrbOutline)
    }
    if (!light) return dark
    return BlobColors(
        gradient = dark.gradient.map { lerp(it, LightOrbTint, LIGHT_ORB_BLEND) },
        halo = dark.halo,
        outline = lerp(dark.outline, Color.Black, 0.35f) // a darker line is needed to show on a light background
    )
}

/** How much of [LightOrbTint] is mixed into the dark orb colors in light mode. */
internal const val LIGHT_ORB_BLEND = 0.70f

@Composable
private fun animatedColor(target: Color): State<Color> =
    animateColorAsState(target, tween(LEVEL_TRANSITION_MS, easing = FastOutSlowInEasing), label = "blobColor")

/**
 * Organic, slowly morphing blob with the sensory status inside.
 *
 * The blob's **size and color follow the [level]** of the surrounding noise: quiet is small and cool, loud is
 * large and warm. Changes between levels are animated slowly. [size] is the diameter of the largest blob
 * ([NoiseLevel.VERY_LOUD]).
 *
 * Honors the system "remove animations" setting: with animations off, the blob does not move.
 */
@Composable
fun SensitivityBlob(
    modifier: Modifier = Modifier,
    level: NoiseLevel = NoiseLevel.CALM,
    title: String = stringResource(level.titleRes),
    details: String = stringResource(R.string.noise_sound_format, stringResource(level.soundLabelRes)),
    size: Dp = 300.dp,
) {
    val context = LocalContext.current
    val animationsEnabled = remember {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) != 0f
    }

    // Level-dependent size and colors (animated when the level changes).
    val levelScale by animateFloatAsState(
        targetValue = level.sizeFactor,
        animationSpec = tween(LEVEL_TRANSITION_MS, easing = FastOutSlowInEasing),
        label = "levelScale"
    )
    val colors = blobColorsFor(level, MaterialTheme.calmColors.isLight)
    val fill0 = animatedColor(colors.gradient[0])
    val fill1 = animatedColor(colors.gradient[1])
    val fill2 = animatedColor(colors.gradient[2])
    val fill3 = animatedColor(colors.gradient[3])
    val halo = animatedColor(colors.halo)
    val outline = animatedColor(colors.outline)

    val transition = rememberInfiniteTransition(label = "sensitivityBlob")
    val morph = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(MORPH_CYCLE_MS, easing = LinearEasing)),
        label = "morph"
    )
    // Gentle "breathing" of halo and size; reverses so there is no jump at the loop point.
    val pulse = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(PULSE_CYCLE_MS, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Read state only inside the draw scope -> animation redraws without recomposing.
            val t = if (animationsEnabled) morph.value else 0f
            val p = if (animationsEnabled) pulse.value else 0f

            val center = Offset(this.size.width / 2f, this.size.height / 2f)
            val radius = min(this.size.width, this.size.height) / 2f / SHAPE_PADDING *
                levelScale * (1f + 0.025f * p)

            val path = blobPath(center, radius, t)

            // Soft halo around the orb.
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(halo.value.copy(alpha = 0.20f + 0.08f * p), Color.Transparent),
                    center = center,
                    radius = radius * 1.55f
                ),
                radius = radius * 1.55f,
                center = center
            )

            // Layered fill: lighter at the top-left, darker towards the bottom.
            drawPath(
                path = path,
                brush = Brush.linearGradient(
                    colors = listOf(fill0.value, fill1.value, fill2.value, fill3.value),
                    start = Offset(center.x - radius * 0.6f, center.y - radius),
                    end = Offset(center.x + radius * 0.4f, center.y + radius)
                )
            )

            // Thin outline.
            drawPath(
                path = path,
                color = outline.value.copy(alpha = 0.45f),
                style = Stroke(width = 1.dp.toPx())
            )
        }

        // Keep the text inside the blob: its width follows the blob size.
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.widthIn(max = size * levelScale * 0.76f)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.calmColors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = details,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.calmColors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/** Closed smooth curve (Catmull-Rom converted to cubic Beziers) through radially distributed, animated points. */
private fun blobPath(center: Offset, radius: Float, t: Float): Path {
    val n = BASE_RADII.size
    val points = List(n) { i ->
        val angle = 2f * PI.toFloat() * i / n - PI.toFloat() / 2f
        val wobble = sin(2f * PI.toFloat() * (FREQUENCIES[i] * t + PHASES[i]))
        val r = radius * (BASE_RADII[i] + MORPH_AMPLITUDE * wobble)
        Offset(center.x + r * cos(angle), center.y + r * sin(angle))
    }

    return Path().apply {
        moveTo(points[0].x, points[0].y)
        for (i in 0 until n) {
            val p0 = points[(i - 1 + n) % n]
            val p1 = points[i]
            val p2 = points[(i + 1) % n]
            val p3 = points[(i + 2) % n]
            cubicTo(
                p1.x + (p2.x - p0.x) / 6f, p1.y + (p2.y - p0.y) / 6f,
                p2.x - (p3.x - p1.x) / 6f, p2.y - (p3.y - p1.y) / 6f,
                p2.x, p2.y
            )
        }
        close()
    }
}

/** Shared by the previews of this package: one value per noise level. */
internal class NoiseLevelPreviewProvider : PreviewParameterProvider<NoiseLevel> {
    override val values = NoiseLevel.entries.asSequence()
}

/** One preview per noise level. */
@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun SensitivityBlobPreview(@PreviewParameter(NoiseLevelPreviewProvider::class) level: NoiseLevel) {
    CalmPulseTheme {
        Box(
            modifier = Modifier
                .background(MaterialTheme.calmColors.background)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            SensitivityBlob(level = level)
        }
    }
}
