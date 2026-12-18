package com.martin.blokudoku.feature.game.vm

interface GameViewModelContract {
    val currentState: GameUiState

    fun onIntent(intent: GameIntent)

    fun consumeEffects(): List<GameUiEffect>

    fun addStateListener(listener: (GameUiState) -> Unit)

    fun removeStateListener(listener: (GameUiState) -> Unit)
}
