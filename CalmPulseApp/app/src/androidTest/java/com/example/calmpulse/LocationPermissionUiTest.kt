package com.example.calmpulse

import android.Manifest
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.core.app.ActivityOptionsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.HomeScreen
import com.example.calmpulse.viewmodel.CalmPulseViewModel
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

/**
 * When the location question is asked (ADR-027). The system dialog is replaced by a fake result registry, and the
 * permission state by a context wrapper, so the tests do not depend on what is granted on the device.
 */
class LocationPermissionUiTest {
    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private val button = "I Don't Feel Good Here"
    private val requests = mutableListOf<Any?>()
    private var lastRequestCode = 0
    private var listOpened = 0

    private val registry = object : ActivityResultRegistry() {
        override fun <I, O> onLaunch(
            requestCode: Int,
            contract: ActivityResultContract<I, O>,
            input: I,
            options: ActivityOptionsCompat?,
        ) {
            requests += input
            lastRequestCode = requestCode
        }
    }

    private val registryOwner = object : ActivityResultRegistryOwner {
        override val activityResultRegistry: ActivityResultRegistry = registry
    }

    private fun showHome(granted: Boolean) {
        val context: Context = object : ContextWrapper(rule.activity) {
            override fun checkPermission(permission: String, pid: Int, uid: Int): Int =
                if (granted) PackageManager.PERMISSION_GRANTED else PackageManager.PERMISSION_DENIED
        }
        val viewModel = rule.runOnUiThread { ViewModelProvider(rule.activity)[CalmPulseViewModel::class.java] }
        rule.setContent {
            CompositionLocalProvider(
                LocalContext provides context,
                LocalActivityResultRegistryOwner provides registryOwner,
            ) {
                CalmPulseTheme {
                    HomeScreen(viewModel, onCalmMeDown = {}, onFeelUnwellHere = { listOpened++ }, onOpenSettings = {})
                }
            }
        }
    }

    private fun answer(granted: Boolean) {
        rule.runOnUiThread { registry.dispatchResult(lastRequestCode, granted) }
        rule.waitForIdle()
    }

    @Test
    fun openingTheApp_andCalmMeDown_askForNothing() {
        showHome(granted = false)
        rule.onNodeWithText("Calm Me Down Now").performClick()
        rule.waitForIdle()
        assertEquals(emptyList<Any?>(), requests)
    }

    @Test
    fun theButton_asksForApproximateLocationOnly_beforeOpeningTheList() {
        showHome(granted = false)
        rule.onNodeWithText(button).performClick()
        rule.waitForIdle()
        assertEquals(listOf<Any?>(Manifest.permission.ACCESS_COARSE_LOCATION), requests)
        assertEquals(0, listOpened)
    }

    @Test
    fun afterAllowing_theListOpens() {
        showHome(granted = false)
        rule.onNodeWithText(button).performClick()
        answer(granted = true)
        assertEquals(1, listOpened)
    }

    @Test
    fun afterRefusing_theListStillOpens() {
        showHome(granted = false)
        rule.onNodeWithText(button).performClick()
        answer(granted = false)
        assertEquals(1, listOpened)
    }

    @Test
    fun withThePermissionAlreadyGiven_theListOpensWithoutAQuestion() {
        showHome(granted = true)
        rule.onNodeWithText(button).performClick()
        rule.waitForIdle()
        assertEquals(emptyList<Any?>(), requests)
        assertEquals(1, listOpened)
    }
}
