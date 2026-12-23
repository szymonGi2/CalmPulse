package com.example.calmpulse.model

import androidx.annotation.StringRes
import com.example.calmpulse.R

/**
 * The languages the user can pick in Settings. [SYSTEM] follows the language of the phone (the default).
 * [tag] is the language code of the matching `values-xx` resources and of `res/xml/locales_config.xml`.
 * The names of the languages are written in the language itself ("Deutsch", not "German"), so a user who
 * landed in a language they do not read can still find their own.
 */
enum class AppLanguage(val tag: String?, @StringRes val nameRes: Int) {
    SYSTEM(null, R.string.language_system),
    ENGLISH("en", R.string.language_name_en),
    GERMAN("de", R.string.language_name_de),
    SPANISH("es", R.string.language_name_es),
    FRENCH("fr", R.string.language_name_fr),
    POLISH("pl", R.string.language_name_pl),
    PORTUGUESE("pt", R.string.language_name_pt);

    companion object {
        /**
         * Maps a language tag ("pl", "pt-BR", "de-AT") to the supported language; an unsupported or missing one
         * means [SYSTEM], so the screen never marks a language the app does not have.
         */
        fun fromTag(tag: String?): AppLanguage {
            val language = tag?.substringBefore('-')?.substringBefore('_')?.lowercase()
            return entries.firstOrNull { it.tag != null && it.tag == language } ?: SYSTEM
        }
    }
}
