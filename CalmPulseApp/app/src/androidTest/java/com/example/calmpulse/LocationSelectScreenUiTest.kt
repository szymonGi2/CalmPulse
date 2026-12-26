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
    @get:Rule(order = 0)
    val english = EnglishDeviceRule()

    @get:Rule(order = 1)
    val rule = createComposeRule()

    private fun show(onBack: () -> Unit = {}, onPlaceSelected: (QuietPlaces) -> Unit = {}) {
        rule.setContent { CalmPulseTheme { LocationSelectScreen(onBack, onPlaceSelected) } }
    }

    @Test
    fun showsTheQuestionAtTheTop_andEveryPlace() {
        show()
        rule.onNodeWithText("Where do you want to go?").assertIsDisplayed()
        QuietPlaces.entries.forEach { rule.onNodeWithText(str(it.labelRes)).assertIsDisplayed() }
        rule.onNodeWithText("Back").assertIsDisplayed()
    }

    @Test
    fun tappingAPlace_reportsExactlyThatPlace() {
        val chosen = mutableListOf<QuietPlaces>()
        show(onPlaceSelected = { chosen += it })
        QuietPlaces.entries.forEach { rule.onNodeWithText(str(it.labelRes)).performClick() }
        assertEquals(QuietPlaces.entries.toList(), chosen)
    }

    @Test
    fun tappingAPlace_doesNotGoBack() {
        var backs = 0
        show(onBack = { backs++ })
        rule.onNodeWithText(str(QuietPlaces.PARK.labelRes)).performClick()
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
        rule.onNodeWithText(str(R.string.location_off_title)).assertDoesNotExist()
        rule.onNodeWithText(str(R.string.location_turn_on)).assertDoesNotExist()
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
        rule.onNodeWithText(str(R.string.location_off_title)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.location_turn_on)).assertHeightIsAtLeast(48.dp).performClick()
        rule.onNodeWithText(str(QuietPlaces.PARK.labelRes)).performClick()
        assertEquals(1, turnOn)
        assertEquals(listOf(QuietPlaces.PARK), chosen)
    }

    @Test
    fun buttons_haveAComfortableTouchTarget() {
        show()
        QuietPlaces.entries.forEach { rule.onNodeWithText(str(it.labelRes)).assertHeightIsAtLeast(48.dp) }
        rule.onNodeWithText("Back").assertHeightIsAtLeast(48.dp)
    }
}
