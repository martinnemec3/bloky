package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.Tray

class GameOverChecker(
    private val placementValidator: PlacementValidator = PlacementValidator()
) {
    fun isGameOver(board: Board, tray: Tray): Boolean {
        return tray.availablePieces().none { piece -> hasAnyLegalPlacement(board, piece) }
    }

    private fun hasAnyLegalPlacement(board: Board, shape: PieceShape): Boolean {
        for (row in 0 until Board.SIZE) {
            for (col in 0 until Board.SIZE) {
                if (placementValidator.isValid(board, shape, Cell(row, col))) {
                    return true
                }
            }
        }
        return false
    }
}
