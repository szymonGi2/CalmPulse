package com.example.calmpulse.model

/**
 * What helps the user calm down next to the breathing exercise. [label] is the text on the selector.
 * [isAvailable] is false for options that are not implemented yet (their start button stays disabled).
 */
enum class SoothingOption(val label: String, val isAvailable: Boolean) {
    RAIN("Rain Sounds", isAvailable = true), // looped file res/raw/rain_sound.mp3
    VIBRATION("Gentle Vibration", isAvailable = true),
}
