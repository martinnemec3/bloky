package com.martin.blokudoku.app.data
import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.model.GameStatus
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.SessionStats
import com.martin.blokudoku.core.domain.model.Tray
import com.martin.blokudoku.core.domain.repository.GameRepository

class SharedPrefsGameRepository(
    private val persistence: GamePersistenceDataSource
) : GameRepository {
    override fun loadCurrentGame(): GameState? {
        val snapshot = persistence.loadGameSnapshot() ?: return null
        return runCatching { fromSnapshot(snapshot) }.getOrNull()
    }

    override fun saveCurrentGame(state: GameState) {
        persistence.saveGameSnapshot(toSnapshot(state))
    }

    override fun clearCurrentGame() {
        persistence.clearGameSnapshot()
    }

    override fun readBestScore(): Int = persistence.readBestScore()

    override fun writeBestScore(value: Int) {
        persistence.writeBestScore(value)
    }

    private fun toSnapshot(state: GameState): GameSnapshot {
        return GameSnapshot(
            board = state.board.asBooleanArrayCopy().map { if (it) 1 else 0 },
            tray = state.tray.slots.map { piece ->
                piece?.let {
                    PieceSnapshot(
                        id = it.id,
                        offsets = it.offsets.map { offset ->
                            CellSnapshot(offset.row, offset.col)
                        }
                    )
                }
            },
            score = state.score,
            bestScore = state.bestScore,
            streak = state.streak,
            turnIndex = state.turnIndex,
            stats = SessionStatsSnapshot(
                placedPieces = state.stats.placedPieces,
                rowClears = state.stats.rowClears,
                columnClears = state.stats.columnClears,
                regionClears = state.stats.regionClears
            ),
            status = state.status.name
        )
    }

    private fun fromSnapshot(snapshot: GameSnapshot): GameState {
        val filledCells = mutableListOf<Cell>()
        snapshot.board.forEachIndexed { i, value ->
            if (value == 1) {
                filledCells.add(Cell(i / Board.SIZE, i % Board.SIZE))
            }
        }

        val slots = snapshot.tray.map { piece ->
            piece?.let {
                PieceShape(
                    id = it.id,
                    offsets = it.offsets.map { offset -> Cell(offset.row, offset.col) }
                )
            }
        }

        val stats = SessionStats(
            placedPieces = snapshot.stats.placedPieces,
            rowClears = snapshot.stats.rowClears,
            columnClears = snapshot.stats.columnClears,
            regionClears = snapshot.stats.regionClears
        )

        return GameState(
            board = Board.fromFilledCells(filledCells),
            tray = Tray(slots),
            score = snapshot.score,
            bestScore = snapshot.bestScore,
            streak = snapshot.streak,
            turnIndex = snapshot.turnIndex,
            stats = stats,
            status = GameStatus.valueOf(snapshot.status)
        )
    }
}
