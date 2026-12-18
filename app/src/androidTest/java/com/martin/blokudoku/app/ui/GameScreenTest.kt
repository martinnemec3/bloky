package com.martin.blokudoku.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
import com.martin.blokudoku.feature.game.vm.GameIntent
import com.martin.blokudoku.feature.game.vm.GameUiEffect
import com.martin.blokudoku.feature.game.vm.GameUiState
import com.martin.blokudoku.feature.game.vm.GameViewModel
import com.martin.blokudoku.feature.game.vm.GameViewModelContract
import org.junit.Rule
import org.junit.Test

class GameScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val single = PieceShape("single", listOf(Cell(0, 0)))

    @Test
    fun selectingTrayAndTappingBoardIncreasesScore() {
        composeRule.setContent {
            GameScreen(createInMemoryGameViewModel())
        }

        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 0")

        composeRule.onNodeWithTag("tray_button_0").performClick()
        composeRule.onNodeWithTag("board_cell_4_4").performClick()

        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 1")
    }

    @Test
    fun invalidSecondDropOnSameCellDoesNotIncreaseScore() {
        composeRule.setContent {
            GameScreen(createInMemoryGameViewModel())
        }

        composeRule.onNodeWithTag("tray_button_0").performClick()
        composeRule.onNodeWithTag("board_cell_4_4").performClick()
        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 1")

        composeRule.onNodeWithTag("tray_button_1").performClick()
        composeRule.onNodeWithTag("board_cell_4_4").performClick()

        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 1")
    }

    @Test
    fun restartResetsScoreAndClearsBoard() {
        composeRule.setContent {
            GameScreen(createInMemoryGameViewModel())
        }

        composeRule.onNodeWithTag("tray_button_0").performClick()
        composeRule.onNodeWithTag("board_cell_3_3").performClick()
        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 1")

        composeRule.onNodeWithTag("restart_button").performClick()

        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 0")
        composeRule.onNodeWithTag("tray_button_0").performClick()
        composeRule.onNodeWithTag("board_cell_3_3").performClick()
        composeRule.onNodeWithTag("score_text").assertTextContains("Score: 1")
    }

    @Test
    fun gameOverDialogIsShownWhenStateRequestsIt() {
        composeRule.setContent {
            GameScreen(
                FakeGameViewModel(
                    GameUiState(
                        score = 77,
                        bestScore = 100,
                        streak = 0,
                        status = GameStatus.GameOver,
                        boardCells = List(81) { false },
                        trayPieceIds = listOf(null, null, null),
                        showGameOverDialog = true
                    )
                )
            )
        }

        composeRule.onNodeWithText("Game Over").assertIsDisplayed()
        composeRule.onNodeWithText("Final score: 77").assertIsDisplayed()
    }

    private fun createInMemoryGameViewModel(): GameViewModel {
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

private class FakeGameViewModel(
    override var currentState: GameUiState
) : GameViewModelContract {
    private val listeners = mutableSetOf<(GameUiState) -> Unit>()

    override fun onIntent(intent: GameIntent) {
        // No-op for this instrumentation assertion.
    }

    override fun consumeEffects(): List<GameUiEffect> = emptyList()

    override fun addStateListener(listener: (GameUiState) -> Unit) {
        listeners.add(listener)
        listener(currentState)
    }

    override fun removeStateListener(listener: (GameUiState) -> Unit) {
        listeners.remove(listener)
    }
}

private class InMemoryGameRepository : GameRepository {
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
