package com.martin.blokudoku.app.data

interface GamePersistenceDataSource {
    fun loadGameSnapshot(): GameSnapshot?

    fun saveGameSnapshot(snapshot: GameSnapshot)

    fun clearGameSnapshot()

    fun readBestScore(): Int

    fun writeBestScore(value: Int)
}
