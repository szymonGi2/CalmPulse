package com.example.calmpulse

import android.content.res.Configuration
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.platform.app.InstrumentationRegistry
import com.example.calmpulse.ui.theme.CalmPulseTheme
import com.example.calmpulse.ui.views.BreathingExerciseCircle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import java.util.Locale

/** A breathing phase ("Wstrzymaj... 3 s") fits in one line of the circle in every language. */
class BreathingCircleTextUiTest {
    @get:Rule
    val rule = createComposeRule()

    private val target = InstrumentationRegistry.getInstrumentation().targetContext

    private fun localized(tag: String) = target.createConfigurationContext(
        Configuration(target.resources.configuration).apply { setLocale(Locale.forLanguageTag(tag)) }
    )

    @Test
    fun everyPhase_staysInOneLine_inEveryLanguage_withSmallAndLargeCircle() {
        val cases = listOf("en", "de", "es", "fr", "pl", "pt").flatMap { tag ->
            val context = localized(tag)
            listOf(R.string.breathing_in, R.string.breathing_hold, R.string.breathing_out)
                .flatMap { phase -> listOf(0f, 1f).map { Triple(context, context.getString(phase, 4), it) } }
        }
        var current by mutableStateOf(cases.first())
        rule.setContent {
            val (context, text, scale) = current
            CompositionLocalProvider(LocalContext provides context) {
                CalmPulseTheme {
                    BreathingExerciseCircle(text = text, breathScale = scale, singleLine = true)
                }
            }
        }

        cases.forEach { case ->
            current = case
            rule.waitForIdle()
            val layouts = mutableListOf<TextLayoutResult>()
            rule.onNodeWithText(case.second).performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(layouts) }
            assertEquals("lines of \"${case.second}\"", 1, layouts.first().lineCount)
            assertFalse("\"${case.second}\" is cut off", layouts.first().hasVisualOverflow)
        }
    }
}
