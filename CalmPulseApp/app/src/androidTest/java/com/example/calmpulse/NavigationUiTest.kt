package com.example.calmpulse

import android.Manifest
import androidx.activity.ComponentActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.calmpulse.model.AppLanguage
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.model.calmingMessages
import com.example.calmpulse.ui.navigation.CalmPulseNavHost
import com.example.calmpulse.ui.navigation.Routes
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.viewmodel.CalmPulseViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/** Navigation Home <-> CalmDown, including the regression test for the blank (white) screen bug. */
class NavigationUiTest {
    @get:Rule(order = 0)
    val english = EnglishDeviceRule()

    @get:Rule(order = 1)
    val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var nav: NavHostController

    private val calmMeDown = "Calm Me Down Now"
    private val exit = "Back"
    private val calmDownText = "Take a slow breath"

    @Before
    fun setUp() {
        // Without it the system permission dialog would cover the app (the question itself: LocationPermissionUiTest).
        InstrumentationRegistry.getInstrumentation().run {
            uiAutomation.grantRuntimePermission(targetContext.packageName, Manifest.permission.ACCESS_COARSE_LOCATION)
        }
        rule.setContent {
            CalmPulseTheme {
                nav = rememberNavController()
                val viewModel = remember { ViewModelProvider(rule.activity)[CalmPulseViewModel::class.java] }
                CalmPulseNavHost(viewModel = viewModel, navController = nav)
            }
        }
    }

    private fun route() = nav.currentBackStackEntry?.destination?.route
    private fun entries(route: String) = nav.currentBackStack.value.count { it.destination.route == route }

    @Test
    fun startsOnHome() {
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun calmMeDown_opensTheQuietScreen_andExitGoesBack() {
        rule.onNodeWithText(calmMeDown).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(calmDownText).assertIsDisplayed()
        assertEquals(Routes.CALM_DOWN, route())

        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun systemBack_fromTheQuietScreen_returnsToHome() {
        rule.onNodeWithText(calmMeDown).performClick()
        rule.waitForIdle()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        assertEquals(Routes.HOME, route())
    }

    /** Regression: tapping "Back" twice in a row used to pop Home too and leave a blank white screen. */
    @Test
    fun doubleTapOnExit_neverEmptiesTheBackStack() {
        rule.onNodeWithText(calmMeDown).performClick()
        rule.waitForIdle()

        rule.mainClock.autoAdvance = false // the second tap lands in the middle of the transition
        rule.onNodeWithText(exit).performClick()
        rule.onNodeWithText(exit).performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()

        assertNotNull("back stack must never become empty", nav.currentBackStackEntry)
        assertEquals(Routes.HOME, route())
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
    }

    @Test
    fun manyTapsOnExit_stillLeaveHomeVisible() {
        rule.onNodeWithText(calmMeDown).performClick()
        rule.waitForIdle()
        rule.mainClock.autoAdvance = false
        repeat(10) { rule.onNodeWithText(exit).performClick() }
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()

        assertEquals(Routes.HOME, route())
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
    }

    @Test
    fun doubleTapOnCalmMeDown_opensOnlyOneQuietScreen() {
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText(calmMeDown).performClick()
        rule.onNodeWithText(calmMeDown).performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()

        assertEquals(1, entries(Routes.CALM_DOWN))
        rule.onNodeWithText(exit).performClick() // one exit is enough to get back
        rule.waitForIdle()
        assertEquals(Routes.HOME, route())
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
    }

    @Test
    fun repeatedRoundTrips_stayStable() {
        repeat(15) {
            rule.onNodeWithText(calmMeDown).performClick()
            rule.waitForIdle()
            // every visit shows the next calming message, so check the one that belongs to this round
            rule.onNodeWithText(str(calmingMessages[it % calmingMessages.size].titleRes)).assertIsDisplayed()
            rule.onNodeWithText(exit).performClick()
            rule.waitForIdle()
            rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        }
        assertEquals(1, nav.currentBackStack.value.count { it.destination.route == Routes.HOME })
    }

    @Test
    fun calmingMessage_isDifferentOnTheNextVisit_andCyclesThroughTheList() {
        val titles = mutableListOf<String>()
        repeat(calmingMessages.size + 1) {
            rule.onNodeWithText(calmMeDown).performClick()
            rule.waitForIdle()
            val expected = calmingMessages[it % calmingMessages.size]
            rule.onNodeWithText(str(expected.titleRes)).assertIsDisplayed()
            rule.onNodeWithText(str(expected.subtitleRes)).assertIsDisplayed()
            titles += str(expected.titleRes)
            rule.onNodeWithText(exit).performClick()
            rule.waitForIdle()
        }
        // after a full round the first message is back
        assertEquals(titles.first(), titles.last())
        assertEquals(calmingMessages.size, titles.dropLast(1).toSet().size)
    }

    @Test
    fun feelUnwell_opensThePlaceList_andBackReturnsHome() {
        rule.onNodeWithText("I Don't Feel Good Here").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Where do you want to go?").assertIsDisplayed()
        assertEquals(Routes.SELECT_LOCATION, route())

        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun feelUnwell_doubleTap_opensOnlyOnePlaceList() {
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("I Don't Feel Good Here").performClick()
        rule.onNodeWithText("I Don't Feel Good Here").performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals(1, entries(Routes.SELECT_LOCATION))
        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        assertEquals(Routes.HOME, route())
    }

    // --- Settings ---

    private fun openSettings() {
        rule.onNodeWithContentDescription(str(R.string.settings_open)).performClick()
        rule.waitForIdle()
    }

    @Test
    fun settings_opensFromHome_andBackReturnsHome() {
        openSettings()
        rule.onNodeWithText(str(R.string.settings_title)).assertIsDisplayed()
        assertEquals(Routes.SETTINGS, route())

        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun settings_privacyText_opensFromSettings_andBackReturnsToSettings() {
        openSettings()
        rule.onNodeWithText(str(R.string.settings_privacy_title)).performClick()
        rule.waitForIdle()
        rule.onNodeWithText(str(R.string.privacy_mic_heading)).assertIsDisplayed()
        assertEquals(Routes.PRIVACY_INFO, route())

        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        assertEquals(Routes.SETTINGS, route())
        rule.onNodeWithText(str(R.string.settings_title)).assertIsDisplayed()

        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun settings_systemBack_walksBackOneScreenAtATime() {
        openSettings()
        rule.onNodeWithText(str(R.string.settings_privacy_title)).performClick()
        rule.waitForIdle()
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(Routes.SETTINGS, route())
        rule.runOnUiThread { rule.activity.onBackPressedDispatcher.onBackPressed() }
        rule.waitForIdle()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun settings_doubleTap_opensOnlyOneSettingsScreen() {
        rule.mainClock.autoAdvance = false
        rule.onNodeWithContentDescription(str(R.string.settings_open)).performClick()
        rule.onNodeWithContentDescription(str(R.string.settings_open)).performClick()
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        assertEquals(1, entries(Routes.SETTINGS))
        rule.onNodeWithText(exit).performClick()
        rule.waitForIdle()
        assertEquals(Routes.HOME, route())
    }

    @Test
    fun settings_showsTheLanguageOfTheApp_asTheChosenOne() {
        openSettings()
        // Nothing was picked, so "System default" is the marked one (the test does not change the language).
        rule.onNodeWithText(str(AppLanguage.SYSTEM.nameRes)).performScrollTo().assertIsSelected()
    }
}
