package com.example.calmpulse

import com.example.calmpulse.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The list of languages in Settings must be the languages the app really has, no more and no fewer. */
class AppLanguageTest {

    @Test
    fun systemDefault_isFirst_andHasNoTag() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.entries.first())
        assertNull(AppLanguage.SYSTEM.tag)
    }

    @Test
    fun theOtherEntries_areExactlyTheLanguagesOfTheApp_inTheSameOrder() {
        // TestStrings.languages = the languages that have a strings.xml (LocalizationTest keeps them in step).
        assertEquals(TestStrings.languages, AppLanguage.entries.mapNotNull { it.tag })
    }

    @Test
    fun theLanguageNames_areNotTranslated_soEachIsReadableByItsOwnSpeakers() {
        // Language names live in the default strings.xml only (translatable="false"): the same in every language.
        val xml = java.io.File(TestStrings.resDir, "values/strings.xml").readText()
        listOf("English", "Deutsch", "Español", "Français", "Polski", "Português").forEach {
            assertTrue("$it is not a non-translatable name", xml.contains("""translatable="false">$it<"""))
        }
        TestStrings.languages.filter { it != "en" }.forEach { lang ->
            val other = java.io.File(TestStrings.resDir, "values-$lang/strings.xml").readText()
            assertTrue("$lang translates a language name", !other.contains("language_name_"))
        }
    }

    @Test
    fun fromTag_understandsRegionalVariants() {
        assertEquals(AppLanguage.POLISH, AppLanguage.fromTag("pl"))
        assertEquals(AppLanguage.PORTUGUESE, AppLanguage.fromTag("pt-BR"))
        assertEquals(AppLanguage.PORTUGUESE, AppLanguage.fromTag("pt_PT"))
        assertEquals(AppLanguage.GERMAN, AppLanguage.fromTag("de-AT"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromTag("EN-gb"))
        assertEquals(AppLanguage.SPANISH, AppLanguage.fromTag("es-419"))
    }

    @Test
    fun fromTag_unknownOrMissing_isTheSystemDefault() {
        listOf(null, "", "ja", "zh-Hans", "xx", "-").forEach {
            assertEquals("tag $it", AppLanguage.SYSTEM, AppLanguage.fromTag(it))
        }
    }

    @Test
    fun everyTag_roundTrips() {
        AppLanguage.entries.forEach { assertEquals(it, AppLanguage.fromTag(it.tag)) }
    }
}
