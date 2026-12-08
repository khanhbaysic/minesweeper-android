package com.example.minesweeper.game

import kotlin.random.Random

enum class Difficulty(val rows: Int, val columns: Int, val mines: Int) {
    EASY(12, 9, 10),
    MEDIUM(16, 12, 24),
    HARD(22, 16, 50),
    EXTREME(30, 20, 120);

    internal fun acceptsCellCount(count: Int): Boolean =
        count == rows * columns || (this != EXTREME && count == columns * columns)
}

enum class GameStatus { READY, PLAYING, WON, LOST }

data class Cell(
    val mine: Boolean = false,
    val adjacent: Int = 0,
    val revealed: Boolean = false,
    val flagged: Boolean = false
)

data class GameState(
    val difficulty: Difficulty = Difficulty.EASY,
    val cells: List<Cell> = List(difficulty.rows * difficulty.columns) { Cell() },
    val status: GameStatus = GameStatus.READY,
    val explodedIndex: Int = -1
) {
    val rows: Int get() = cells.size / difficulty.columns
    val flags: Int get() = cells.count { it.flagged }
    val remainingMines: Int get() = difficulty.mines - flags
    val revealedSafe: Int get() = cells.count { it.revealed && !it.mine }
    val safeCount: Int get() = cells.size - difficulty.mines
    val finished: Boolean get() = status == GameStatus.WON || status == GameStatus.LOST
}

/** Pure Kotlin rules: no Android or Compose dependency. */
class MinesweeperGame(private val random: Random = Random.Default) {
    fun newGame(difficulty: Difficulty) = GameState(difficulty)

    fun neighbors(index: Int, state: GameState): List<Int> {
        val columns = state.difficulty.columns
        val rows = state.rows
        val row = index / columns
        val column = index % columns
        return buildList {
            for (dr in -1..1) for (dc in -1..1) {
                val r = row + dr
                val c = column + dc
                if ((dr != 0 || dc != 0) && r in 0 until rows && c in 0 until columns) {
                    add(r * columns + c)
                }
            }
        }
    }

    fun toggleFlag(state: GameState, index: Int): GameState {
        if (state.finished || index !in state.cells.indices || state.cells[index].revealed) return state
        val cell = state.cells[index]
        if (!cell.flagged && state.remainingMines == 0) return state
        return state.copy(cells = state.cells.toMutableList().apply {
            this[index] = cell.copy(flagged = !cell.flagged)
        })
    }

    fun reveal(original: GameState, index: Int): GameState {
        if (original.finished || index !in original.cells.indices || original.cells[index].flagged) return original
        val state = if (original.status == GameStatus.READY) plantMines(original, index) else original
        if (state.cells[index].revealed) return chord(state, index)
        return openCells(state, listOf(index))
    }

    private fun plantMines(state: GameState, firstIndex: Int): GameState {
        // The first cell AND its eight neighbors are always safe.
        val excluded = neighbors(firstIndex, state).toSet() + firstIndex
        val mines = state.cells.indices.filterNot { it in excluded }.shuffled(random)
            .take(state.difficulty.mines).toSet()
        return state.copy(
            status = GameStatus.PLAYING,
            cells = state.cells.mapIndexed { i, cell ->
                cell.copy(mine = i in mines, adjacent = neighbors(i, state).count { it in mines })
            }
        )
    }

    private fun chord(state: GameState, index: Int): GameState {
        val cell = state.cells[index]
        val around = neighbors(index, state)
        if (cell.adjacent == 0 || around.count { state.cells[it].flagged } != cell.adjacent) return state
        return openCells(state, around.filterNot { state.cells[it].flagged || state.cells[it].revealed })
    }

    private fun openCells(state: GameState, indices: List<Int>): GameState {
        val cells = state.cells.toMutableList()
        val queue = ArrayDeque<Int>()
        val queued = BooleanArray(cells.size)
        fun enqueue(i: Int) {
            if (!queued[i] && !cells[i].revealed && !cells[i].flagged) {
                queued[i] = true
                queue.addLast(i)
            }
        }
        indices.forEach(::enqueue)
        while (queue.isNotEmpty()) {
            val i = queue.removeFirst()
            val cell = cells[i]
            cells[i] = cell.copy(revealed = true)
            if (cell.mine) return state.copy(cells = cells, status = GameStatus.LOST, explodedIndex = i)
            if (cell.adjacent == 0) neighbors(i, state).forEach(::enqueue)
        }
        val won = cells.count { it.revealed && !it.mine } == state.safeCount
        if (won) cells.indices.filter { cells[it].mine }.forEach { cells[it] = cells[it].copy(flagged = true) }
        return state.copy(cells = cells, status = if (won) GameStatus.WON else GameStatus.PLAYING)
    }
}
