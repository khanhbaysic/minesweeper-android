package com.example.minesweeper.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun lightCluesAreReadableOnOpenedCells() = assertClueContrast(LightBoardColors)

    @Test
    fun darkCluesAreReadableOnOpenedCells() = assertClueContrast(DarkBoardColors)

    @Test
    fun primaryActionsHistoryAndDetonationHaveReadableForegrounds() {
        for (scheme in listOf(LightScheme, DarkScheme)) {
            assertContrast(scheme.onPrimary, scheme.primary)
            assertContrast(scheme.onPrimaryContainer, scheme.primaryContainer)
            assertContrast(scheme.error, scheme.background)
        }
        for (board in listOf(LightBoardColors, DarkBoardColors)) {
            assertContrast(board.explosionInk, board.explosion)
        }
    }

    private fun assertClueContrast(palette: BoardColors) {
        for (number in 1..8) {
            assertContrast(palette.clues[number], palette.opened)
        }
    }

    private fun assertContrast(foreground: Color, background: Color) {
        val ink = foreground.luminance()
        val surface = background.luminance()
        val ratio = (maxOf(ink, surface) + .05f) / (minOf(ink, surface) + .05f)
        assertTrue("$foreground on $background has contrast $ratio", ratio >= 4.5f)
    }
}
