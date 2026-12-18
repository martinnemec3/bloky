package com.martin.blokudoku.core.domain.model

data class GameState(
    val board: Board,
    val tray: Tray,
    val score: Int = 0,
    val bestScore: Int = 0,
    val streak: Int = 0,
    val turnIndex: Long = 0,
    val stats: SessionStats = SessionStats(),
    val status: GameStatus = GameStatus.Running
)
