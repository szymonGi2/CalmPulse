package com.example.calmpulse.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

// CalmPulse is dark-only with a fixed low-contrast palette (no light theme, no dynamic color).
private val CalmPulseColorScheme = darkColorScheme(
    primary = MutedSage,
    onPrimary = DarkSageInk,
    secondary = MutedTeal,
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

@Composable
fun CalmPulseTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CalmPulseColorScheme,
        typography = Typography,
        content = content
    )
}