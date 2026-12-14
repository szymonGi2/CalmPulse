package com.example.calmpulse.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

// Fixed low-contrast palettes (no dynamic color). The dark one is the main look; the light one is a soft,
// not-too-bright variant for phones in light mode (see ADR-020).
private val DarkColorScheme = darkColorScheme(
    primary = MutedSage,
    onPrimary = DarkSageInk,
    secondary = MutedTeal,
    secondaryContainer = ActiveChipSurface, // selected segment (Material's default here is purple)
    onSecondaryContainer = BreathingPrimaryText,
    tertiary = SoftTerracotta,
    onTertiary = DarkTerracottaInk,
    background = HomeCharcoal,
    onBackground = SensoryStatus,
    surface = HomeCharcoal,
    onSurface = SensoryStatus,
    surfaceVariant = SensitivityControlFill,
    onSurfaceVariant = EnvironmentalDetails,
    outline = SensitivityControlBorder,
    outlineVariant = QuietOutline,
)

private val LightColorScheme = lightColorScheme(
    primary = LightMuteIcon,
    onPrimary = LightBackground,
    secondary = LightRing,
    onSecondary = LightBackground,
    secondaryContainer = LightActiveSurface, // selected segment
    onSecondaryContainer = LightTextPrimary,
    tertiary = SoftTerracotta,
    onTertiary = DarkTerracottaInk,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightBackground,
    onSurface = LightTextPrimary,
    surfaceVariant = LightMuteControlSurface,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFA7B5AD),
)

@Composable
fun CalmPulseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(
        LocalCalmPulseColors provides if (darkTheme) DarkCalmPulseColors else LightCalmPulseColors
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
            typography = Typography,
            content = content
        )
    }
}
