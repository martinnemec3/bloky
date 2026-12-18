package com.martin.blokudoku.app.data

import android.content.Context
import kotlinx.serialization.json.Json

class SharedPrefsGamePersistenceDataSource(
    context: Context
) : GamePersistenceDataSource {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json

    override fun loadGameSnapshot(): GameSnapshot? {
        val raw = prefs.getString(KEY_GAME_STATE, null) ?: return null
        return runCatching { json.decodeFromString(GameSnapshot.serializer(), raw) }.getOrNull()
    }

    override fun saveGameSnapshot(snapshot: GameSnapshot) {
        prefs.edit().putString(KEY_GAME_STATE, json.encodeToString(GameSnapshot.serializer(), snapshot)).apply()
    }

    override fun clearGameSnapshot() {
        prefs.edit().remove(KEY_GAME_STATE).apply()
    }

    override fun readBestScore(): Int = prefs.getInt(KEY_BEST_SCORE, 0)

    override fun writeBestScore(value: Int) {
        prefs.edit().putInt(KEY_BEST_SCORE, value).apply()
    }

    private companion object {
        const val PREFS_NAME = "blokudoku_game"
        const val KEY_GAME_STATE = "game_state"
        const val KEY_BEST_SCORE = "best_score"
    }
}
