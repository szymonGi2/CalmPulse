package com.example.calmpulse

import com.example.calmpulse.model.Sensitivity
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import com.example.calmpulse.R
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.HomeContent
import com.example.calmpulse.viewmodel.CalmPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeScreenUiTest {
    @get:Rule(order = 0)
    val english = EnglishDeviceRule()

    @get:Rule(order = 1)
    val rule = createComposeRule()

    private fun setHome(
        state: CalmPulseUiState = CalmPulseUiState(),
        onCalmMeDown: () -> Unit = {},
        onToggleListening: () -> Unit = {},
    ) = rule.setContent {
        CalmPulseTheme { HomeContent(state, onCalmMeDown, onToggleListening) }
    }

    @Test
    fun showsTitleStatusAndPrimaryAction() {
        setHome()
        rule.onNodeWithText("CalmPulse").assertIsDisplayed()
        rule.onNodeWithText("Calm Environment").assertIsDisplayed()
        rule.onNodeWithText("Sound: Low").assertIsDisplayed()
        rule.onNodeWithText("Calm Me Down Now").assertIsDisplayed()
    }

    @Test
    fun everyNoiseLevelShowsItsOwnTitleAndSoundLabel() {
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state) } }

        NoiseLevel.entries.forEach { level ->
            state = CalmPulseUiState(noiseLevel = level,)
            rule.waitForIdle()
            rule.onNodeWithText(str(level.titleRes)).assertIsDisplayed()
            rule.onNodeWithText(str(R.string.noise_sound_format, str(level.soundLabelRes))).assertIsDisplayed()
        }
    }

    @Test
    fun rapidlyChangingLevels_doesNotCrashAndEndsInTheLastLevel() {
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state) } }

        repeat(40) { i ->
            state = CalmPulseUiState(noiseLevel = NoiseLevel.entries[i % NoiseLevel.entries.size],)
            rule.mainClock.advanceTimeBy(37) // changes faster than the 1.8 s transitions
        }
        state = CalmPulseUiState(noiseLevel = NoiseLevel.LOUD,)
        rule.waitForIdle()
        rule.onNodeWithText(str(NoiseLevel.LOUD.titleRes)).assertIsDisplayed()
    }

    @Test
    fun screenShowsNoTechnicalNumbers() {
        // UX rule: no charts and no needless numbers - the level is communicated with words and color only.
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state) } }
        NoiseLevel.entries.forEach { level ->
            state = CalmPulseUiState(noiseLevel = level,)
            rule.waitForIdle()
            rule.onAllNodesWithText("dB", substring = true).assertCountEquals(0)
            rule.onAllNodesWithText("0", substring = true).assertCountEquals(0)
        }
    }

    @Test
    fun calmMeDownButton_callsTheCallback_everyTime() {
        var clicks = 0
        setHome(onCalmMeDown = { clicks++ })
        rule.onNodeWithText("Calm Me Down Now").performClick()
        rule.onNodeWithText("Calm Me Down Now").performClick()
        assertEquals(2, clicks)
    }

    @Test
    fun muteButton_showsMutedWhenNotListening_andListeningWhenListening() {
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state) } }

        rule.onNodeWithContentDescription("Muted - tap to listen").assertIsDisplayed()

        state = CalmPulseUiState(isListening = true,)
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Listening - tap to mute").assertIsDisplayed()
        rule.onAllNodesWithText("Muted", substring = true).assertCountEquals(0)
    }

    @Test
    fun muteButton_callsToggle() {
        var toggles = 0
        setHome(onToggleListening = { toggles++ })
        rule.onNodeWithContentDescription("Muted - tap to listen").performClick()
        assertEquals(1, toggles)
    }

    @Test
    fun primaryAction_hasAComfortableTouchTarget() {
        setHome()
        rule.onNodeWithText("Calm Me Down Now").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun statusWord_saysMutedWhenNotListening_andListeningWhenListening() {
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state) } }

        rule.onNodeWithText("Muted").assertIsDisplayed()
        rule.onNodeWithText("Listening").assertDoesNotExist()

        state = CalmPulseUiState(isListening = true)
        rule.waitForIdle()
        rule.onNodeWithText("Listening").assertIsDisplayed()
        rule.onNodeWithText("Muted").assertDoesNotExist()
    }

    @Test
    fun statusWord_followsTheToggle_inBothDirections() {
        var state by mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { HomeContent(state, onToggleListening = { state = state.copy(isListening = !state.isListening) }) } }

        rule.onNodeWithText("Muted").assertIsDisplayed()
        rule.onNodeWithContentDescription("Muted - tap to listen").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Listening").assertIsDisplayed()
        rule.onNodeWithContentDescription("Listening - tap to mute").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Muted").assertIsDisplayed()
    }

    // --- "I Don't Feel Good Here" (the button leads to the place list, see NavigationUiTest) ---

    @Test
    fun feelUnwellButton_isShownNextToTheMainAction_andIsComfortablyBig() {
        setHome()
        rule.onNodeWithText("Calm Me Down Now").assertIsDisplayed()
        rule.onNodeWithText("I Don't Feel Good Here").assertIsDisplayed().assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun feelUnwellButton_callsItsOwnCallback_notTheCalmMeDownOne() {
        var calmMeDown = 0
        var unwell = 0
        rule.setContent {
            CalmPulseTheme {
                HomeContent(CalmPulseUiState(), onCalmMeDown = { calmMeDown++ }, onFeelUnwellHere = { unwell++ })
            }
        }
        rule.onNodeWithText("I Don't Feel Good Here").performClick()
        assertEquals(1, unwell)
        assertEquals(0, calmMeDown)
    }

    @Test
    fun feelUnwellButton_doesNothingYet_andTheScreenStaysUsable() {
        setHome() // default callback is empty: tapping must not crash or change the screen
        rule.onNodeWithText("I Don't Feel Good Here").performClick()
        rule.onNodeWithText("Calm Me Down Now").assertIsDisplayed()
        rule.onNodeWithText("CalmPulse").assertIsDisplayed()
    }

    // --- Settings button ---

    @Test
    fun settingsButton_isShown_hasAName_andIsComfortablyBig() {
        setHome()
        rule.onNodeWithContentDescription(str(R.string.settings_open)).assertIsDisplayed().assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun settingsButton_callsItsOwnCallback_only() {
        var settings = 0
        var listening = 0
        rule.setContent {
            CalmPulseTheme {
                HomeContent(CalmPulseUiState(), onToggleListening = { listening++ }, onOpenSettings = { settings++ })
            }
        }
        rule.onNodeWithContentDescription(str(R.string.settings_open)).performClick()
        assertEquals(1, settings)
        assertEquals(0, listening)
    }

    // --- Sensitivity selector ---

    @Test
    fun sensitivity_showsThreeOptions_withMediumSelectedByDefault() {
        rule.setContent { CalmPulseTheme { HomeContent(CalmPulseUiState()) } }
        rule.onNodeWithText(str(R.string.sensitivity_label)).assertIsDisplayed()
        Sensitivity.entries.forEach {
            rule.onNodeWithText(str(it.labelRes)).assertIsDisplayed().assertHeightIsAtLeast(48.dp)
        }
        rule.onNodeWithText(str(R.string.sensitivity_medium)).assertIsSelected()
        rule.onNodeWithText(str(R.string.sensitivity_high)).assertIsNotSelected()
    }

    @Test
    fun sensitivity_tapReportsTheChosenOption() {
        val chosen = mutableListOf<Sensitivity>()
        rule.setContent { CalmPulseTheme { HomeContent(CalmPulseUiState(), onSelectSensitivity = { chosen += it }) } }
        Sensitivity.entries.forEach { rule.onNodeWithText(str(it.labelRes)).performClick() }
        assertEquals(Sensitivity.entries.toList(), chosen)
    }
}
