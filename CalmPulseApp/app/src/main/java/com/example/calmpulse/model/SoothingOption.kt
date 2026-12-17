package com.example.calmpulse.model

/**
 * What helps the user calm down next to the breathing exercise. [label] is the text on the selector.
 * [isAvailable] is false for options that are not implemented yet (their start button stays disabled).
 */
enum class SoothingOption(val label: String, val isAvailable: Boolean) {
    RAIN("Rain Sounds", isAvailable = true), // looped file res/raw/rain_sound.mp3
    VIBRATION("Gentle Vibration", isAvailable = true),
}

/**
 * Kinds of quiet places the user can be sent to. [searchQuery] is what Google Maps is asked to search for,
 * [label] is the text on the button. Maps searches around the user's current location, so the results are the
 * nearest ones (the app itself never learns the location - see ADR-022).
 */
enum class QuietPlaces(val searchQuery: String, val label: String) {
    LIBRARY("library", "Library"),
    PARK("park", "Park"),
    QUIET_CAFE("quiet cafe", "Quiet Cafe");

    /** Only the search phrase is encoded (a space becomes "%20"), not the whole address. */
    private val encodedQuery: String
        get() = searchQuery.percentEncode()

    /** `geo:0,0?q=<query>`: "search near the user" for any map app, Google Maps in our case. */
    fun getGeo(): String = "geo:0,0?q=$encodedQuery"

    /** The same search as a web address, opened in a browser when no Maps app is installed. */
    fun getWebUrl(): String = "https://www.google.com/maps/search/?api=1&query=$encodedQuery"
}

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
