package com.example.minesweeper.ui

import com.example.minesweeper.game.Cell
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardCornersTest {
    @Test
    fun adjacentCellsRoundOnlyTheOutsideCornersOfTheirGroup() {
        val corners = corners(opened = setOf(5, 6))

        assertEquals(setOf(CellCorner.TopLeft, CellCorner.BottomLeft), corners[5].rounded)
        assertEquals(setOf(CellCorner.TopRight, CellCorner.BottomRight), corners[6].rounded)
        assertTrue(corners.all { it.insets.isEmpty() })
    }

    @Test
    fun anInsideTurnJoinsFlagsAndTheDetonationToTheRevealedRegion() {
        val corners = corners(opened = setOf(5), flagged = setOf(9), exploded = 10)

        assertEquals(
            listOf(CellInset(CellCorner.BottomLeft, listOf(5, 10, 9))),
            corners[6].insets
        )
    }

    @Test
    fun adjacentFlaggedCellsFormTheirOwnGroup() {
        val corners = corners(flagged = setOf(5, 9, 10))

        assertEquals(
            listOf(CellInset(CellCorner.BottomLeft, listOf(5, 10, 9))),
            corners[6].insets
        )
    }

    @Test
    fun diagonalCellsRoundSeparately() {
        val corners = corners(opened = setOf(5, 10))

        assertEquals(CellCorner.entries.toSet(), corners[5].rounded)
        assertEquals(CellCorner.entries.toSet(), corners[10].rounded)
        assertTrue(corners.all { it.insets.isEmpty() })
    }

    @Test
    fun boardEdgesRoundTheCoveredSideOfEachJoin() {
        val corners = corners(opened = setOf(0, 1, 4, 7, 13))

        assertTrue(corners[0].rounded.isEmpty())
        assertEquals(setOf(CellCorner.BottomRight), corners[1].rounded)
        assertEquals(listOf(CellInset(CellCorner.TopLeft, listOf(1))), corners[2].insets)
        assertEquals(listOf(CellInset(CellCorner.BottomRight, listOf(7))), corners[3].insets)
        assertEquals(listOf(CellInset(CellCorner.TopLeft, listOf(4))), corners[8].insets)
        assertEquals(listOf(CellInset(CellCorner.BottomLeft, listOf(13))), corners[14].insets)
    }

    private fun corners(opened: Set<Int> = emptySet(), flagged: Set<Int> = emptySet(), exploded: Int = -1) =
        boardCellCorners(
            cells = List(16) { index ->
                Cell(mine = index == exploded, revealed = index in opened || index == exploded, flagged = index in flagged)
            },
            columns = 4,
            explodedIndex = exploded
        )
}
