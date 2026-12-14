package com.example.calmpulse.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color

/**
 * Colors the screens use directly (the Material color scheme does not have a slot for each of them).
 * Screens read them with `MaterialTheme.calmColors`, so the same code works in dark and light mode.
 */
@Immutable
class CalmPulseColors(
    val isLight: Boolean,
    /** Background of Home and quiet mode. */
    val background: Color,
    /** "CalmPulse" title. */
    val title: Color,
    /** Main texts: noise status, breathing cue, selected labels. */
    val textPrimary: Color,
    /** Secondary texts: sound details, Back button. */
    val textSecondary: Color,
    val muteSurface: Color,
    val muteIcon: Color,
    /** Outline of outlined buttons and inactive controls. */
    val outline: Color,
    /** Breathing rings and the active option outline. */
    val ring: Color,
    /** Fill of an option that is currently playing. */
    val activeSurface: Color,
    val breathingCoreGradient: List<Color>,
    val breathingRim: Color,
)

internal val DarkCalmPulseColors = CalmPulseColors(
    isLight = false,
    background = HomeCharcoal,
    title = AppTitle,
    textPrimary = BreathingPrimaryText,
    textSecondary = BreathingSecondaryText,
    muteSurface = MuteControlSurface,
    muteIcon = MutedSage,
    outline = QuietOutline,
    ring = MutedTeal,
    activeSurface = ActiveChipSurface,
    breathingCoreGradient = BreathingCoreGradient,
    breathingRim = BreathingRimHighlight,
)

internal val LightCalmPulseColors = CalmPulseColors(
    isLight = true,
    background = LightBackground,
    title = LightTextPrimary,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    muteSurface = LightMuteControlSurface,
    muteIcon = LightMuteIcon,
    outline = LightOutline,
    ring = LightRing,
    activeSurface = LightActiveSurface,
    breathingCoreGradient = LightBreathingCoreGradient,
    breathingRim = LightBreathingRim,
)

internal val LocalCalmPulseColors = staticCompositionLocalOf { DarkCalmPulseColors }

/** The CalmPulse colors for the current theme (dark or light). */
val MaterialTheme.calmColors: CalmPulseColors
    @Composable
    @ReadOnlyComposable
    get() = LocalCalmPulseColors.current
