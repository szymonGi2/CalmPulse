package com.example.calmpulse

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.CalmDownScreen
import com.example.calmpulse.viewmodel.CalmPulseUiState
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CalmDownScreenUiTest {
    @get:Rule
    val rule = createComposeRule()

    @Test
    fun showsCalmingTextAndExitButton() {
        rule.setContent { CalmPulseTheme { CalmDownScreen(uiState = CalmPulseUiState(), onBack = {}) } }
        rule.onNodeWithText("Take a slow breath").assertIsDisplayed()
        rule.onNodeWithText("You are safe. Nothing is needed from you right now.").assertIsDisplayed()
        rule.onNodeWithText("I Feel Better (Exit)").assertIsDisplayed().assertIsEnabled()
    }

    @Test
    fun exitButton_callsOnBack() {
        var backs = 0
        rule.setContent { CalmPulseTheme { CalmDownScreen(uiState = CalmPulseUiState(), onBack = { backs++ }) } }
        rule.onNodeWithText("I Feel Better (Exit)").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun exitButton_hasAComfortableTouchTarget() {
        rule.setContent { CalmPulseTheme { CalmDownScreen(uiState = CalmPulseUiState(), onBack = {}) } }
        rule.onNodeWithText("I Feel Better (Exit)").assertHeightIsAtLeast(48.dp)
    }
}
