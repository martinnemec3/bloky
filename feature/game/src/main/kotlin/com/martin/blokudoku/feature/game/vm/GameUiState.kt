package com.martin.blokudoku.feature.game.vm

import com.martin.blokudoku.core.domain.model.GameStatus

data class CellOffsetUi(
    val row: Int,
    val col: Int
)

data class TrayPieceUi(
    val id: String,
    val offsets: List<CellOffsetUi>
)

data class DragPreview(
    val trayIndex: Int? = null,
    val boardRow: Int? = null,
    val boardCol: Int? = null,
    val validPlacement: Boolean = false
)

data class GameUiState(
    val score: Int = 0,
    val bestScore: Int = 0,
    val streak: Int = 0,
    val status: GameStatus = GameStatus.Running,
    val boardCells: List<Boolean> = List(81) { false },
    val trayPieces: List<TrayPieceUi?> = listOf(null, null, null),
    val trayPieceIds: List<String?> = listOf(null, null, null),
    val dragPreview: DragPreview = DragPreview(),
    val showPauseOverlay: Boolean = false,
    val showGameOverDialog: Boolean = false
)
