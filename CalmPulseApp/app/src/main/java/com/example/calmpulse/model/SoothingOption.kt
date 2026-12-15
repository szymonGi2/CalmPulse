package com.example.calmpulse.model

import android.net.Uri
import java.net.URLEncoder

/**
 * What helps the user calm down next to the breathing exercise. [label] is the text on the selector.
 * [isAvailable] is false for options that are not implemented yet (their start button stays disabled).
 */
enum class SoothingOption(val label: String, val isAvailable: Boolean) {
    RAIN("Rain Sounds", isAvailable = true), // looped file res/raw/rain_sound.mp3
    VIBRATION("Gentle Vibration", isAvailable = true),
}

enum class QuietPlaces(val searchQuery: String, val label: String){
    LIBRARY("library", "Library"),
    PARK("park", "Park"),
    QUIET_CAFE("quiet cafe", "Quiet Cafe");

    fun getGeo(): String{
        return URLEncoder.encode("geo:0,0?q=${Uri.encode(searchQuery)}")
    }
}

