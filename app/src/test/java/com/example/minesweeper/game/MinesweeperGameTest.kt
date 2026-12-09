package com.example.minesweeper.game

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class MinesweeperGameTest {
    private val engine = MinesweeperGame(Random(2026))

    private fun planted(): GameState {
        val board = engine.newGame(Difficulty.EASY)
        val lastRow = board.cells.size - Difficulty.EASY.columns until board.cells.size
        val mines = setOf(0) + lastRow
        return board.copy(
            cells = List(board.cells.size) { index ->
                Cell(mine = index in mines, adjacent = engine.neighbors(index, board).count { it in mines })
            },
            status = GameStatus.PLAYING
        )
    }

    @Test fun newBoardIsHiddenAndReady() {
        Difficulty.entries.forEach { difficulty ->
            val state = engine.newGame(difficulty)
            assertEquals(difficulty.rows * difficulty.columns, state.cells.size)
            assertEquals(GameStatus.READY, state.status)
            assertEquals(difficulty.mines, state.remainingMines)
            assertTrue(state.cells.none { it.mine || it.revealed || it.flagged })
        }
    }

    @Test fun generatedBoardsHaveExactMinesAndSafeFirstNeighborhood() {
        Difficulty.entries.forEach { difficulty ->
            repeat(30) { seed ->
                val rules = MinesweeperGame(Random(seed))
                val first = (seed * 17) % (difficulty.rows * difficulty.columns)
                val state = rules.reveal(rules.newGame(difficulty), first)
                assertEquals(difficulty.mines, state.cells.count { it.mine })
                (rules.neighbors(first, state) + first).forEach { assertFalse(state.cells[it].mine) }
                state.cells.forEachIndexed { index, cell ->
                    assertEquals(rules.neighbors(index, state).count { state.cells[it].mine }, cell.adjacent)
                }
                assertTrue(state.cells[first].revealed)
                assertFalse(state.finished)
            }
        }
    }

    @Test fun cornersAndEdgesDoNotWrapRows() {
        val board = engine.newGame(Difficulty.EASY)
        assertEquals(setOf(1, 9, 10), engine.neighbors(0, board).toSet())
        assertEquals(setOf(7, 16, 17), engine.neighbors(8, board).toSet())
        assertEquals(setOf(97, 98, 106), engine.neighbors(107, board).toSet())
        assertEquals(5, engine.neighbors(4, board).size)
        assertEquals(8, engine.neighbors(40, board).size)
    }

    @Test fun primitiveMinePlacementKeepsTheSeededShuffleOrder() {
        for (difficulty in Difficulty.entries) {
            val seed = 194
            val rules = MinesweeperGame(Random(seed))
            val board = rules.newGame(difficulty)
            val first = board.cells.lastIndex - 1
            val excluded = rules.neighbors(first, board).toSet() + first
            val expected = board.cells.indices.filterNot { it in excluded }
                .shuffled(Random(seed)).take(difficulty.mines).toSet()
            val revealed = rules.reveal(board, first)
            assertEquals(expected, revealed.cells.indices.filter { revealed.cells[it].mine }.toSet())
        }
    }

    @Test fun restoredSquareBoardKeepsItsOriginalBottomEdge() {
        val board = GameState(Difficulty.EASY, cells = List(81) { Cell(flagged = it == 80) })

        assertTrue(board.difficulty.acceptsCellCount(board.cells.size))
        assertFalse(board.difficulty.acceptsCellCount(90))
        assertFalse(Difficulty.EXTREME.acceptsCellCount(400))
        assertEquals(9, board.rows)
        assertEquals(setOf(70, 71, 79), engine.neighbors(80, board).toSet())

        val opened = engine.reveal(board, 79)
        assertEquals(81, opened.cells.size)
        assertEquals(10, opened.cells.count { it.mine })
        assertTrue(opened.cells[80].flagged)
        assertFalse(opened.cells[80].mine)
    }

    @Test fun flaggingBeforeFirstMoveDoesNotPlantMinesOrStartGame() {
        val initial = engine.newGame(Difficulty.EASY)
        val flagged = engine.toggleFlag(initial, 40)
        assertEquals(GameStatus.READY, flagged.status)
        assertEquals(9, flagged.remainingMines)
        assertEquals(flagged, engine.reveal(flagged, 40))
        assertEquals(initial, engine.toggleFlag(flagged, 40))
    }

    @Test fun flagsCannotExceedMineCount() {
        var state = engine.newGame(Difficulty.EASY)
        repeat(11) { state = engine.toggleFlag(state, it) }
        assertEquals(10, state.flags)
        assertEquals(0, state.remainingMines)
        assertFalse(state.cells[10].flagged)
        state = engine.toggleFlag(state, 0)
        assertEquals(9, state.flags)
    }

    @Test fun floodFillOpensConnectedZerosAndBoundaryNumbersWithoutOpeningMines() {
        val state = engine.reveal(planted(), 40)
        assertTrue(state.revealedSafe > 1)
        assertTrue(state.cells.none { it.mine && it.revealed })
        state.cells.forEachIndexed { index, cell ->
            if (cell.revealed && cell.adjacent == 0) engine.neighbors(index, state).forEach {
                assertTrue(state.cells[it].revealed)
            }
        }
    }

    @Test fun floodFillLeavesFlaggedSafeCellsClosed() {
        val state = engine.reveal(engine.toggleFlag(planted(), 30), 40)
        assertTrue(state.cells[30].flagged)
        assertFalse(state.cells[30].revealed)
        assertEquals(GameStatus.PLAYING, state.status)
    }

    @Test fun revealingMineLosesAndFreezesBoard() {
        val lost = engine.reveal(planted(), 0)
        assertEquals(GameStatus.LOST, lost.status)
        assertEquals(0, lost.explodedIndex)
        assertEquals(lost, engine.reveal(lost, 40))
        assertEquals(lost, engine.toggleFlag(lost, 40))
    }

    @Test fun allSafeCellsRevealedWinsWithoutRequiringFlags() {
        val original = planted()
        val almostWon = original.copy(cells = original.cells.mapIndexed { i, cell ->
            cell.copy(revealed = !cell.mine && i != 1)
        })
        val won = engine.reveal(almostWon, 1)
        assertEquals(GameStatus.WON, won.status)
        assertEquals(won.safeCount, won.revealedSafe)
        assertEquals(0, won.remainingMines)
        assertTrue(won.cells.filter { it.mine }.all { it.flagged })
        assertEquals(won, engine.reveal(won, 0))
    }

    @Test fun chordRequiresExactNumberOfSurroundingFlags() {
        val original = planted()
        val state = original.copy(cells = original.cells.toMutableList().apply {
            this[10] = this[10].copy(revealed = true)
        })
        assertEquals(state, engine.reveal(state, 10))
        val correct = engine.reveal(engine.toggleFlag(state, 0), 10)
        assertTrue(correct.cells[1].revealed)
        assertTrue(correct.cells.none { it.mine && it.revealed })
    }

    @Test fun chordWithIncorrectFlagCanDetonateMine() {
        val original = planted()
        val state = original.copy(cells = original.cells.toMutableList().apply {
            this[10] = this[10].copy(revealed = true)
        })
        val lost = engine.reveal(engine.toggleFlag(state, 1), 10)
        assertEquals(GameStatus.LOST, lost.status)
        assertEquals(0, lost.explodedIndex)
    }

    @Test fun invalidCoordinatesAndFlagsOnOpenCellsAreIgnored() {
        val original = planted()
        assertEquals(original, engine.reveal(original, -1))
        assertEquals(original, engine.reveal(original, original.cells.size))
        assertEquals(original, engine.toggleFlag(original, -1))
        val opened = engine.reveal(original, 1)
        assertEquals(opened, engine.toggleFlag(opened, 1))
    }
}
