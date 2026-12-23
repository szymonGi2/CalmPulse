package com.example.calmpulse

import com.example.calmpulse.model.BreathingText
import com.example.calmpulse.R
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.CalmingMessage
import com.example.calmpulse.model.SoothingOption
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.CalmDownScreen
import com.example.calmpulse.viewmodel.CalmPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CalmDownScreenUiTest {
    @get:Rule(order = 0)
    val english = EnglishDeviceRule()

    @get:Rule(order = 1)
    val rule = createComposeRule()

    private fun show(
        uiState: CalmPulseUiState = CalmPulseUiState(),
        onBack: () -> Unit = {},
        startBreathing: () -> Unit = {},
        stopBreathing: () -> Unit = {},
        onSelectSoothing: (SoothingOption) -> Unit = {},
        onToggleSoothing: () -> Unit = {},
    ) {
        rule.setContent {
            CalmPulseTheme {
                CalmDownScreen(uiState, onBack, startBreathing, stopBreathing, onSelectSoothing, onToggleSoothing)
            }
        }
    }

    // --- calming texts ---

    @Test
    fun showsTheDefaultCalmingTextAndBackButton() {
        show()
        rule.onNodeWithText("Take a slow breath").assertIsDisplayed()
        rule.onNodeWithText("You are safe. Nothing is needed from you right now.").assertIsDisplayed()
        rule.onNodeWithText("Back").assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun showsTheMessageFromTheState() {
        show(CalmPulseUiState(calmingMessage = CalmingMessage(R.string.calm_title_2, R.string.calm_subtitle_2)))
        rule.onNodeWithText("You are enough").assertIsDisplayed()
        rule.onNodeWithText("Just as you are, right now.").assertIsDisplayed()
        rule.onNodeWithText("Take a slow breath").assertDoesNotExist()
    }

    @Test
    fun everyMessageFromTheList_isShownCompletely() {
        // The screen is set up once and the state is swapped: no message may be cut off or crash the screen.
        val current = showChanging()
        calmingMessages.forEach { message ->
            current.value = CalmPulseUiState(calmingMessage = message)
            rule.waitForIdle()
            rule.onNodeWithText(str(message.titleRes)).assertIsDisplayed()
            rule.onNodeWithText(str(message.subtitleRes)).assertIsDisplayed()
        }
    }

    // --- back button ---

    @Test
    fun backButton_callsOnBack() {
        var backs = 0
        show(onBack = { backs++ })
        rule.onNodeWithText("Back").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun backButton_hasAComfortableTouchTarget() {
        show()
        rule.onNodeWithText("Back").assertHeightIsAtLeast(48.dp)
    }

    // --- breathing exercise button ---

    @Test
    fun startBreathingButton_isShownWhenIdle_andCallsStart() {
        var starts = 0
        show(startBreathing = { starts++ })
        rule.onNodeWithText("Stop Breathing Exercises").assertDoesNotExist()
        rule.onNodeWithText("Start breathing exercises").performClick()
        assertEquals(1, starts)
    }

    @Test
    fun whileBreathing_theButtonBecomesStop_andCallsStopNotStart() {
        var starts = 0
        var stops = 0
        show(CalmPulseUiState(isBreathing = true), startBreathing = { starts++ }, stopBreathing = { stops++ })
        rule.onNodeWithText("Start breathing exercises").assertDoesNotExist()
        rule.onNodeWithText("Stop Breathing Exercises").performClick()
        assertEquals(0, starts)
        assertEquals(1, stops)
    }

    @Test
    fun theCircleShowsTheCurrentCue() {
        show(CalmPulseUiState(isBreathing = true, circleText = BreathingText.Phase(R.string.breathing_in, 3), breathScale = 1f))
        rule.onNodeWithText("Breathe in... 3s").assertIsDisplayed()
    }

    // --- soothing options (rain / vibration) ---

    @Test
    fun selector_showsBothOptions_andMarksTheSelectedOne() {
        show(CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION))
        rule.onNodeWithText("Rain Sounds").assertIsDisplayed()
        rule.onNodeWithText("Gentle Vibration").assertIsDisplayed().assertIsSelected()
    }

    @Test
    fun tappingAnOption_reportsThatOption() {
        val chosen = mutableListOf<SoothingOption>()
        show(onSelectSoothing = { chosen += it })
        rule.onNodeWithText("Gentle Vibration").performClick()
        rule.onNodeWithText("Rain Sounds").performClick()
        assertEquals(listOf(SoothingOption.VIBRATION, SoothingOption.RAIN), chosen)
    }

    @Test
    fun soothingButton_textFollowsTheOptionAndPlayingState() {
        val cases = listOf(
            CalmPulseUiState(selectedSoothing = SoothingOption.RAIN) to "Start rain sounds",
            CalmPulseUiState(selectedSoothing = SoothingOption.RAIN, isSoothingPlaying = true) to "Stop rain sounds",
            CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION) to "Start vibration",
            CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION, isSoothingPlaying = true) to "Stop vibration",
        )
        val current = showChanging()
        cases.forEach { (state, text) ->
            current.value = state
            rule.waitForIdle()
            rule.onNodeWithText(text).assertIsDisplayed().assertIsEnabled()
        }
    }

    @Test
    fun soothingButton_callsToggle_oncePerTap() {
        var toggles = 0
        show(CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION), onToggleSoothing = { toggles++ })
        rule.onNodeWithText("Start vibration").performClick()
        assertEquals(1, toggles)
    }

    @Test
    fun soothingButton_isComfortablyBigToTap() {
        show(CalmPulseUiState(selectedSoothing = SoothingOption.VIBRATION))
        rule.onNodeWithText("Start vibration").assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun unavailableOption_hasADisabledButton() {
        // Guards the "not implemented yet" path: an option with isAvailable = false must not be startable.
        if (SoothingOption.entries.any { !it.isAvailable }) {
            val option = SoothingOption.entries.first { !it.isAvailable }
            show(CalmPulseUiState(selectedSoothing = option))
            rule.onNodeWithText("Start ${if (option == SoothingOption.RAIN) "rain sounds" else "vibration"}").assertIsNotEnabled()
        }
    }

    /** Shows the screen once and returns the state holder; changing its value re-renders the screen. */
    private fun showChanging(): MutableState<CalmPulseUiState> {
        val current = mutableStateOf(CalmPulseUiState())
        rule.setContent { CalmPulseTheme { CalmDownScreen(current.value, {}, {}, {}, {}, {}) } }
        return current
    }
}
