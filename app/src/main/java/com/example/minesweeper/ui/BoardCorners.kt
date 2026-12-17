package com.example.minesweeper.ui

import com.example.minesweeper.game.Cell

internal enum class CellCorner(val columnStep: Int, val rowStep: Int) {
    TopLeft(-1, -1),
    TopRight(1, -1),
    BottomRight(1, 1),
    BottomLeft(-1, 1)
}

internal data class CellInset(
    val corner: CellCorner,
    val connectedCells: List<Int>
)

internal data class CellCorners(
    val rounded: Set<CellCorner>,
    val insets: List<CellInset>
)

internal fun boardCellCorners(cells: List<Cell>, columns: Int, explodedIndex: Int): List<CellCorners> {
    val rows = cells.size / columns
    val inGroup = BooleanArray(cells.size) { index ->
        val cell = cells[index]
        cell.flagged || (cell.revealed && !cell.mine) || index == explodedIndex
    }
    return cells.indices.map { index ->
        val row = index / columns
        val column = index % columns
        val rounded = mutableSetOf<CellCorner>()
        val insets = mutableListOf<CellInset>()
        for (corner in CellCorner.entries) {
            val horizontalInBoard = column + corner.columnStep in 0 until columns
            val verticalInBoard = row + corner.rowStep in 0 until rows
            // The board clip shapes the four corners of the board itself.
            if (!horizontalInBoard && !verticalInBoard) continue
            val horizontal = index + corner.columnStep
            val vertical = index + corner.rowStep * columns
            if (!horizontalInBoard || !verticalInBoard) {
                // Continue the revealed background into the covered corner along the board edge.
                val neighbor = if (horizontalInBoard) horizontal else vertical
                if (!inGroup[index] && inGroup[neighbor]) insets.add(CellInset(corner, listOf(neighbor)))
                continue
            }
            val diagonal = vertical + corner.columnStep
            if (inGroup[index] && !inGroup[horizontal] && !inGroup[vertical]) {
                rounded.add(corner)
            }
            if (!inGroup[index] && inGroup[horizontal] && inGroup[vertical] && inGroup[diagonal]) {
                insets.add(CellInset(corner, listOf(horizontal, vertical, diagonal)))
            }
        }
        CellCorners(rounded, insets)
    }
}
