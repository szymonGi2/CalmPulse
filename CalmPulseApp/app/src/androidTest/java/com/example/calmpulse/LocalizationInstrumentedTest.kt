package com.example.calmpulse

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.BreathingText
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.CalmDownScreen
import com.example.calmpulse.ui.views.HomeContent
import com.example.calmpulse.ui.views.LocationSelectScreen
import com.example.calmpulse.ui.views.PrivacyInfoScreen
import com.example.calmpulse.ui.views.SettingsScreen
import com.example.calmpulse.model.AppLanguage
import androidx.compose.ui.test.performScrollTo
import com.example.calmpulse.viewmodel.CalmPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/** The app follows the system language: each supported one has its own texts, any other falls back to English. */
class LocalizationInstrumentedTest {
    @get:Rule
    val rule = createComposeRule()

    /** A context as if the phone were set to [tag] (the device language is not touched). */
    private fun localized(tag: String): Context {
        val base = InstrumentationRegistry.getInstrumentation().targetContext
        val config = Configuration(base.resources.configuration).apply { setLocales(LocaleList(Locale.forLanguageTag(tag))) }
        return base.createConfigurationContext(config)
    }

    @Composable
    private fun InLanguage(tag: String, content: @Composable () -> Unit) {
        val context = localized(tag)
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides context.resources.configuration,
        ) { CalmPulseTheme { content() } }
    }

    @Test
    fun everySupportedLanguage_hasItsOwnTexts() {
        val expected = mapOf(
            "en" to "Back", "de" to "Zurück", "es" to "Atrás", "fr" to "Retour", "pl" to "Wstecz", "pt" to "Voltar",
        )
        expected.forEach { (tag, back) -> assertEquals(tag, back, localized(tag).getString(R.string.back)) }
    }

    @Test
    fun regionalVariants_useTheirLanguage() {
        assertEquals("Zurück", localized("de-AT").getString(R.string.back))
        assertEquals("Voltar", localized("pt-BR").getString(R.string.back))
        assertEquals("Voltar", localized("pt-PT").getString(R.string.back))
        assertEquals("Atrás", localized("es-MX").getString(R.string.back))
        assertEquals("Retour", localized("fr-CA").getString(R.string.back))
        assertEquals("Back", localized("en-GB").getString(R.string.back))
    }

    @Test
    fun unsupportedLanguages_fallBackToEnglish() {
        listOf("ja", "ru", "it", "ar", "zh-CN").forEach { tag ->
            assertEquals(tag, "Back", localized(tag).getString(R.string.back))
            assertEquals(tag, "Calm Me Down Now", localized(tag).getString(R.string.home_calm_me_down))
        }
    }

    @Test
    fun everyText_isTranslated_notEmpty_andFormatsWork_inEveryLanguage() {
        val english = localized("en")
        R.string::class.java.fields.filter { it.type == Int::class.javaPrimitiveType }
            .map { it.getInt(null) }
            // Only the app's own texts (libraries bring their own, e.g. "Navigation menu").
            .filter { english.resources.getResourcePackageName(it) == english.resources.getResourcePackageName(R.string.back) }
            .forEach { id ->
                listOf("en", "de", "es", "fr", "pl", "pt").forEach { tag ->
                    val context = localized(tag)
                    val name = context.resources.getResourceEntryName(id)
                    val text = try {
                        context.getString(id, 5)
                    } catch (e: Exception) {
                        context.getString(id, "x") // the text takes a word, not a number
                    }
                    assertEquals("$tag/$name is blank", false, text.isBlank())
                }
            }
    }

    @Test
    fun homeScreen_showsPolish() {
        rule.setContent {
            InLanguage("pl") { HomeContent(CalmPulseUiState(noiseLevel = NoiseLevel.LOUD, isListening = false)) }
        }
        rule.onNodeWithText("Uspokój mnie teraz").assertIsDisplayed()
        rule.onNodeWithText("Źle się tu czuję").assertIsDisplayed()
        rule.onNodeWithText("Wyciszono").assertIsDisplayed()
        rule.onNodeWithText("Głośne otoczenie").assertIsDisplayed()
        rule.onNodeWithText("Dźwięk: Wysoki").assertIsDisplayed()
        rule.onNodeWithContentDescription("Wyciszono – dotknij, aby słuchać").assertIsDisplayed()
    }

    @Test
    fun homeScreen_inAnUnsupportedLanguage_isEnglish() {
        rule.setContent { InLanguage("ja") { HomeContent(CalmPulseUiState()) } }
        rule.onNodeWithText("Calm Me Down Now").assertIsDisplayed()
        rule.onNodeWithText("I Don't Feel Good Here").assertIsDisplayed()
    }

    @Test
    fun calmDownScreen_showsGerman_includingTheBreathingPhase() {
        rule.setContent {
            InLanguage("de") {
                CalmDownScreen(
                    uiState = CalmPulseUiState(isBreathing = true, circleText = BreathingText.Phase(R.string.breathing_in, 3)),
                    onBack = {}, startBreathing = {}, stopBreathing = {}, onSelectSoothing = {}, onToggleSoothing = {},
                )
            }
        }
        rule.onNodeWithText("Einatmen... 3 s").assertIsDisplayed()
        rule.onNodeWithText("Atemübung beenden").assertIsDisplayed()
        rule.onNodeWithText("Mir geht es besser (Beenden)").assertIsDisplayed()
        rule.onNodeWithText("Regengeräusche").assertIsDisplayed()
        rule.onNodeWithText("Atme ganz langsam").assertIsDisplayed()
    }

    @Test
    fun locationScreen_showsFrench_andEveryPlace() {
        rule.setContent { InLanguage("fr") { LocationSelectScreen(onBack = {}) } }
        rule.onNodeWithText("Où veux-tu aller ?").assertIsDisplayed()
        rule.onNodeWithText("Bibliothèque").assertIsDisplayed()
        rule.onNodeWithText("Un coin tranquille avec une boisson chaude").assertIsDisplayed()
        rule.onNodeWithText("Retour").assertIsDisplayed()
    }

    @Test
    fun mapsSearchPhrase_followsTheLanguage() {
        assertEquals("biblioteka", localized("pl").getString(QuietPlaces.LIBRARY.queryRes))
        assertEquals("library", localized("en").getString(QuietPlaces.LIBRARY.queryRes))
        assertNotEquals(localized("es").getString(QuietPlaces.QUIET_CAFE.queryRes), localized("de").getString(QuietPlaces.QUIET_CAFE.queryRes))
    }

    @Test
    fun settingsScreen_showsPolish_withLanguagesInTheirOwnNames() {
        rule.setContent {
            InLanguage("pl") { SettingsScreen(AppLanguage.POLISH, {}, {}, {}) }
        }
        rule.onNodeWithText("Ustawienia").assertIsDisplayed()
        rule.onNodeWithText("Mikrofon, lokalizacja i powiadomienia").assertIsDisplayed()
        rule.onNodeWithText("Język").assertIsDisplayed()
        rule.onNodeWithText("Język systemu").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("Deutsch").performScrollTo().assertIsDisplayed() // never translated
    }

    @Test
    fun privacyScreen_showsFrench() {
        rule.setContent { InLanguage("fr") { PrivacyInfoScreen(onBack = {}) } }
        rule.onNodeWithText("Micro, position et notifications").assertIsDisplayed()
        rule.onNodeWithText("Microphone").assertIsDisplayed()
        rule.onNodeWithText("Notifications").performScrollTo().assertIsDisplayed()
    }
}
