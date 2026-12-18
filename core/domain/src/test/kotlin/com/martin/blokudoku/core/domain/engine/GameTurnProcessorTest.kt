package com.martin.blokudoku.core.domain.engine

import com.martin.blokudoku.core.domain.model.Board
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.model.GameStatus
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.Tray
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GameTurnProcessorTest {

    private val single = PieceShape("single", listOf(Cell(0, 0)))
    private val domino = PieceShape("domino", listOf(Cell(0, 0), Cell(0, 1)))

    @Test
    fun `invalid drop does not mutate state`() {
        val processor = GameTurnProcessor(
            trayRefillStrategy = TrayRefillStrategy { it.tray }
        )
        val state = GameState(
            board = Board.empty(),
            tray = Tray.fromPieces(listOf(domino, single, single))
        )

        val result = processor.applyTurn(
            state,
            PlacementCommand(trayIndex = 0, anchorRow = 0, anchorCol = 8)
        )

        assertEquals(TurnOutcome.InvalidDrop, result.outcome)
        assertEquals(state, result.state)
    }

    @Test
    fun `valid drop consumes tray slot and updates score`() {
        val processor = GameTurnProcessor(
            scoreCalculator = ScoreCalculator(ScoreConfig(pointsPerPlacedCell = 1)),
            trayRefillStrategy = TrayRefillStrategy { it.tray }
        )
        val state = GameState(
            board = Board.empty(),
            tray = Tray.fromPieces(listOf(single, single, single))
        )

        val result = processor.applyTurn(
            state,
            PlacementCommand(trayIndex = 1, anchorRow = 2, anchorCol = 3)
        )

        assertEquals(TurnOutcome.Applied, result.outcome)
        assertEquals(1, result.state.score)
        assertTrue(result.state.board.isFilled(2, 3))
        assertEquals(1, result.state.stats.placedPieces)
        assertEquals(null, result.state.tray.pieceAt(1))
    }

    @Test
    fun `empty tray is refilled before game over check`() {
        val state = GameState(
            board = Board.empty(),
            tray = Tray(
                slots = listOf(
                    PieceShape("single", listOf(Cell(0, 0))),
                    null,
                    null
                )
            )
        )

        val processor = GameTurnProcessor(
            trayRefillStrategy = TrayRefillStrategy {
                Tray(slots = listOf(null, null, null))
            }
        )

        val result = processor.applyTurn(
            state,
            PlacementCommand(trayIndex = 0, anchorRow = 1, anchorCol = 1)
        )

        assertEquals(TurnOutcome.Applied, result.outcome)
        assertEquals(GameStatus.GameOver, result.state.status)
        assertTrue(result.state.tray.isEmpty())
    }
}
