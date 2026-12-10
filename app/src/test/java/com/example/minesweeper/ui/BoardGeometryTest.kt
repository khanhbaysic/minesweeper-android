package com.example.minesweeper.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import com.example.minesweeper.data.BoardCamera
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardGeometryTest {
    @Test
    fun fitUsesTheShorterAxisAndRoundsDownToWholePixels() {
        assertEquals(20, BoardGeometry.fitTilePixels(IntSize(334, 640), rows = 16, columns = 16))
        assertEquals(20, BoardGeometry.fitTilePixels(IntSize(740, 331), rows = 16, columns = 16))
    }

    @Test
    fun theCameraCanTravelPastEachEdgeAtAnyZoom() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))
        val drag = Offset(900f, -900f)

        assertOffset(Offset(112f, -210f), geometry.clamp(drag, scale = MIN_RESTING_SCALE))
        assertOffset(Offset(-112f, 210f), geometry.clamp(-drag, scale = STARTING_SCALE))
        assertOffset(Offset(192f, -210f), geometry.clamp(drag, scale = 1.5f))
        assertOffset(Offset(432f, -390f), geometry.clamp(drag, scale = 3f))
    }

    @Test
    fun zoomKeepsThePointUnderTheFingersStationaryBeforeClamping() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))
        val offset = geometry.offsetForZoom(Offset(10f, 0f), 1.5f, 3f, Offset(110f, 320f))

        assertEquals(Offset(70f, -20f), offset)
    }

    @Test
    fun savedCameraRestoresTheSameZoomAndOffset() {
        val geometry = BoardGeometry(IntSize(320, 720), IntSize(320, 480))
        val offset = Offset(-88.125f, 204.125f)
        val savedView = geometry.captureCamera(1.75f, offset)

        val restored = geometry.restoreCamera(savedView)

        assertEquals(1.75f, restored.scale, 0f)
        assertOffset(offset, restored.offset)
    }

    @Test
    fun savedCameraKeepsTheBoardPointAtAChangedSize() {
        val original = BoardGeometry(IntSize(360, 720), IntSize(360, 540))
        val resized = BoardGeometry(IntSize(240, 540), IntSize(240, 360))
        val savedView = original.captureCamera(2f, Offset(120f, -180f))

        val restored = resized.restoreCamera(savedView)

        assertEquals(2f, restored.scale, 0f)
        assertOffset(Offset(80f, -120f), restored.offset)
    }

    @Test
    fun savedOffBoardPointRespectsTheNewZoomAndPanLimits() {
        val original = BoardGeometry(IntSize(320, 900), IntSize(260, 260))
        val offset = Offset(100f, -290f)
        val savedView = original.captureCamera(MIN_RESTING_SCALE, offset)

        assertTrue(savedView.boardY > .5f)
        assertOffset(offset, original.restoreCamera(savedView).offset)

        val resized = BoardGeometry(IntSize(340, 460), IntSize(260, 260))
        val restored = resized.restoreCamera(savedView)
        assertEquals(MIN_RESTING_SCALE, restored.scale, 0f)
        assertOffset(Offset(100f, -resized.panLimit(MIN_RESTING_SCALE).y), restored.offset)

        val farZoom = resized.restoreCamera(BoardCamera(12f, savedView.boardX, savedView.boardY))
        assertEquals(resized.maxScale, farZoom.scale, 0f)
        assertEquals(-resized.panLimit(farZoom.scale).y, farZoom.offset.y, .001f)
    }

    @Test
    fun offscreenDetonationMovesIntoViewWithoutRescaling() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))

        val corner = geometry.offsetToShowCell(Offset.Zero, 3f, row = 15, column = 15, rows = 16, columns = 16)
        assertOffset(Offset(-320f, -180f), corner)
        assertOffset(corner, geometry.offsetToShowCell(corner, 3f, row = 15, column = 15, rows = 16, columns = 16))
    }

    @Test
    fun fullWindowGeometryLetsPanningBringEdgeCellsClearOfOverlays() {
        val geometry = BoardGeometry(
            viewport = IntSize(400, 800), board = IntSize(360, 360), fitArea = IntRect(12, 96, 388, 624)
        )

        assertOffset(Offset(0f, -40f), geometry.centerOffset)
        assertOffset(Offset(131.6f, 184.8f), geometry.panLimit(scale = 1f))
        assertOffset(Offset(303.6f, 280.8f), geometry.panLimit(scale = 2f))
        assertOffset(Offset(-172f, -96f), geometry.offsetToShowCell(Offset.Zero, 2f, 8, 8, 9, 9))
    }

    @Test
    fun openingFocusUsesTheFullWidthAndKeepsTheFarEdgeVisible() {
        val geometry = BoardGeometry(IntSize(400, 800), IntSize(360, 480), IntRect(20, 110, 380, 620))
        val visibleArea = IntRect(20, 110, 380, 760)
        val region = IntRect(80, 40, 200, 240)
        val tappedCell = Offset(100f, 140f)
        val focus = requireNotNull(geometry.focusRegion(region, tappedCell, visibleArea))
        val origin = geometry.center + focus.offset - Offset(180f, 240f) * focus.scale

        assertEquals(358f / 120, focus.scale, .001f)
        assertEquals(21f, origin.x + region.left * focus.scale, .001f)
        assertEquals(379f, origin.x + region.right * focus.scale, .001f)
        assertEquals(435f, origin.y + tappedCell.y * focus.scale, .001f)
        assertTrue(origin.y + region.top * focus.scale > visibleArea.top)
        assertTrue(origin.y + region.bottom * focus.scale < visibleArea.bottom)
    }

    @Test
    fun smallOpeningCentersTheTapUpToTheNormalZoomLimit() {
        val geometry = BoardGeometry(IntSize(400, 800), IntSize(360, 480), IntRect(20, 110, 380, 620))
        val visibleArea = IntRect(20, 110, 380, 760)
        val tappedCell = Offset(180f, 220f)
        val focus = requireNotNull(geometry.focusRegion(IntRect(160, 200, 200, 240), tappedCell, visibleArea))
        val origin = geometry.center + focus.offset - Offset(180f, 240f) * focus.scale

        assertEquals(geometry.maxScale, focus.scale, .001f)
        assertOffset(Offset(200f, 435f), origin + tappedCell * focus.scale)
    }

    @Test
    fun pinchingPastTheRestingRangeHasProgressiveResistanceAndAHardStop() {
        val geometry = BoardGeometry(viewport = IntSize(320, 600), board = IntSize(320, 320))
        val first = geometry.scaleForPinch(MIN_RESTING_SCALE, .8f)
        val second = geometry.scaleForPinch(first, .8f)

        assertEquals(.8f, geometry.scaleForPinch(1f, .8f), .0001f)
        assertEquals(MIN_RESTING_SCALE, geometry.scaleForPinch(STARTING_SCALE, MIN_RESTING_SCALE / STARTING_SCALE), .0001f)
        assertTrue(first in (MIN_RESTING_SCALE * .8f)..<MIN_RESTING_SCALE)
        assertTrue(first - second < MIN_RESTING_SCALE - first)
        assertEquals(geometry.scaleForPinch(MIN_RESTING_SCALE, .64f), second, .0001f)
        assertEquals(MIN_RESTING_SCALE, geometry.scaleForPinch(second, 1f / .64f), .0001f)
        assertEquals(MIN_ELASTIC_SCALE, geometry.scaleForPinch(second, .01f), .0001f)
        assertEquals(MIN_ELASTIC_SCALE, geometry.scaleForPinch(MIN_ELASTIC_SCALE, .5f), .0001f)
    }

    private fun assertOffset(expected: Offset, actual: Offset) {
        assertEquals(expected.x, actual.x, .001f)
        assertEquals(expected.y, actual.y, .001f)
    }
}
