package com.martin.blokudoku.feature.game.vm

sealed interface GameIntent {
    data object StartNewGame : GameIntent
    data object ResumeGame : GameIntent
    data class DragStarted(val trayIndex: Int) : GameIntent
    data class DragMoved(val boardRow: Int, val boardCol: Int) : GameIntent
    data class DropRequested(val trayIndex: Int, val boardRow: Int, val boardCol: Int) : GameIntent
    data object PauseTapped : GameIntent
    data object RestartTapped : GameIntent
}
