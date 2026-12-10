package com.example.minesweeper.ui

import androidx.compose.animation.core.LinearOutSlowInEasing
import kotlin.math.hypot

internal class RevealWave private constructor(
    origin: Int,
    private val columns: Int,
    private val millisPerTile: Float,
    private val maxDelayMillis: Float
) {
    val row = origin / columns
    val column = origin % columns

    fun arrivalMillis(index: Int): Float {
        val rowsAway = index / columns - row
        val columnsAway = index % columns - column
        val distance = hypot(rowsAway.toFloat(), columnsAway.toFloat())
        return (distance * millisPerTile).coerceAtMost(maxDelayMillis)
    }

    companion object {
        private const val OPENING_MILLIS_PER_TILE = 48f
        private const val MAX_LOSS_TRAVEL_MILLIS = 1100f
        const val POP_MILLIS = 120
        const val ENTRANCE_MILLIS = 780
        val popEasing = LinearOutSlowInEasing

        fun forSafeReveal(origin: Int, columns: Int, isFirst: Boolean): RevealWave =
            if (isFirst) RevealWave(origin, columns, OPENING_MILLIS_PER_TILE, 450f)
            else RevealWave(origin, columns, 22f, 140f)

        fun entranceRadius(width: Float, height: Float, elapsedMillis: Float): Float =
            hypot(width, height) * (elapsedMillis / ENTRANCE_MILLIS).coerceIn(0f, 1f)

        fun forLoss(origin: Int, rows: Int, columns: Int): RevealWave {
            val row = origin / columns
            val column = origin % columns
            val farthestRow = maxOf(row, rows - 1 - row)
            val farthestColumn = maxOf(column, columns - 1 - column)
            val maxDistance = hypot(farthestRow.toFloat(), farthestColumn.toFloat()).coerceAtLeast(1f)
            // Pace the entire wave to fit the board, so distant mines do not share a capped reveal time.
            val millisPerTile = minOf(OPENING_MILLIS_PER_TILE, MAX_LOSS_TRAVEL_MILLIS / maxDistance)
            return RevealWave(origin, columns, millisPerTile, MAX_LOSS_TRAVEL_MILLIS)
        }

        fun popProgress(millisSinceReveal: Float): Float {
            return popEasing.transform((millisSinceReveal / POP_MILLIS).coerceIn(0f, 1f))
        }
    }
}
