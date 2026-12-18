package com.martin.blokudoku.core.domain.usecase

import com.martin.blokudoku.core.domain.engine.GameTurnProcessor
import com.martin.blokudoku.core.domain.engine.PlacementCommand
import com.martin.blokudoku.core.domain.engine.TurnResult
import com.martin.blokudoku.core.domain.model.GameState

class ApplyPlacementUseCase(
    private val gameTurnProcessor: GameTurnProcessor
) {
    operator fun invoke(state: GameState, command: PlacementCommand): TurnResult {
        return gameTurnProcessor.applyTurn(state, command)
    }
}
