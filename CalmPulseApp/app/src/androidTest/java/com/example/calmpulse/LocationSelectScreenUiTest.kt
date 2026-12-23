package com.example.calmpulse

import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.QuietPlaces
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.LocationSelectScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LocationSelectScreenUiTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show(onBack: () -> Unit = {}, onPlaceSelected: (QuietPlaces) -> Unit = {}) {
        rule.setContent { CalmPulseTheme { LocationSelectScreen(onBack, onPlaceSelected) } }
    }

    @Test
    fun showsTheQuestionAtTheTop_andEveryPlace() {
        show()
        rule.onNodeWithText("Where do you want to go?").assertIsDisplayed()
        QuietPlaces.entries.forEach { rule.onNodeWithText(it.label).assertIsDisplayed() }
        rule.onNodeWithText("Back").assertIsDisplayed()
    }

    @Test
    fun tappingAPlace_reportsExactlyThatPlace() {
        val chosen = mutableListOf<QuietPlaces>()
        show(onPlaceSelected = { chosen += it })
        QuietPlaces.entries.forEach { rule.onNodeWithText(it.label).performClick() }
        assertEquals(QuietPlaces.entries.toList(), chosen)
    }

    @Test
    fun tappingAPlace_doesNotGoBack() {
        var backs = 0
        show(onBack = { backs++ })
        rule.onNodeWithText(QuietPlaces.PARK.label).performClick()
        assertEquals(0, backs)
    }

    @Test
    fun backButton_callsOnBack() {
        var backs = 0
        show(onBack = { backs++ })
        rule.onNodeWithText("Back").performClick()
        assertEquals(1, backs)
    }

    @Test
    fun locationNote_isHiddenWhileLocationIsOn() {
        show()
        rule.onNodeWithText("Location is off").assertDoesNotExist()
        rule.onNodeWithText("Turn on location").assertDoesNotExist()
    }

    @Test
    fun locationOff_showsTheNote_andThePlacesStayUsable() {
        var turnOn = 0
        val chosen = mutableListOf<QuietPlaces>()
        rule.setContent {
            CalmPulseTheme {
                LocationSelectScreen(
                    onBack = {},
                    onPlaceSelected = { chosen += it },
                    isLocationOff = true,
                    onTurnOnLocation = { turnOn++ },
                )
            }
        }
        rule.onNodeWithText("Location is off").assertIsDisplayed()
        rule.onNodeWithText("Turn on location").assertHeightIsAtLeast(48.dp).performClick()
        rule.onNodeWithText(QuietPlaces.PARK.label).performClick()
        assertEquals(1, turnOn)
        assertEquals(listOf(QuietPlaces.PARK), chosen)
    }

    @Test
    fun buttons_haveAComfortableTouchTarget() {
        show()
        QuietPlaces.entries.forEach { rule.onNodeWithText(it.label).assertHeightIsAtLeast(48.dp) }
        rule.onNodeWithText("Back").assertHeightIsAtLeast(48.dp)
    }
}
