package com.martin.blokudoku.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.dataStoreFile
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

class DataStoreGamePersistenceDataSource(
    context: Context
) : GamePersistenceDataSource {

    private val dataStore: DataStore<GamePersistenceRecord> = DataStoreFactory.create(
        serializer = GamePersistenceRecordSerializer,
        produceFile = { context.dataStoreFile(FILE_NAME) }
    )

    override fun loadGameSnapshot(): GameSnapshot? = runBlocking {
        dataStore.data.first().gameSnapshot
    }

    override fun saveGameSnapshot(snapshot: GameSnapshot) {
        runBlocking {
            dataStore.updateData { current ->
                current.copy(gameSnapshot = snapshot)
            }
        }
    }

    override fun clearGameSnapshot() {
        runBlocking {
            dataStore.updateData { current ->
                current.copy(gameSnapshot = null)
            }
        }
    }

    override fun readBestScore(): Int = runBlocking {
        dataStore.data.first().bestScore
    }

    override fun writeBestScore(value: Int) {
        runBlocking {
            dataStore.updateData { current ->
                current.copy(bestScore = value)
            }
        }
    }

    private companion object {
        const val FILE_NAME = "blokudoku_game.json"
    }
}

@Serializable
private data class GamePersistenceRecord(
    val gameSnapshot: GameSnapshot? = null,
    val bestScore: Int = 0
)

private object GamePersistenceRecordSerializer : Serializer<GamePersistenceRecord> {
    override val defaultValue: GamePersistenceRecord = GamePersistenceRecord()

    override suspend fun readFrom(input: InputStream): GamePersistenceRecord {
        val raw = input.readBytes()
        if (raw.isEmpty()) return defaultValue
        return runCatching {
            Json.decodeFromString<GamePersistenceRecord>(raw.decodeToString())
        }.getOrElse { defaultValue }
    }

    override suspend fun writeTo(t: GamePersistenceRecord, output: OutputStream) {
        output.write(Json.encodeToString(GamePersistenceRecord.serializer(), t).encodeToByteArray())
    }
}
