package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.model.GameStatus
import com.martin.blokudoku.core.domain.model.SessionStats
import com.martin.blokudoku.core.domain.model.Tray

data class PlacementCommand(
    val trayIndex: Int,
    val anchorRow: Int,
    val anchorCol: Int
)

enum class TurnOutcome {
    Applied,
    InvalidDrop,
    Ignored
}

data class TurnResult(
    val outcome: TurnOutcome,
    val state: GameState
)

fun interface TrayRefillStrategy {
    fun refill(stateAfterResolution: GameState): Tray
}

class GameTurnProcessor(
    private val placementValidator: PlacementValidator = PlacementValidator(),
    private val clearDetector: ClearDetector = ClearDetector(),
    private val scoreCalculator: ScoreCalculator = ScoreCalculator(),
    private val gameOverChecker: GameOverChecker = GameOverChecker(placementValidator),
    private val trayRefillStrategy: TrayRefillStrategy
) {
    fun applyTurn(state: GameState, command: PlacementCommand): TurnResult {
        if (state.status != GameStatus.Running) {
            return TurnResult(TurnOutcome.Ignored, state)
        }

        val piece = state.tray.pieceAt(command.trayIndex)
            ?: return TurnResult(TurnOutcome.InvalidDrop, state)

        val anchor = com.martin.blokudoku.core.domain.model.Cell(command.anchorRow, command.anchorCol)
        if (!placementValidator.isValid(state.board, piece, anchor)) {
            return TurnResult(TurnOutcome.InvalidDrop, state)
        }

        val touchedCells = placementValidator.touchedCells(piece, anchor)
        val boardAfterPlacement = state.board.withFilled(touchedCells)

        val clearSet = clearDetector.detect(boardAfterPlacement)
        val cellsToClear = clearDetector.cellsToClear(clearSet)
        val boardAfterResolution = if (clearSet.isEmpty()) {
            boardAfterPlacement
        } else {
            boardAfterPlacement.withCleared(cellsToClear)
        }

        val scoreOutcome = scoreCalculator.calculate(
            placedCellCount = piece.offsets.size,
            clearSet = clearSet,
            streakBefore = state.streak
        )

        val consumedTray = state.tray.consume(command.trayIndex)
        val resolvedState = state.copy(
            board = boardAfterResolution,
            score = state.score + scoreOutcome.delta,
            bestScore = maxOf(state.bestScore, state.score + scoreOutcome.delta),
            streak = scoreOutcome.streakAfter,
            turnIndex = state.turnIndex + 1,
            stats = updateStats(state.stats, clearSet),
            tray = consumedTray
        )

        val refilledState = if (resolvedState.tray.isEmpty()) {
            resolvedState.copy(tray = trayRefillStrategy.refill(resolvedState))
        } else {
            resolvedState
        }

        val isGameOver = gameOverChecker.isGameOver(refilledState.board, refilledState.tray)
        val finalState = if (isGameOver) refilledState.copy(status = GameStatus.GameOver) else refilledState

        return TurnResult(TurnOutcome.Applied, finalState)
    }

    private fun updateStats(stats: SessionStats, clearSet: com.martin.blokudoku.core.domain.model.ClearSet): SessionStats {
        return stats.copy(
            placedPieces = stats.placedPieces + 1,
            rowClears = stats.rowClears + clearSet.rows.size,
            columnClears = stats.columnClears + clearSet.columns.size,
            regionClears = stats.regionClears + clearSet.regions.size
        )
    }
}
