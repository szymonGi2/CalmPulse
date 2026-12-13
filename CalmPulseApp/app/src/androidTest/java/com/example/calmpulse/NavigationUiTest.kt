package com.example.calmpulse

import androidx.activity.ComponentActivity
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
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
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var nav: NavHostController

    private val calmMeDown = "Calm Me Down Now"
    private val exit = "I Feel Better (Exit)"
    private val calmDownText = "Take a slow breath"

    @Before
    fun setUp() {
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

    /** Regression: tapping "I Feel Better" twice in a row used to pop Home too and leave a blank white screen. */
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
            rule.onNodeWithText(calmDownText).assertIsDisplayed()
            rule.onNodeWithText(exit).performClick()
            rule.waitForIdle()
            rule.onNodeWithText(calmMeDown).assertIsDisplayed()
        }
        assertEquals(1, nav.currentBackStack.value.count { it.destination.route == Routes.HOME })
    }
}
