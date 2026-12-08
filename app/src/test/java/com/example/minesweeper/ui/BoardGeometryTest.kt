package com.example.minesweeper.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import org.junit.Assert.assertEquals
import org.junit.Test

class BoardGeometryTest {
    @Test
    fun fitUsesTheShorterAxisAndRoundsDownToWholePixels() {
        assertEquals(20, BoardGeometry.fitTilePixels(IntSize(334, 640), rows = 16, columns = 16))
        assertEquals(20, BoardGeometry.fitTilePixels(IntSize(740, 331), rows = 16, columns = 16))
    }

    @Test
    fun eachAxisCanPanOnlyWhenTheBoardOverflowsThatAxis() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))
        val drag = Offset(900f, -900f)

        assertOffset(Offset.Zero, geometry.clamp(drag, scale = 1f))
        assertOffset(Offset(80f, 0f), geometry.clamp(drag, scale = 1.5f))
        assertOffset(Offset(160f, -20f), geometry.clamp(drag, scale = 2f))
    }

    @Test
    fun zoomKeepsThePointUnderTheFingersStationaryBeforeClamping() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))
        val offset = geometry.offsetForZoom(Offset(10f, 0f), 1.5f, 3f, Offset(110f, 320f))

        assertEquals(Offset(70f, -20f), offset)
    }

    @Test
    fun offscreenDetonationMovesIntoViewWithoutRescaling() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))

        val corner = geometry.offsetToShowCell(Offset.Zero, 3f, row = 15, column = 15, rows = 16, columns = 16)
        assertOffset(Offset(-320f, -180f), corner)
        assertOffset(corner, geometry.offsetToShowCell(corner, 3f, row = 15, column = 15, rows = 16, columns = 16))
    }

    private fun assertOffset(expected: Offset, actual: Offset) {
        assertEquals(expected.x, actual.x, .001f)
        assertEquals(expected.y, actual.y, .001f)
    }
}
