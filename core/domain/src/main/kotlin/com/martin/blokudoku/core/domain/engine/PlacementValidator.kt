package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape

class PlacementValidator {
    fun isValid(board: Board, shape: PieceShape, anchor: Cell): Boolean {
        return shape.offsets.all { offset ->
            val row = anchor.row + offset.row
            val col = anchor.col + offset.col
            board.isInBounds(row, col) && !board.isFilled(row, col)
        }
    }

    fun touchedCells(shape: PieceShape, anchor: Cell): List<Cell> {
        return shape.offsets.map { offset ->
            Cell(anchor.row + offset.row, anchor.col + offset.col)
        }
    }
}
