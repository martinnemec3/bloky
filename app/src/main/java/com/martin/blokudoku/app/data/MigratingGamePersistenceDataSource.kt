package com.martin.blokudoku.app.data

/**
 * Reads from new storage first, then falls back to legacy storage once and migrates.
 */
class MigratingGamePersistenceDataSource(
    private val primary: GamePersistenceDataSource,
    private val legacy: GamePersistenceDataSource
) : GamePersistenceDataSource {

    override fun loadGameSnapshot(): GameSnapshot? {
        val current = primary.loadGameSnapshot()
        if (current != null) return current

        val legacyValue = legacy.loadGameSnapshot() ?: return null
        primary.saveGameSnapshot(legacyValue)
        legacy.clearGameSnapshot()
        return legacyValue
    }

    override fun saveGameSnapshot(snapshot: GameSnapshot) {
        primary.saveGameSnapshot(snapshot)
    }

    override fun clearGameSnapshot() {
        primary.clearGameSnapshot()
        legacy.clearGameSnapshot()
    }

    override fun readBestScore(): Int {
        val current = primary.readBestScore()
        if (current > 0) return current

        val legacyBest = legacy.readBestScore()
        if (legacyBest > 0) {
            primary.writeBestScore(legacyBest)
        }
        return legacyBest
    }

    override fun writeBestScore(value: Int) {
        primary.writeBestScore(value)
    }
}
