package com.example.minesweeper.ui

import com.example.minesweeper.game.Difficulty
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RevealWaveTest {
    @Test
    fun boardEntranceGrowsToTheFarCorner() {
        val duration = RevealWave.ENTRANCE_MILLIS.toFloat()
        assertEquals(0f, RevealWave.entranceRadius(300f, 400f, 0f), .001f)
        assertEquals(250f, RevealWave.entranceRadius(300f, 400f, duration / 2), .001f)
        assertEquals(500f, RevealWave.entranceRadius(300f, 400f, duration), .001f)
        assertEquals(500f, RevealWave.entranceRadius(300f, 400f, duration + 1), .001f)
    }

    @Test
    fun growsByDistanceWithDiagonalTies() {
        val wave = RevealWave.forLoss(origin = 24, rows = 7, columns = 7)

        assertEquals(0f, wave.arrivalMillis(24), .001f)
        assertEquals(48f, wave.arrivalMillis(23), .001f)
        assertEquals(67.882f, wave.arrivalMillis(16), .001f)
        assertEquals(wave.arrivalMillis(16), wave.arrivalMillis(32), .001f)
        assertTrue(wave.arrivalMillis(16) < wave.arrivalMillis(0))
    }

    @Test
    fun safeRevealsKeepTheirPaceAndDelayLimits() {
        val slowWave = RevealWave.forSafeReveal(origin = 15, columns = 16, isFirst = true)
        val fastWave = RevealWave.forSafeReveal(origin = 15, columns = 16, isFirst = false)
        val farCorner = 15 * 16

        assertEquals(48f, slowWave.arrivalMillis(31), .001f)
        assertEquals(22f, fastWave.arrivalMillis(31), .001f)
        assertEquals(450f, slowWave.arrivalMillis(farCorner), .001f)
        assertEquals(140f, fastWave.arrivalMillis(farCorner), .001f)
    }

    @Test
    fun lossKeepsDistantMinesStaggeredOnHardAndExtreme() {
        for (difficulty in listOf(Difficulty.HARD, Difficulty.EXTREME)) {
            val rows = difficulty.rows
            val columns = difficulty.columns
            val wave = RevealWave.forLoss(origin = 0, rows = rows, columns = columns)
            val near = wave.arrivalMillis(5 * columns)
            val firstDistant = wave.arrivalMillis(10 * columns)
            val secondDistant = wave.arrivalMillis(15 * columns)
            val lastRow = wave.arrivalMillis((rows - 1) * columns)
            val farCorner = wave.arrivalMillis(rows * columns - 1)

            assertEquals(near, firstDistant - near, .001f)
            assertEquals(near, secondDistant - firstDistant, .001f)
            assertTrue(lastRow > secondDistant)
            assertTrue(farCorner > lastRow)
            assertEquals(1100f, farCorner, .001f)
        }
    }

    @Test
    fun popGrowsQuicklyAndSettlesAtFullSize() {
        assertEquals(0f, RevealWave.popProgress(-1f), .001f)
        assertEquals(0f, RevealWave.popProgress(0f), .001f)
        assertTrue(RevealWave.popProgress(60f) in .5f..<1f)
        assertEquals(1f, RevealWave.popProgress(120f), .001f)
    }
}
