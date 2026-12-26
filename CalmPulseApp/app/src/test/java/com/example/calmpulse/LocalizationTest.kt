package com.example.calmpulse

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Locale

/**
 * The app follows the system language (ADR-025): English (the default), German, Spanish, French, Polish and
 * Portuguese. These tests keep the six `strings.xml` files in step and keep literal texts out of the code.
 */
class LocalizationTest {
    private val all = TestStrings.all
    private val english = all.getValue("en")
    private val module = File(".").absoluteFile.let { if (File(it, "src/main").exists()) it else File(it, "app") }

    @Test
    fun everyLanguage_hasExactlyTheKeysOfTheDefaultLanguage() {
        TestStrings.languages.filter { it != "en" }.forEach { lang ->
            val keys = all.getValue(lang).keys
            assertEquals("$lang: missing keys", emptySet<String>(), english.keys - keys)
            assertEquals("$lang: keys unknown to the default language", emptySet<String>(), keys - english.keys)
        }
    }

    @Test
    fun noTextIsBlank_orHasSurroundingWhitespace() {
        all.forEach { (lang, strings) ->
            strings.forEach { (key, text) ->
                assertTrue("$lang/$key is blank", text.isNotBlank())
                assertEquals("$lang/$key has whitespace around it", text.trim(), text)
            }
        }
    }

    private fun placeholders(text: String) = Regex("""%\d+\$[sd]""").findAll(text).map { it.value }.sorted().toList()

    @Test
    fun formatArguments_matchTheDefaultLanguage() {
        all.forEach { (lang, strings) ->
            strings.forEach { (key, text) ->
                assertEquals("$lang/$key: format arguments differ from English", placeholders(english.getValue(key)), placeholders(text))
                // Android would crash on a malformed format string at runtime, so format it here.
                text.format(Locale.ROOT, *Array(placeholders(text).size) { 1 })
            }
        }
    }

    @Test
    fun translations_areReallyTranslated() {
        // A few words are the same in a language ("Park", "Museum"); many equal texts mean an untranslated copy.
        TestStrings.languages.filter { it != "en" }.forEach { lang ->
            val same = all.getValue(lang).filter { (key, text) -> text == english.getValue(key) }.keys
            assertTrue("$lang: ${same.size} texts equal to English: $same", same.size <= 8)
        }
    }

    @Test
    fun theLanguageListOfTheSystemSettings_hasTheSixLanguages_andIsDeclaredInTheManifest() {
        val config = File(module, "src/main/res/xml/locales_config.xml").readText()
        val listed = Regex("""<locale\s+android:name="([^"]+)"""").findAll(config).map { it.groupValues[1] }.toList()
        assertEquals(TestStrings.languages, listed)
        assertTrue(File(module, "src/main/AndroidManifest.xml").readText().contains("""android:localeConfig="@xml/locales_config""""))
    }

    @Test
    fun theDefaultResources_areEnglish_soUnsupportedLanguagesFallBackToIt() {
        assertTrue(File(module, "src/main/res/values/strings.xml").exists())
        assertEquals("Back", english["back"])
        assertEquals("Calm Me Down Now", english["home_calm_me_down"])
    }

    @Test
    fun codeHasNoLiteralUserFacingTexts() {
        // Every text the user sees must come from strings.xml, otherwise it would stay English in the other languages.
        val literal = listOf(
            Regex("""\bText\(\s*(text\s*=\s*)?"[^"]*[A-Za-z]"""),
            Regex("""\btext\s*=\s*"[^"]*[A-Za-z]"""),
            Regex("""contentDescription\s*=\s*"[^"]"""),
            Regex("""\.set(ContentTitle|ContentText|Name|Description)\(\s*"[^"]"""),
            Regex("""\.addAction\([^,]+,\s*"[^"]"""),
        )
        val offenders = File(module, "src/main/java").walkTopDown().filter { it.extension == "kt" }.flatMap { file ->
            file.readLines().withIndex().filter { (_, line) -> !line.trimStart().startsWith("//") && !line.trimStart().startsWith("*") }
                .map { (index, line) -> IndexedValue(index, line.replace(Regex("""\\u[0-9A-Fa-f]{4}"""), "")) } // symbols such as "\u203A" are no words
                .filter { (_, line) -> literal.any { it.containsMatchIn(line) } }
                .map { (index, line) -> "${file.name}:${index + 1}: ${line.trim()}" }
        }.toList()
        assertTrue("literal texts in the code (move them to strings.xml):\n" + offenders.joinToString("\n"), offenders.isEmpty())
    }

    @Test
    fun theBreathingPhaseTexts_takeTheSecondsAsTheirOnlyArgument() {
        listOf("breathing_in", "breathing_hold", "breathing_out").forEach { key ->
            all.forEach { (lang, strings) -> assertEquals("$lang/$key", listOf("%1\$d"), placeholders(strings.getValue(key))) }
        }
    }

    @Test
    fun settingsTexts_existInEveryLanguage_andThePrivacyTextNamesTheApp() {
        val keys = listOf(
            "settings_open", "settings_title", "settings_privacy_title", "settings_privacy_subtitle",
            "settings_language_title", "language_system", "privacy_mic_heading", "privacy_mic_text",
            "privacy_notif_heading", "privacy_notif_text", "privacy_location_heading", "privacy_location_text",
        )
        all.forEach { (lang, strings) ->
            keys.forEach { assertTrue("$lang/$it missing", strings[it]?.isNotBlank() == true) }
            // The paragraphs about the microphone, location and notifications and must stay readable (not a wall of text).
            listOf("privacy_mic_text", "privacy_location_text", "privacy_notif_text").forEach {
                val text = strings.getValue(it)
                assertTrue("$lang/$it mentions no CalmPulse or Android", text.contains("CalmPulse") || text.contains("Android"))
                assertTrue("$lang/$it too long (${text.length})", text.length <= 420)
            }
        }
    }

    @Test
    fun theLocationText_namesTheButtonExactlyAsItIsWritten() {
        all.forEach { (lang, strings) ->
            val button = strings.getValue("home_feel_unwell")
            assertTrue("$lang: the text must quote \"$button\"", strings.getValue("privacy_location_text").contains(button))
        }
    }

    @Test
    fun privacyTexts_doNotPromiseMoreThanTheManifestAllows() {
        // The text says "no internet access": that must stay true (PrivacyGuardTest also forbids the permission).
        val manifest = File(module, "src/main/AndroidManifest.xml").readText()
        assertFalse(manifest.contains("android.permission.INTERNET"))
        assertTrue(manifest.contains("android.permission.POST_NOTIFICATIONS"))
    }
}
