package com.martin.blokudoku.core.domain.usecase

import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.repository.GameRepository

class ResumeGameUseCase(
    private val gameRepository: GameRepository,
    private val startNewGameUseCase: StartNewGameUseCase
) {
    operator fun invoke(): GameState {
        return gameRepository.loadCurrentGame()
            ?: startNewGameUseCase(bestScore = gameRepository.readBestScore())
    }
}
