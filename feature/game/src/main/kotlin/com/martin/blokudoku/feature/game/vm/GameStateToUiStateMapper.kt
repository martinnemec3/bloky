package com.martin.blokudoku.feature.game.vm

import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.model.GameStatus

class GameStateToUiStateMapper {
    fun map(
        gameState: GameState,
        dragPreview: DragPreview,
        showPauseOverlay: Boolean
    ): GameUiState {
        return GameUiState(
            score = gameState.score,
            bestScore = gameState.bestScore,
            streak = gameState.streak,
            status = gameState.status,
            boardCells = gameState.board.asBooleanArrayCopy().toList(),
            trayPieces = gameState.tray.slots.map { piece ->
                piece?.let {
                    TrayPieceUi(
                        id = it.id,
                        offsets = it.offsets.map { offset ->
                            CellOffsetUi(offset.row, offset.col)
                        }
                    )
                }
            },
            trayPieceIds = gameState.tray.slots.map { it?.id },
            dragPreview = dragPreview,
            showPauseOverlay = showPauseOverlay,
            showGameOverDialog = gameState.status == GameStatus.GameOver
        )
    }
}
