package com.example.minesweeper.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MineWaveTest {
    @Test
    fun growsByDistanceWithDiagonalTies() {
        val wave = MineWave(origin = 24, columns = 7, rows = 7)

        assertEquals(0, wave.distanceSquared(24))
        assertEquals(1, wave.distanceSquared(23))
        assertEquals(2, wave.distanceSquared(16))
        assertEquals(wave.distanceSquared(16), wave.distanceSquared(32))
        assertTrue(wave.distanceSquared(16) < wave.distanceSquared(0))
    }

    @Test
    fun handlesCornerOriginsAndReachesTheOppositeCorner() {
        val wave = MineWave(origin = 15, columns = 16, rows = 16)
        val farCorner = 15 * 16

        assertEquals(450, wave.distanceSquared(farCorner))
        assertTrue(wave.endRadius * wave.endRadius > wave.distanceSquared(farCorner))
        assertEquals(226, wave.distanceSquared(16))
    }

    @Test
    fun iconMotionStartsAtEachMinesArrivalAndSettlesWithinTheWaveTimeline() {
        val wave = MineWave(origin = 24, columns = 7, rows = 7)
        val near = wave.arrivalMillis(23)
        val far = wave.arrivalMillis(0)

        assertEquals(0f, wave.arrivalMillis(24), .001f)
        assertTrue(near < far)
        assertEquals(1f, wave.radiusAt(near), .001f)
        assertTrue(MineWave.iconScale(0f) < 1f)
        assertTrue(MineWave.iconScale(85f) > 1f)
        assertEquals(1f, MineWave.iconScale(MineWave.DURATION_MILLIS - far), .001f)
        assertEquals(wave.endRadius, wave.radiusAt(MineWave.DURATION_MILLIS.toFloat()), .001f)
    }
}
