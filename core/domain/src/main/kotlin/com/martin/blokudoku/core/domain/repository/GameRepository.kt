package com.martin.blokudoku.core.domain.repository

import com.martin.blokudoku.core.domain.model.GameState

interface GameRepository {
    fun loadCurrentGame(): GameState?

    fun saveCurrentGame(state: GameState)

    fun clearCurrentGame()

    fun readBestScore(): Int

    fun writeBestScore(value: Int)
}
