package com.example.minesweeper.game

import org.junit.Assert.*
import org.junit.Test
import kotlin.random.Random

class MinesweeperGameTest {
    private val engine = MinesweeperGame(Random(2026))

    private fun planted(mines: Set<Int> = setOf(0) + (72..80)): GameState {
        val difficulty = Difficulty.EASY
        return GameState(difficulty, List(81) { index ->
            Cell(mine = index in mines, adjacent = engine.neighbors(index, difficulty).count { it in mines })
        }, GameStatus.PLAYING)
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
                (rules.neighbors(first, difficulty) + first).forEach { assertFalse(state.cells[it].mine) }
                state.cells.forEachIndexed { index, cell ->
                    assertEquals(rules.neighbors(index, difficulty).count { state.cells[it].mine }, cell.adjacent)
                }
                assertTrue(state.cells[first].revealed)
                assertFalse(state.finished)
            }
        }
    }

    @Test fun cornersAndEdgesDoNotWrapRows() {
        assertEquals(setOf(1, 9, 10), engine.neighbors(0, Difficulty.EASY).toSet())
        assertEquals(setOf(7, 16, 17), engine.neighbors(8, Difficulty.EASY).toSet())
        assertEquals(5, engine.neighbors(4, Difficulty.EASY).size)
        assertEquals(8, engine.neighbors(40, Difficulty.EASY).size)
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
            if (cell.revealed && cell.adjacent == 0) engine.neighbors(index, state.difficulty).forEach {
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
        assertEquals(original, engine.reveal(original, 81))
        assertEquals(original, engine.toggleFlag(original, -1))
        val opened = engine.reveal(original, 1)
        assertEquals(opened, engine.toggleFlag(opened, 1))
    }
}
