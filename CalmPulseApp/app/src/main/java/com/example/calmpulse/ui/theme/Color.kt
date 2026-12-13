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
