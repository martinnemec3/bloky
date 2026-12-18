package com.martin.blokudoku.feature.game.vm

sealed interface GameUiEffect {
    data object PlayPlacementSound : GameUiEffect
    data object PlayClearSound : GameUiEffect
    data object PlayInvalidDropSound : GameUiEffect
    data object TriggerHaptic : GameUiEffect
}
