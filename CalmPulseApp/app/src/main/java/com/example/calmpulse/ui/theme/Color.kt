package com.example.calmpulse.ui.theme

import androidx.compose.ui.graphics.Color

// CalmPulse color palette.
// Gradient and glow colors are base hex values; opacity varies across layers at the usage site.

// region Core colors
/** Home screen background. */
val HomeCharcoal = Color(0xFF181A1B)

/** Breathing screen background. */
val BreathingCharcoal = Color(0xFF121314)

/** Selected sensitivity option, mute icon, sensory orb outline. */
val MutedSage = Color(0xFF8DA399)

/** Breathing rings and glow, active Rain Sound outline. */
val MutedTeal = Color(0xFF6B9080)

/** "Calm Me Down Now" button. */
val SoftTerracotta = Color(0xFFD4A373)
// endregion

// region Text and icons
/** CalmPulse title. */
val AppTitle = Color(0xFFDFE7E1)

/** "Calm Environment" status. */
val SensoryStatus = Color(0xFFE3ECE6)

/** Sound and light summary. */
val EnvironmentalDetails = Color(0xFFB8C8BF)

/** "Sensitivity" label. */
val SensitivityLabel = Color(0xFFACBCB3)

/** Low and High (unselected) option text. */
val UnselectedOptionText = Color(0xFFC1CDC6)

/** Selected sensitivity text and checkmark. */
val DarkSageInk = Color(0xFF19241E)

/** Relief button text. */
val DarkTerracottaInk = Color(0xFF271D16)

/** Breathing cues and active Rain Sound label. */
val BreathingPrimaryText = Color(0xFFE0EBE4)

/** Do Not Disturb, Gentle Vibration and Exit labels. */
val BreathingSecondaryText = Color(0xFFBACAC1)

/** Do Not Disturb icon. */
val DoNotDisturbIcon = Color(0xFF8FAA9C)

/** Rain Sound checkmark. */
val RainSoundCheckmark = Color(0xFFC6D9CE)

/** Vibration icon. */
val VibrationIcon = Color(0xFF92A79D)
// endregion

// region Surfaces and borders
/** Background behind the mute icon. */
val MuteControlSurface = Color(0xFF202524)

/** Sensitivity selector fill. */
val SensitivityControlFill = Color(0xFF1D2421)

/** Sensitivity selector border. */
val SensitivityControlBorder = Color(0xFF46534D)

/** Do Not Disturb badge fill. */
val QuietModeBadgeFill = Color(0xFF222A27)

/** Do Not Disturb badge border. */
val QuietModeBadgeBorder = Color(0xFF364640)

/** Rain Sound chip fill (active). */
val ActiveChipSurface = Color(0xFF2C4339)

/** Gentle Vibration chip and Exit button outlines. */
val QuietOutline = Color(0xFF566760)
// endregion

// region Gradients and glow
/** Layered fill behind the sensory status, outermost to innermost. */
val SensoryOrbGradient = listOf(
    Color(0xFF4E6258),
    Color(0xFF34443D),
    Color(0xFF26342F),
    Color(0xFF26332E),
)

/** Soft glow around the sensory orb. */
val SageHalo = Color(0xFF748B7D)

// Sensory orb colors per noise level. CALM uses the base palette above (SensoryOrbGradient, SageHalo, MutedSage).
// Louder levels drift from cool blue-grey through sage and olive to warm terracotta/clay - never alarm red.

/** QUIET: cool blue-grey. */
val QuietOrbGradient = listOf(
    Color(0xFF44606A),
    Color(0xFF2F454D),
    Color(0xFF232F36),
    Color(0xFF232E34),
)
val QuietOrbHalo = Color(0xFF6F8C96)
val QuietOrbOutline = Color(0xFF8FA9B3)

/** MODERATE: muted olive. */
val ModerateOrbGradient = listOf(
    Color(0xFF66644F),
    Color(0xFF4A4B3C),
    Color(0xFF34362B),
    Color(0xFF30332A),
)
val ModerateOrbHalo = Color(0xFF8E8B6E)
val ModerateOrbOutline = Color(0xFFB3AE8A)

/** LOUD: warm terracotta. */
val LoudOrbGradient = listOf(
    Color(0xFF7A5B45),
    Color(0xFF55402F),
    Color(0xFF3A2D24),
    Color(0xFF372C24),
)
val LoudOrbHalo = Color(0xFFA8805D)
val LoudOrbOutline = SoftTerracotta

/** VERY_LOUD: deep clay. */
val VeryLoudOrbGradient = listOf(
    Color(0xFF855140),
    Color(0xFF5E3B30),
    Color(0xFF3F2B25),
    Color(0xFF3C2A24),
)
val VeryLoudOrbHalo = Color(0xFFB07A62)
val VeryLoudOrbOutline = Color(0xFFCF9A7F)

/** Layered fill behind the breathing cue, outermost to innermost. */
val BreathingCoreGradient = listOf(
    Color(0xFF466458),
    Color(0xFF30483E),
    Color(0xFF263A33),
    Color(0xFF293D35),
)

/** Soft highlight on the inner breathing ring. */
val BreathingRimHighlight = Color(0xFF85A394)
// endregion

// region Light theme
// Soft light palette for phones in light mode. Deliberately NOT white: backgrounds are a muted grey-green (about
// 80% luminance), text and icons are dark green-grey. Every text/background pair keeps WCAG AA contrast (4.5:1),
// controls and outlines at least 3:1 (checked by ThemeContrastTest).
/** Light background of Home and quiet mode. */
val LightBackground = Color(0xFFE4EAE6)

/** Light surface behind the mute icon. */
val LightMuteControlSurface = Color(0xFFD2DAD5)

/** App title and main texts on the light background. */
val LightTextPrimary = Color(0xFF1B2721)

/** Secondary texts (details, labels, Back button) on the light background. */
val LightTextSecondary = Color(0xFF2E3B35)

/** Mute icon on the light surface. */
val LightMuteIcon = Color(0xFF3F5A4C)

/** Outlines of buttons and controls on the light background (3:1 against it). */
val LightOutline = Color(0xFF66786F)

/** Breathing rings and the selected option outline in light mode. */
val LightRing = Color(0xFF4F7364)

/** Active option fill (pressed/playing) in light mode. */
val LightActiveSurface = Color(0xFFC5D8CC)

/** Layered fill behind the breathing cue in light mode, outermost to innermost. */
val LightBreathingCoreGradient = listOf(
    Color(0xFFBFD2C7),
    Color(0xFFB4C9BD),
    Color(0xFFABC1B4),
    Color(0xFFAEC3B7),
)

/** Rim of the breathing core in light mode. */
val LightBreathingRim = Color(0xFF5C7A6B)

/** The noise orbs (dark in dark mode) are blended with this tint to get their soft light versions. */
val LightOrbTint = Color(0xFFE9EFEB)
// endregion

