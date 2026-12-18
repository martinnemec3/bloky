package com.martin.blokudoku.feature.game.vm

import com.martin.blokudoku.core.domain.engine.GameTurnProcessor
import com.martin.blokudoku.core.domain.engine.PlacementValidator
import com.martin.blokudoku.core.domain.engine.TrayRefillStrategy
import com.martin.blokudoku.core.domain.generator.PieceCatalog
import com.martin.blokudoku.core.domain.generator.PieceGenerator
import com.martin.blokudoku.core.domain.generator.WeightedPieceShape
import com.martin.blokudoku.core.domain.model.Cell
import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.model.GameStatus
import com.martin.blokudoku.core.domain.model.PieceShape
import com.martin.blokudoku.core.domain.model.Tray
import com.martin.blokudoku.core.domain.repository.GameRepository
import com.martin.blokudoku.core.domain.usecase.ApplyPlacementUseCase
import com.martin.blokudoku.core.domain.usecase.PersistGameUseCase
import com.martin.blokudoku.core.domain.usecase.ResumeGameUseCase
import com.martin.blokudoku.core.domain.usecase.StartNewGameUseCase
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GameViewModelTest {

    private val single = PieceShape("single", listOf(Cell(0, 0)))

    @Test
    fun `start new game initializes playable ui state`() {
        val viewModel = createViewModel()

        val state = viewModel.currentState

        assertEquals(0, state.score)
        assertEquals(3, state.trayPieceIds.filterNotNull().size)
        assertEquals(81, state.boardCells.size)
    }

    @Test
    fun `drop requested applies turn and emits placement effect`() {
        val viewModel = createViewModel()

        viewModel.onIntent(GameIntent.DropRequested(trayIndex = 0, boardRow = 0, boardCol = 0))

        val state = viewModel.currentState
        val effects = viewModel.consumeEffects()

        assertTrue(state.boardCells[0])
        assertEquals(1, state.score)
        assertTrue(effects.contains(GameUiEffect.PlayPlacementSound))
    }

    @Test
    fun `invalid drop emits invalid effect and keeps board unchanged`() {
        val viewModel = createViewModel()

        // Place once so cell (0,0) is occupied.
        viewModel.onIntent(GameIntent.DropRequested(0, 0, 0))
        viewModel.consumeEffects()

        // Attempt invalid overlapping placement.
        viewModel.onIntent(GameIntent.DropRequested(1, 0, 0))
        val effects = viewModel.consumeEffects()

        assertTrue(effects.contains(GameUiEffect.PlayInvalidDropSound))
        assertEquals(1, viewModel.currentState.score)
    }

    @Test
    fun `pause toggles overlay and resume hides it`() {
        val viewModel = createViewModel()

        viewModel.onIntent(GameIntent.PauseTapped)
        assertTrue(viewModel.currentState.showPauseOverlay)

        viewModel.onIntent(GameIntent.ResumeGame)
        assertFalse(viewModel.currentState.showPauseOverlay)
    }

    @Test
    fun `drop can transition to game over and show dialog`() {
        val deadPiece = PieceShape("dead", listOf(Cell(0, 0), Cell(9, 0)))
        val initialState = GameState(
            board = com.martin.blokudoku.core.domain.model.Board.empty(),
            tray = Tray(slots = listOf(single, null, null))
        )

        val catalog = PieceCatalog(
            catalogVersion = 1,
            shapes = listOf(WeightedPieceShape(single, 1.0))
        )
        val generator = PieceGenerator(catalog)
        val start = StartNewGameUseCase(generator)
        val repository = InMemoryGameRepository(initialState = initialState)
        val resume = ResumeGameUseCase(repository, start)
        val persist = PersistGameUseCase(repository)

        val processor = GameTurnProcessor(
            placementValidator = PlacementValidator(),
            trayRefillStrategy = TrayRefillStrategy {
                Tray.fromPieces(listOf(deadPiece, deadPiece, deadPiece))
            }
        )
        val apply = ApplyPlacementUseCase(processor)
        val viewModel = GameViewModel(resume, start, apply, persist)

        viewModel.onIntent(GameIntent.DropRequested(trayIndex = 0, boardRow = 4, boardCol = 4))

        assertEquals(GameStatus.GameOver, viewModel.currentState.status)
        assertTrue(viewModel.currentState.showGameOverDialog)
    }

    private fun createViewModel(): GameViewModel {
        val catalog = PieceCatalog(
            catalogVersion = 1,
            shapes = listOf(WeightedPieceShape(single, 1.0))
        )
        val generator = PieceGenerator(catalog)
        val start = StartNewGameUseCase(generator)
        val repository = InMemoryGameRepository()
        val resume = ResumeGameUseCase(repository, start)
        val persist = PersistGameUseCase(repository)

        val processor = GameTurnProcessor(
            placementValidator = PlacementValidator(),
            trayRefillStrategy = TrayRefillStrategy {
                Tray.fromPieces(listOf(single, single, single))
            }
        )
        val apply = ApplyPlacementUseCase(processor)

        return GameViewModel(resume, start, apply, persist)
    }
}

private class InMemoryGameRepository : GameRepository {
    constructor(initialState: GameState? = null, initialBestScore: Int = 0) {
        gameState = initialState
        bestScore = initialBestScore
    }

    private var gameState: GameState? = null
    private var bestScore: Int = 0

    override fun loadCurrentGame(): GameState? = gameState

    override fun saveCurrentGame(state: GameState) {
        gameState = state
    }

    override fun clearCurrentGame() {
        gameState = null
    }

    override fun readBestScore(): Int = bestScore

    override fun writeBestScore(value: Int) {
        bestScore = value
    }
}
