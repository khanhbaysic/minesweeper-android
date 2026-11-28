package com.example.minesweeper.ui.theme

import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeContrastTest {
    @Test
    fun lightCluesAreReadableOnOpenedCells() = assertClueContrast(LightBoardColors)

    @Test
    fun darkCluesAreReadableOnOpenedCells() = assertClueContrast(DarkBoardColors)

    private fun assertClueContrast(palette: BoardColors) {
        val background = palette.opened.luminance()
        for (number in 1..8) {
            val foreground = palette.clues[number].luminance()
            val contrast = (maxOf(background, foreground) + .05f) /
                (minOf(background, foreground) + .05f)
            assertTrue("Clue $number has contrast $contrast", contrast >= 4.5f)
        }
    }
}
