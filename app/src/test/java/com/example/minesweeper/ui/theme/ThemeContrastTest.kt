package com.example.minesweeper.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import com.example.minesweeper.data.ThemeMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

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
    fun originalCluesAndBoardMarkersRemainReadable() {
        for ((mode, palette) in ThemePalettes) {
            val marks = palette.boardMarks
            assertEquals(if (mode.isDark) DarkPalette.boardMarks else LightPalette.boardMarks, marks)
            assertEquals(8, marks.clues.distinct().size)
            for (clue in marks.clues) assertContrast(clue, palette.background)
            assertContrast(marks.onFlag, marks.flag)
            assertContrast(marks.onIncorrectFlag, marks.incorrectFlag)
            assertContrast(marks.onDetonation, marks.detonation)
        }
    }

    @Test
    fun palettesHaveThreeBaseColors() {
        for (palette in ThemePalettes.values) {
            assertEquals(3, setOf(palette.accent, palette.background, palette.text, palette.onAccent).size)
        }
        assertEquals(Color.Black, LightPalette.text)
        assertEquals(Color.White, DarkPalette.text)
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

    private fun assertContrast(foreground: Color, background: Color, minimum: Float = 4.5f) {
        val ratio = contrastRatio(foreground, background)
        assertTrue("$foreground on $background has contrast $ratio", ratio >= minimum)
    }
}
