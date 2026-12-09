package com.example.minesweeper.ui

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.MotionDurationScale
import com.example.minesweeper.game.Cell
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext
import kotlin.math.roundToInt

@Stable
internal class SafeRevealMotion(initialCells: List<Cell>, private val scope: CoroutineScope) {
    private var previousCells = initialCells
    private val starts = Array(initialCells.size) { mutableFloatStateOf(Float.NaN) }
    private val active = mutableSetOf<Int>()
    private var elapsed by mutableFloatStateOf(0f)
    private var animation: Job? = null

    fun update(cells: List<Cell>, wave: RevealWave?) {
        if (previousCells === cells) return
        if (wave != null) {
            if (active.isEmpty()) elapsed = 0f
            cells.forEachIndexed { index, cell ->
                if (cell.revealed && !cell.mine && !previousCells[index].revealed) {
                    starts[index].floatValue = elapsed + wave.arrivalMillis(index).roundToInt()
                    active.add(index)
                }
            }
        }
        previousCells = cells
        if (active.isEmpty() || animation?.isActive == true) return
        animation = scope.launch {
            var previousFrame = withFrameNanos { it }
            while (active.isNotEmpty()) {
                val frame = withFrameNanos { it }
                val motionScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
                if (motionScale > 0f) elapsed += (frame - previousFrame) / 1_000_000f / motionScale
                previousFrame = frame
                val iterator = active.iterator()
                while (iterator.hasNext()) {
                    val index = iterator.next()
                    if (motionScale == 0f || elapsed - starts[index].floatValue >= RevealWave.POP_MILLIS) {
                        starts[index].floatValue = Float.NaN
                        iterator.remove()
                    }
                }
            }
        }
    }

    fun progress(index: Int): Float {
        val start = starts[index].floatValue
        return if (start.isNaN()) 1f else RevealWave.popProgress(elapsed - start)
    }
}
