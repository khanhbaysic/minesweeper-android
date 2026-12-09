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

    fun neighbors(index: Int, state: GameState): List<Int> = buildList(8) {
        forEachNeighbor(index, state.rows, state.difficulty.columns) { add(it) }
    }

    private inline fun forEachNeighbor(index: Int, rows: Int, columns: Int, visit: (Int) -> Unit) {
        val row = index / columns
        val column = index % columns
        for (r in maxOf(0, row - 1)..minOf(rows - 1, row + 1)) {
            for (c in maxOf(0, column - 1)..minOf(columns - 1, column + 1)) {
                if (r != row || c != column) visit(r * columns + c)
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
        val rows = state.rows
        val columns = state.difficulty.columns
        val excluded = BooleanArray(state.cells.size)
        excluded[firstIndex] = true
        forEachNeighbor(firstIndex, rows, columns) { excluded[it] = true }
        val candidates = IntArray(state.cells.size)
        var candidateCount = 0
        for (index in state.cells.indices) {
            if (!excluded[index]) candidates[candidateCount++] = index
        }
        for (index in candidateCount - 1 downTo 1) {
            val other = random.nextInt(index + 1)
            val cell = candidates[other]
            candidates[other] = candidates[index]
            candidates[index] = cell
        }
        val mines = BooleanArray(state.cells.size)
        val clues = IntArray(state.cells.size)
        repeat(state.difficulty.mines) { index ->
            val mine = candidates[index]
            mines[mine] = true
            forEachNeighbor(mine, rows, columns) { clues[it]++ }
        }
        return state.copy(
            status = GameStatus.PLAYING,
            cells = state.cells.mapIndexed { i, cell ->
                cell.copy(mine = mines[i], adjacent = clues[i])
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
        val rows = state.rows
        val columns = state.difficulty.columns
        val cells = state.cells.toMutableList()
        val queue = IntArray(cells.size)
        var head = 0
        var tail = 0
        val queued = BooleanArray(cells.size)
        fun enqueue(i: Int) {
            if (!queued[i] && !cells[i].revealed && !cells[i].flagged) {
                queued[i] = true
                queue[tail++] = i
            }
        }
        indices.forEach(::enqueue)
        while (head < tail) {
            val i = queue[head++]
            val cell = cells[i]
            cells[i] = cell.copy(revealed = true)
            if (cell.mine) return state.copy(cells = cells, status = GameStatus.LOST, explodedIndex = i)
            if (cell.adjacent == 0) forEachNeighbor(i, rows, columns, ::enqueue)
        }
        val won = cells.count { it.revealed && !it.mine } == state.safeCount
        if (won) {
            for (i in cells.indices) {
                if (cells[i].mine) cells[i] = cells[i].copy(flagged = true)
            }
        }
        return state.copy(cells = cells, status = if (won) GameStatus.WON else GameStatus.PLAYING)
    }
}
