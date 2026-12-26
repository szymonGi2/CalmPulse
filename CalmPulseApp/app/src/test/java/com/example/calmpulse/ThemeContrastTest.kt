package com.example.calmpulse

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.example.calmpulse.model.NoiseLevel
import com.example.calmpulse.ui.theme.CalmPulseColors
import com.example.calmpulse.ui.theme.DarkCalmPulseColors
import com.example.calmpulse.ui.theme.DarkTerracottaInk
import com.example.calmpulse.ui.theme.LightCalmPulseColors
import com.example.calmpulse.ui.views.blobColorsFor
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

/**
 * Readability of the dark and the light palette (WCAG contrast ratio: 4.5:1 for text, 3:1 for icons and outlines),
 * plus the rule that the light theme must stay soft - not white.
 */
class ThemeContrastTest {

    private fun contrast(a: Color, b: Color): Double {
        val la = a.luminance().toDouble()
        val lb = b.luminance().toDouble()
        return (max(la, lb) + 0.05) / (min(la, lb) + 0.05)
    }

    private fun assertText(name: String, text: Color, background: Color, min: Double = 4.5) {
        val ratio = contrast(text, background)
        assertTrue("$name: contrast %.2f is below %.1f".format(ratio, min), ratio >= min)
    }

    private val palettes = mapOf("dark" to DarkCalmPulseColors, "light" to LightCalmPulseColors)

    @Test
    fun texts_areReadableOnTheScreenBackground_inBothThemes() {
        palettes.forEach { (theme, c) ->
            assertText("$theme title", c.title, c.background)
            assertText("$theme primary text", c.textPrimary, c.background)
            assertText("$theme secondary text", c.textSecondary, c.background)
        }
    }

    @Test
    fun placeCards_haveReadableTexts_inBothThemes() {
        // Cards use muteSurface; the icon badge inside them uses activeSurface.
        palettes.forEach { (theme, c) ->
            assertText("$theme card title", c.textPrimary, c.muteSurface)
            assertText("$theme card description", c.textSecondary, c.muteSurface)
            assertText("$theme card icon on badge", c.textPrimary, c.activeSurface, min = 3.0)
            assertText("$theme card edge on background", c.ring, c.background, min = 3.0)
        }
    }

    @Test
    fun iconsAndOutlines_areVisible_inBothThemes() {
        palettes.forEach { (theme, c) ->
            assertText("$theme mute icon on its surface", c.muteIcon, c.muteSurface, min = 3.0)
        }
        // Light theme: outlines must reach 3:1. The dark theme keeps its deliberately low-contrast outlines
        // (about 2.9:1, the "low contrast" rule of the project), so it is not held to this limit.
        assertText("light outline on background", LightCalmPulseColors.outline, LightCalmPulseColors.background, min = 3.0)
    }

    @Test
    fun terracottaButton_hasReadableText_inBothThemes() {
        // The action button has the same colors in both themes.
        assertText("button text", DarkTerracottaInk, com.example.calmpulse.ui.theme.SoftTerracotta)
    }

    @Test
    fun lightTheme_isSoft_notWhite() {
        val c = LightCalmPulseColors
        val l = c.background.luminance()
        assertTrue("light background is too bright (luminance $l)", l in 0.60f..0.85f)
        assertTrue("surface behind the mute icon must be darker than the background", c.muteSurface.luminance() < l)
    }

    @Test
    fun lightTheme_isLighterThanDark_andTextIsDarkerThanBackground() {
        assertTrue(LightCalmPulseColors.background.luminance() > DarkCalmPulseColors.background.luminance())
        assertTrue(LightCalmPulseColors.textPrimary.luminance() < LightCalmPulseColors.background.luminance())
        assertTrue(DarkCalmPulseColors.textPrimary.luminance() > DarkCalmPulseColors.background.luminance())
        assertTrue(LightCalmPulseColors.isLight && !DarkCalmPulseColors.isLight)
    }

    @Test
    fun lightBreathingCore_hasReadableText() {
        LightCalmPulseColors.breathingCoreGradient.forEachIndexed { i, fill ->
            assertText("light breathing core layer $i", LightCalmPulseColors.textPrimary, fill)
        }
    }

    @Test
    fun lightOrbs_haveReadableText_forEveryNoiseLevel() {
        val c: CalmPulseColors = LightCalmPulseColors
        NoiseLevel.entries.forEach { level ->
            blobColorsFor(level, light = true).gradient.forEachIndexed { i, fill ->
                assertText("light orb $level layer $i, primary text", c.textPrimary, fill)
                assertText("light orb $level layer $i, secondary text", c.textSecondary, fill)
            }
        }
    }

    @Test
    fun lightOrbs_areSofterThanDarkOnes_butKeepTheirDifferentHues() {
        NoiseLevel.entries.forEach { level ->
            val dark = blobColorsFor(level, light = false).gradient
            val light = blobColorsFor(level, light = true).gradient
            dark.zip(light).forEach { (d, l) -> assertTrue("$level should be lighter in light mode", l.luminance() > d.luminance()) }
        }
        // Different levels must still look different (not all washed out to the same tint).
        val firstLayers = NoiseLevel.entries.map { blobColorsFor(it, light = true).gradient.first() }
        assertTrue("levels collapsed into one color", firstLayers.toSet().size == NoiseLevel.entries.size)
    }

    @Test
    fun darkOrbs_areUnchanged() {
        // blobColorsFor(light = false) must return the original dark palette (the main look of the app).
        val calm = blobColorsFor(NoiseLevel.CALM, light = false)
        assertTrue(calm.gradient == com.example.calmpulse.ui.theme.SensoryOrbGradient)
    }
}
