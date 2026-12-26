package com.example.calmpulse

import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.viewmodel.CalmPulseUiState
import com.example.calmpulse.model.BreathingText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the content of the calming texts, so that a careless edit of the list (or of a translation) cannot break
 * the screen. The texts live in strings.xml, so every rule is checked in all six languages.
 */
class CalmingMessagesTest {
    private val languages = TestStrings.languages

    private fun titles(lang: String) = calmingMessages.map { TestStrings.text(lang, it.titleRes) }
    private fun subtitles(lang: String) = calmingMessages.map { TestStrings.text(lang, it.subtitleRes) }

    @Test
    fun list_isNotEmpty_andHasEnoughVariety() {
        assertTrue("need several messages so that visits differ", calmingMessages.size >= 5)
    }

    @Test
    fun noMessageIsBlank_inAnyLanguage() {
        languages.forEach { lang ->
            (titles(lang) + subtitles(lang)).forEach { assertTrue("$lang: blank text", it.isNotBlank()) }
        }
    }

    @Test
    fun titlesAreUnique_soConsecutiveVisitsLookDifferent() {
        languages.forEach { lang ->
            val titles = titles(lang)
            assertEquals("$lang: duplicate titles: $titles", titles.size, titles.toSet().size)
        }
    }

    @Test
    fun noTextHasSurroundingWhitespace_orLineBreaks() {
        languages.forEach { lang ->
            (titles(lang) + subtitles(lang)).forEach { text ->
                assertEquals("$lang: whitespace around '$text'", text.trim(), text)
                assertFalse("$lang: line break in '$text'", text.contains('\n'))
            }
        }
    }

    @Test
    fun textsAreShortEnoughToFitTheScreen() {
        // The title is large text in a narrow column and the subtitle sits under it; long text would push the circle down.
        languages.forEach { lang ->
            titles(lang).forEach { assertTrue("$lang: title too long (${it.length}): $it", it.length <= 30) }
            subtitles(lang).forEach { assertTrue("$lang: subtitle too long (${it.length}): $it", it.length <= 70) }
        }
    }

    @Test
    fun noExclamationMarks_toneStaysCalm() {
        languages.forEach { lang ->
            (titles(lang) + subtitles(lang)).forEach { assertFalse("$lang: exclamation mark: $it", it.contains('!')) }
        }
    }

    @Test
    fun noDemandingWords_theUserIsAlreadyOverloaded_english() {
        val demanding = Regex("""\b(must|have to|need to|should|hurry up|try harder)\b""", RegexOption.IGNORE_CASE)
        // "You do not have to do anything" is the opposite of a demand, so negated forms are allowed.
        val relieving = Regex("""\b(do not|don't|does not|doesn't) (have to|need to)\b""", RegexOption.IGNORE_CASE)
        titles("en").zip(subtitles("en")).forEach { (title, subtitle) ->
            val text = relieving.replace("$title $subtitle", "")
            assertFalse("demanding wording: $title / $subtitle", demanding.containsMatchIn(text))
        }
    }

    @Test
    fun noDemandingWords_inTheOtherLanguages() {
        val demanding = mapOf(
            "de" to Regex("""\b(musst|muss|sollst|solltest|beeil)""", RegexOption.IGNORE_CASE),
            "es" to Regex("""\b(debes|tienes que|date prisa|deberías)\b""", RegexOption.IGNORE_CASE),
            "fr" to Regex("""\b(dois|devrais|il faut|dépêche)""", RegexOption.IGNORE_CASE),
            "pl" to Regex("""\b(musisz|powinieneś|powinnaś|pospiesz)""", RegexOption.IGNORE_CASE),
            "pt" to Regex("""\b(deve|precisa|tem que|depressa)\b""", RegexOption.IGNORE_CASE),
        )
        // The same relief forms as in English: "you do not have to do anything", "that is all that is needed".
        val relieving = Regex("""(tout ce qu’il faut|disso que se precisa|musst überhaupt nichts|tienes que hacer nada|n’as rien à faire|musisz robić absolutnie nic|não precisa fazer nada|não precisa)""", RegexOption.IGNORE_CASE)
        demanding.forEach { (lang, regex) ->
            titles(lang).zip(subtitles(lang)).forEach { (title, subtitle) ->
                val text = relieving.replace("$title $subtitle", "")
                assertFalse("$lang: demanding wording: $title / $subtitle", regex.containsMatchIn(text))
            }
        }
    }

    @Test
    fun firstMessage_isTheDefaultOfTheUiState() {
        assertEquals(calmingMessages.first(), CalmPulseUiState().calmingMessage)
        assertEquals("Take a slow breath", TestStrings.text("en", calmingMessages.first().titleRes))
        assertEquals(
            "You are safe. Nothing is needed from you right now.",
            TestStrings.text("en", calmingMessages.first().subtitleRes)
        )
    }

    // --- SoothingOption (the selector next to the messages) ---

    @Test
    fun soothingOptions_haveDistinctLabels_andAreAllAvailable() {
        languages.forEach { lang ->
            val labels = SoothingOption.entries.map { TestStrings.text(lang, it.labelRes) }
            assertEquals("$lang: $labels", labels.size, labels.toSet().size)
        }
        assertEquals(listOf("Rain Sounds", "Gentle Vibration"), SoothingOption.entries.map { TestStrings.text("en", it.labelRes) })
        assertTrue(SoothingOption.entries.all { it.isAvailable })
    }

    @Test
    fun soothingButtons_startAndStopTextsDiffer_inEveryLanguage() {
        languages.forEach { lang ->
            SoothingOption.entries.forEach {
                assertTrue("$lang: start == stop for $it", TestStrings.text(lang, it.startRes) != TestStrings.text(lang, it.stopRes))
            }
        }
    }

    @Test
    fun uiState_startsWithNothingPlayingAndNoExercise() {
        val state = CalmPulseUiState()
        assertFalse(state.isSoothingPlaying)
        assertFalse(state.isBreathing)
        assertEquals(BreathingText.Idle, state.circleText)
        assertEquals(0f, state.breathScale, 0f)
    }
}
