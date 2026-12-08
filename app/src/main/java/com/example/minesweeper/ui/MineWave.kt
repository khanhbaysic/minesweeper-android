package com.example.minesweeper.ui

import kotlin.math.sqrt

internal class MineWave(val origin: Int, val columns: Int, rows: Int) {
    val row = origin / columns
    val column = origin % columns
    val endRadius = sqrt(
        maxOf(distanceSquared(0), distanceSquared(columns - 1),
            distanceSquared((rows - 1) * columns), distanceSquared(rows * columns - 1)).toFloat()
    ) + .5f

    fun distanceSquared(index: Int): Int {
        val dy = index / columns - row
        val dx = index % columns - column
        return dx * dx + dy * dy
    }

    fun radiusAt(elapsedMillis: Float): Float = endRadius * (elapsedMillis / REVEAL_MILLIS).coerceIn(0f, 1f)

    fun arrivalMillis(index: Int): Float = REVEAL_MILLIS * sqrt(distanceSquared(index).toFloat()) / endRadius

    companion object {
        private const val REVEAL_MILLIS = 680
        private const val POP_MILLIS = 150
        const val DURATION_MILLIS = REVEAL_MILLIS + POP_MILLIS

        fun iconScale(millisSinceArrival: Float): Float {
            val fraction = (millisSinceArrival / POP_MILLIS).coerceIn(0f, 1f)
            val peakAt = .55f
            return if (fraction < peakAt) .62f + .46f * (fraction / peakAt)
            else 1.08f - .08f * ((fraction - peakAt) / (1f - peakAt))
        }
    }
}
