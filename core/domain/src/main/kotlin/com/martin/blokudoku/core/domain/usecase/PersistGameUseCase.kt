package com.martin.blokudoku.core.domain.usecase

import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.repository.GameRepository

class PersistGameUseCase(
    private val gameRepository: GameRepository
) {
    operator fun invoke(state: GameState) {
        gameRepository.saveCurrentGame(state)
        if (state.bestScore > gameRepository.readBestScore()) {
            gameRepository.writeBestScore(state.bestScore)
        }
    }
}
