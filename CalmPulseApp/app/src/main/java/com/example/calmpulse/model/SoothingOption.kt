package com.example.calmpulse.model

import androidx.annotation.StringRes
import com.example.calmpulse.R

/**
 * What helps the user calm down next to the breathing exercise. [labelRes] is the text on the selector;
 * [startRes] / [stopRes] are the texts of the start / stop button of that option.
 * [isAvailable] is false for options that are not implemented yet (their start button stays disabled).
 */
enum class SoothingOption(
    @StringRes val labelRes: Int,
    @StringRes val startRes: Int,
    @StringRes val stopRes: Int,
    val isAvailable: Boolean,
) {
    RAIN(R.string.soothing_rain, R.string.soothing_start_rain, R.string.soothing_stop_rain, isAvailable = true), // looped file res/raw/rain_sound.mp3
    VIBRATION(R.string.soothing_vibration, R.string.soothing_start_vibration, R.string.soothing_stop_vibration, isAvailable = true),
}

/**
 * Kinds of quiet places the user can be sent to. [queryRes] is the phrase Google Maps is asked to search for
 * (translated: Maps finds "biblioteka" better than "library" on a Polish phone), [labelRes] is the title of the
 * card and [descriptionRes] the short line under it. Maps searches around the user's current location, so the
 * results are the nearest ones (the app itself never learns the location - see ADR-022).
 */
enum class QuietPlaces(@StringRes val queryRes: Int, @StringRes val labelRes: Int, @StringRes val descriptionRes: Int) {
    LIBRARY(R.string.place_library_query, R.string.place_library_label, R.string.place_library_description),
    PARK(R.string.place_park_query, R.string.place_park_label, R.string.place_park_description),
    QUIET_CAFE(R.string.place_cafe_query, R.string.place_cafe_label, R.string.place_cafe_description),
    MUSEUM(R.string.place_museum_query, R.string.place_museum_label, R.string.place_museum_description),
    BOTANICAL_GARDEN(R.string.place_garden_query, R.string.place_garden_label, R.string.place_garden_description),
}

/** `geo:0,0?q=<query>`: "search near the user" for any map app, Google Maps in our case. Only the phrase is encoded. */
fun mapsGeoUri(query: String): String = "geo:0,0?q=${query.percentEncode()}"

/** The same search as a web address, opened in a browser when no Maps app is installed. */
fun mapsWebUrl(query: String): String = "https://www.google.com/maps/search/?api=1&query=${query.percentEncode()}"

/**
 * Percent-encodes a text for a URL (UTF-8, letters, digits and "-._~" stay as they are). Written by hand on purpose:
 * the JDK's URL encoder lives in the networking package, which PrivacyGuardTest forbids in the app's sources, and
 * Android's own Uri class cannot be used in JVM unit tests.
 */
internal fun String.percentEncode(): String = buildString {
    for (byte in this@percentEncode.toByteArray(Charsets.UTF_8)) {
        val value = byte.toInt() and 0xFF
        val char = value.toChar()
        if (char in 'a'..'z' || char in 'A'..'Z' || char in '0'..'9' || char in "-._~") {
            append(char)
        } else {
            append('%').append("%02X".format(value))
        }
    }
}
