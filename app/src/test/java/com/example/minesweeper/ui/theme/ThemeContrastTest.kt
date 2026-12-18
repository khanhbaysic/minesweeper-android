package com.example.minesweeper.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toArgb
import com.example.minesweeper.data.ThemeCatalog
import com.example.minesweeper.data.ThemeColors
import com.example.minesweeper.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class ThemeContrastTest {
    @Test
    fun boardTextIsReadable() {
        for ((mode, palette) in ThemePalettes) {
            assertContrast(palette.text, palette.background)
            assertContrast(palette.onAccent, palette.accent)
            if (mode != ThemeMode.LIGHT) assertContrast(palette.accent, palette.background)
            assertContrast(palette.victoryOutline ?: palette.text, palette.accent, minimum = 3f)
        }
    }

    @Test
    fun flagTilesAndTheDetonatedMineHaveReadableIcons() {
        for (palette in ThemePalettes.values) {
            assertContrast(palette.text, palette.flaggedCellBackground)
            assertTrue(palette.flaggedCellBackground != palette.background)
            assertTrue(palette.flaggedCellBackground != palette.accent)
        }
        assertContrast(detonationInk, detonationBackground)
    }

    @Test
    fun palettesHaveThreeBaseColors() {
        for (palette in ThemePalettes.values) {
            assertEquals(3, setOf(palette.accent, palette.background, palette.baseText, palette.onAccent).size)
        }
        assertEquals(Color.Black, LightPalette.baseText)
        assertEquals(Color.White, DarkPalette.baseText)
    }

    @Test
    fun mainTextHasAVisibleAccentTintAcrossThemes() {
        for (palette in ThemePalettes.values) {
            val largestChannelShift = maxOf(
                abs(palette.text.red - palette.baseText.red),
                abs(palette.text.green - palette.baseText.green),
                abs(palette.text.blue - palette.baseText.blue)
            )
            assertTrue(largestChannelShift >= .10f)
        }
    }

    @Test
    fun primaryActionsAndHistoryHighlightHaveReadableForegrounds() {
        for (scheme in ThemeSchemes.values) {
            assertContrast(scheme.onPrimary, scheme.primary)
            assertContrast(scheme.onPrimaryContainer, scheme.primaryContainer)
        }
    }

    @Test
    fun panelTextIsReadableOverBothBoardFills() {
        for (palette in ThemePalettes.values) {
            assertContrast(palette.text, palette.panelBackground.compositeOver(palette.background))
            assertContrast(palette.text, palette.panelBackground.compositeOver(palette.accent))
        }
    }

    @Test
    fun settingsTitlesUseTheAccentAtReadableContrast() {
        for (palette in ThemePalettes.values) {
            assertContrast(palette.settingsTitleColor, palette.background)
            if (contrastRatio(palette.accent, palette.background) >= 4.5f) {
                assertEquals(palette.accent, palette.settingsTitleColor)
            } else {
                assertTrue(palette.settingsTitleColor != palette.text)
            }
        }
    }

    @Test
    fun systemResolvesToTheOriginalThemesAndManualThemesStayFixed() {
        assertEquals(ThemeMode.entries.toSet() - ThemeMode.SYSTEM, ThemePalettes.keys)
        assertEquals(ThemeMode.LIGHT, ThemeMode.SYSTEM.resolved(systemDark = false))
        assertEquals(ThemeMode.DARK, ThemeMode.SYSTEM.resolved(systemDark = true))
        for (mode in ThemePalettes.keys) {
            assertEquals(mode, mode.resolved(systemDark = false))
            assertEquals(mode, mode.resolved(systemDark = true))
        }
    }

    @Test
    fun customColorsStayExactAndDerivedInkFitsTheSurfaces() {
        val pairs = listOf(
            Color(0xFF6A287E) to Color(0xFFFFF7FA),
            Color(0xFF65EEC7) to Color(0xFF0D1F24),
            Color(0xFF949494) to Color.White,
            Color.White to Color(0xFF757575),
            Color.Black to Color(0xFF767676),
            Color(0xFF737577) to Color(0xFF737577)
        )
        for ((accent, background) in pairs) {
            val colors = ThemeColors(accent.toArgb(), background.toArgb())
            assertTrue(colors.isOpaque)
            val palette = customPalette(colors)
            assertEquals(accent, palette.accent)
            assertEquals(background, palette.background)
            assertContrast(palette.text, background)
            assertContrast(palette.onAccent, accent)
            assertContrast(palette.onFlaggedCell, palette.flaggedCellBackground)
            for (fill in listOf(accent, background, palette.flaggedCellBackground, detonationBackground)) {
                val panel = palette.panelBackground.compositeOver(fill)
                assertContrast(palette.panelInk, panel)
                assertContrast(palette.selectionRing, panel, minimum = 3f)
            }
        }
    }

    @Test
    fun themeColorsMustBeOpaque() {
        assertFalse(ThemeColors(0x7FFFFFFF, Color.Black.toArgb()).isOpaque)
    }

    @Test
    fun ordinaryCustomTextUsesAnAccentTint() {
        val accent = Color(0xFF6A287E)
        val palette = customPalette(ThemeColors(accent.toArgb(), Color.White.toArgb()))
        assertTrue(palette.text != Color.Black && palette.text != accent)
        assertContrast(palette.text, palette.background)
    }

    @Test
    fun catalogResolvesSavedCustomColorsAndKeepsSystemWithHiddenPresets() {
        val colors = ThemeColors(0xFF6A287E.toInt(), 0xFFFFF7FA.toInt())
        val catalog = ThemeCatalog.defaults().delete("LIGHT").delete("DARK")
            .save(null, colors) { paletteForTheme(it, DarkPalette).asThemeColors() }
        assertEquals(customPalette(colors), paletteForTheme(catalog.selected, DarkPalette))
        val system = catalog.select("SYSTEM").selected
        assertEquals(LightPalette, paletteForTheme(system, LightPalette))
        assertEquals(DarkPalette, paletteForTheme(system, DarkPalette))
    }

    private fun assertContrast(foreground: Color, background: Color, minimum: Float = 4.5f) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$foreground on $background has contrast $ratio", ratio >= minimum)
    }
}
