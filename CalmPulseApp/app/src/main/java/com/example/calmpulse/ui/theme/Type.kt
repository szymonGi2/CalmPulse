package com.example.calmpulse.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// CalmPulse typography: Roboto everywhere (system default font on Android).
// Most text is Medium (500); the sound and light summary is Regular (400).
// Sizes are in sp so they follow the user's font scale. Letter spacing is not specified by the design -> 0.
private val Roboto = FontFamily.Default

val Typography = Typography(
    // 27 / 34 Medium - Home status: "Calm Environment"
    headlineMedium = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 27.sp,
        lineHeight = 34.sp,
        letterSpacing = 0.sp
    ),
    // 27 / 36 Medium - Breathing cues: "Breathe In... 4s", "Breathe Out... 4s"
    headlineLarge = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 27.sp,
        lineHeight = 36.sp,
        letterSpacing = 0.sp
    ),
    // 23 / 30 Medium - App title: "CalmPulse"
    titleLarge = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 23.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp
    ),
    // 17 / 24 Medium - Primary action: "Calm Me Down Now"
    titleMedium = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 17.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    // 16 / 24 Medium - Exit action: "I Feel Better (Exit)"
    bodyLarge = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.sp
    ),
    // 14 / 20 Regular - Sound and light summary: "Sound: Low • Light: Pocket mode"
    bodyMedium = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    // 14 / 20 Medium - Sensitivity label and options (Low, Medium, High), Rain Sound, Gentle Vibration
    labelLarge = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    // 13 / 20 Medium - "Do Not Disturb Active" badge
    labelMedium = TextStyle(
        fontFamily = Roboto,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
)
