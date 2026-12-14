package com.example.calmpulse

import com.example.calmpulse.model.CalmingMessage
import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.viewmodel.CalmPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Guards the content of the calming texts, so that a careless edit of the list cannot break the screen. */
class CalmingMessagesTest {

    @Test
    fun list_isNotEmpty_andHasEnoughVariety() {
        assertTrue("need several messages so that visits differ", calmingMessages.size >= 5)
    }

    @Test
    fun noMessageIsBlank() {
        calmingMessages.forEach {
            assertTrue("blank title: $it", it.title.isNotBlank())
            assertTrue("blank subtitle: $it", it.subtitle.isNotBlank())
        }
    }

    @Test
    fun titlesAreUnique_soConsecutiveVisitsLookDifferent() {
        val titles = calmingMessages.map { it.title }
        assertEquals("duplicate titles: $titles", titles.size, titles.toSet().size)
    }

    @Test
    fun noTextHasSurroundingWhitespace_orLineBreaks() {
        calmingMessages.forEach {
            listOf(it.title, it.subtitle).forEach { text ->
                assertEquals("whitespace around '$text'", text.trim(), text)
                assertFalse("line break in '$text'", text.contains('\n'))
            }
        }
    }

    @Test
    fun textsAreShortEnoughToFitTheScreen() {
        // The title is large text in a narrow column and the subtitle sits under it; long text would push the circle down.
        calmingMessages.forEach {
            assertTrue("title too long (${it.title.length}): ${it.title}", it.title.length <= 30)
            assertTrue("subtitle too long (${it.subtitle.length}): ${it.subtitle}", it.subtitle.length <= 70)
        }
    }

    @Test
    fun noExclamationMarks_toneStaysCalm() {
        calmingMessages.forEach {
            assertFalse("exclamation mark: $it", it.title.contains('!') || it.subtitle.contains('!'))
        }
    }

    @Test
    fun noDemandingWords_theUserIsAlreadyOverloaded() {
        val demanding = Regex("""\b(must|have to|need to|should|hurry up|try harder)\b""", RegexOption.IGNORE_CASE)
        // "You do not have to do anything" is the opposite of a demand, so negated forms are allowed.
        val relieving = Regex("""\b(do not|don't|does not|doesn't) (have to|need to)\b""", RegexOption.IGNORE_CASE)
        calmingMessages.forEach {
            val text = relieving.replace(it.title + " " + it.subtitle, "")
            assertFalse("demanding wording: $it", demanding.containsMatchIn(text))
        }
    }

    @Test
    fun firstMessage_isTheDefaultOfTheUiState() {
        assertEquals(calmingMessages.first(), CalmPulseUiState().calmingMessage)
        assertEquals(CalmingMessage("Take a slow breath", "You are safe. Nothing is needed from you right now."), calmingMessages.first())
    }

    // --- SoothingOption (the selector next to the messages) ---

    @Test
    fun soothingOptions_haveDistinctLabels_andAreAllAvailable() {
        val labels = SoothingOption.entries.map { it.label }
        assertEquals(labels.size, labels.toSet().size)
        assertEquals(listOf("Rain Sounds", "Gentle Vibration"), labels)
        assertTrue(SoothingOption.entries.all { it.isAvailable })
    }

    @Test
    fun uiState_startsWithNothingPlayingAndNoExercise() {
        val state = CalmPulseUiState()
        assertFalse(state.isSoothingPlaying)
        assertFalse(state.isBreathing)
        assertEquals("Guided Breathing", state.circleString)
        assertEquals(0f, state.breathScale, 0f)
    }
}
