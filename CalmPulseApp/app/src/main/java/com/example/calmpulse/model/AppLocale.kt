package com.example.calmpulse.model

import android.app.Activity
import android.app.LocaleManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.LocaleList
import java.util.Locale

/**
 * Reads and changes the language of the app (the choice made in Settings).
 *
 * Android 13+ has a language setting per app: [LocaleManager] keeps the choice, applies it to the whole app
 * (screens and notifications) and recreates the open screen by itself. It is the same setting that the phone shows
 * under Settings > Apps > CalmPulse > Language, so both places always agree.
 *
 * Older Android has no such setting, so the choice is kept in a small private preferences file (just the language
 * code) and applied to the screen in [wrap]; the screen is then recreated by [set]. Notifications keep following the
 * language of the phone there.
 */
object AppLocale {
    private const val PREFS = "calmpulse_settings"
    private const val KEY_LANGUAGE = "language"

    private fun usesSystemSetting() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

    /** The language chosen for the app; [AppLanguage.SYSTEM] when the user did not pick one. */
    fun current(context: Context): AppLanguage {
        val tag = if (usesSystemSetting()) {
            val locales = context.getSystemService(LocaleManager::class.java).applicationLocales
            if (locales.isEmpty) null else locales[0].toLanguageTag()
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LANGUAGE, null)
        }
        return AppLanguage.fromTag(tag)
    }

    /** Applies [language] to the app. Pass the screen's context ([Activity]) so that it can be recreated. */
    fun set(context: Context, language: AppLanguage) {
        if (usesSystemSetting()) {
            context.getSystemService(LocaleManager::class.java).applicationLocales =
                if (language.tag == null) LocaleList.getEmptyLocaleList() else LocaleList.forLanguageTags(language.tag)
        } else {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_LANGUAGE, language.tag).apply()
            var base = context
            while (base is android.content.ContextWrapper && base !is Activity) base = base.baseContext
            (base as? Activity)?.recreate()
        }
    }

    /** For `Activity.attachBaseContext`: gives the screen the chosen language on Android 12 and older. */
    fun wrap(base: Context): Context {
        if (usesSystemSetting()) return base
        val tag = AppLanguage.fromTag(
            base.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_LANGUAGE, null)
        ).tag ?: return base
        val locale = Locale.forLanguageTag(tag)
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        return base.createConfigurationContext(config)
    }
}
