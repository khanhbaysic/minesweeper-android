package com.example.minesweeper.ui

import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntSize
import com.example.minesweeper.data.BoardCamera
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardViewportTest {
    @Test
    fun onlyDeliberateSwipesProduceFlingVelocity() = with(Density(2f)) {
        assertEquals(Offset.Zero, flingVelocityForSwipe(Offset(300f, 0f), swipeDistance = 100f))
        assertEquals(Offset.Zero, flingVelocityForSwipe(Offset(1800f, 0f), swipeDistance = 30f))
        assertEquals(Offset(-1500f, 0f), flingVelocityForSwipe(Offset(-1500f, 0f), swipeDistance = 100f))
        assertEquals(8000f, flingVelocityForSwipe(Offset(9000f, 0f), swipeDistance = 100f).x, .001f)
    }

    @Test
    fun aSwipeFlingsFromFullZoomOutAndReturnsToTheRestingScale() = runBlocking(TestFrameClock()) {
        val settled = CompletableDeferred<BoardCamera>()
        val viewport = BoardViewport(this) { settled.complete(it) }
        val geometry = BoardGeometry(IntSize(320, 600), IntSize(320, 320))
        viewport.updateGeometry(geometry)
        viewport.gesture(geometry, geometry.center, Offset.Zero, .01f)
        assertEquals(MIN_ELASTIC_SCALE, viewport.scale, .001f)

        viewport.releaseGesture(Offset(420f, 0f))

        val camera = withTimeout(5_000) { settled.await() }
        assertEquals(MIN_RESTING_SCALE, camera.scale, .001f)
        assertTrue(geometry.restoreCamera(camera).offset.x > 50f)
    }

    private class TestFrameClock : MonotonicFrameClock {
        private var frameTime = 0L

        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
            yield()
            frameTime += 16_000_000L
            return onFrame(frameTime)
        }
    }
}
