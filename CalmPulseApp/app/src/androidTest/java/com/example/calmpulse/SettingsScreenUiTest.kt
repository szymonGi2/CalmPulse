package com.example.calmpulse

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import com.example.calmpulse.model.AppLanguage
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.PrivacyInfoScreen
import com.example.calmpulse.ui.views.SettingsScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SettingsScreenUiTest {
    @get:Rule
    val rule = createComposeRule()

    private fun show(
        selected: AppLanguage = AppLanguage.SYSTEM,
        onSelectLanguage: (AppLanguage) -> Unit = {},
        onOpenPrivacy: () -> Unit = {},
        onBack: () -> Unit = {},
    ) = rule.setContent {
        CalmPulseTheme { SettingsScreen(selected, onSelectLanguage, onOpenPrivacy, onBack) }
    }

    private fun name(language: AppLanguage) = str(language.nameRes)

    @Test
    fun showsTheTitle_thePrivacyCard_andEveryLanguage() {
        show()
        rule.onNodeWithText(str(R.string.settings_title)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.settings_privacy_title)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.settings_privacy_subtitle)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.settings_language_title)).assertIsDisplayed()
        // The list can be longer than a small screen, so scroll to each row.
        AppLanguage.entries.forEach { rule.onNodeWithText(name(it)).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun languageNames_areWrittenInTheirOwnLanguage() {
        val names = AppLanguage.entries.filter { it.tag != null }.map { name(it) }
        assertEquals(listOf("English", "Deutsch", "Español", "Français", "Polski", "Português"), names)
    }

    @Test
    fun onlyTheChosenLanguage_isMarkedAsSelected() {
        var chosen by mutableStateOf(AppLanguage.SYSTEM)
        rule.setContent { CalmPulseTheme { SettingsScreen(chosen, {}, {}, {}) } }
        AppLanguage.entries.forEach { current ->
            chosen = current
            rule.waitForIdle()
            AppLanguage.entries.forEach {
                val row = rule.onNodeWithText(name(it)).performScrollTo()
                if (it == current) row.assertIsSelected() else row.assertIsNotSelected()
            }
        }
    }

    @Test
    fun tappingALanguage_reportsExactlyThatLanguage() {
        val chosen = mutableListOf<AppLanguage>()
        show(onSelectLanguage = { chosen += it })
        AppLanguage.entries.forEach { rule.onNodeWithText(name(it)).performScrollTo().performClick() }
        assertEquals(AppLanguage.entries.toList(), chosen)
    }

    @Test
    fun privacyCard_opensThePrivacyText_andDoesNotGoBack() {
        var opened = 0
        var backs = 0
        show(onOpenPrivacy = { opened++ }, onBack = { backs++ })
        rule.onNodeWithText(str(R.string.settings_privacy_title)).performClick()
        assertEquals(1, opened)
        assertEquals(0, backs)
    }

    @Test
    fun backButton_callsOnBack() {
        var backs = 0
        show(onBack = { backs++ })
        rule.onNodeWithText(str(R.string.back)).performClick()
        assertEquals(1, backs)
    }

    @Test
    fun rowsAndButtons_haveAComfortableTouchTarget() {
        show()
        AppLanguage.entries.forEach { rule.onNodeWithText(name(it)).performScrollTo().assertHeightIsAtLeast(48.dp) }
        rule.onNodeWithText(str(R.string.settings_privacy_title)).assertHeightIsAtLeast(48.dp)
        rule.onNodeWithText(str(R.string.back)).assertHeightIsAtLeast(48.dp)
    }

    // --- The text about the microphone and notifications ---

    @Test
    fun privacyText_showsBothSections_andABackButton() {
        var backs = 0
        rule.setContent { CalmPulseTheme { PrivacyInfoScreen(onBack = { backs++ }) } }
        rule.onNodeWithText(str(R.string.settings_privacy_title)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_mic_heading)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_mic_text)).assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_location_heading)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_location_text)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_notif_heading)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(str(R.string.privacy_notif_text)).performScrollTo().assertIsDisplayed()
        rule.onNodeWithText(str(R.string.back)).assertHeightIsAtLeast(48.dp).performClick()
        assertEquals(1, backs)
    }
}
