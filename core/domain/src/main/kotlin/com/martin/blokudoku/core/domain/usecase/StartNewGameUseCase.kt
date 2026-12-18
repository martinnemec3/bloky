package com.martin.blokudoku.core.domain.usecase

import com.martin.blokudoku.core.domain.generator.PieceGenerator
import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.GameState

class StartNewGameUseCase(
    private val pieceGenerator: PieceGenerator
) {
    operator fun invoke(bestScore: Int = 0): GameState {
        val board = Board.empty()
        val tray = pieceGenerator.generateTray(board)
        return GameState(
            board = board,
            tray = tray,
            bestScore = bestScore
        )
    }
}
