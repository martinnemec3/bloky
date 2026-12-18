package com.martin.blokudoku.feature.game.vm

import com.martin.blokudoku.core.domain.engine.PlacementCommand
import com.martin.blokudoku.core.domain.engine.TurnOutcome
import com.martin.blokudoku.core.domain.model.GameState
import com.martin.blokudoku.core.domain.usecase.ApplyPlacementUseCase
import com.martin.blokudoku.core.domain.usecase.PersistGameUseCase
import com.martin.blokudoku.core.domain.usecase.ResumeGameUseCase
import com.martin.blokudoku.core.domain.usecase.StartNewGameUseCase

class GameViewModel(
    private val resumeGameUseCase: ResumeGameUseCase,
    private val startNewGameUseCase: StartNewGameUseCase,
    private val applyPlacementUseCase: ApplyPlacementUseCase,
    private val persistGameUseCase: PersistGameUseCase,
    private val mapper: GameStateToUiStateMapper = GameStateToUiStateMapper()
) : GameViewModelContract {
    private var gameState: GameState = resumeGameUseCase()
    private var effectQueue: MutableList<GameUiEffect> = mutableListOf()
    private var dragPreview: DragPreview = DragPreview()
    private var showPauseOverlay: Boolean = false
    private val listeners = mutableSetOf<(GameUiState) -> Unit>()

    override var currentState: GameUiState = mapper.map(gameState, dragPreview, showPauseOverlay)
        private set

    override fun onIntent(intent: GameIntent) {
        when (intent) {
            is GameIntent.StartNewGame,
            is GameIntent.RestartTapped -> {
                gameState = startNewGameUseCase(bestScore = gameState.bestScore)
                persistGameUseCase(gameState)
                dragPreview = DragPreview()
                showPauseOverlay = false
                pushState()
            }

            is GameIntent.ResumeGame -> {
                showPauseOverlay = false
                pushState()
            }

            is GameIntent.PauseTapped -> {
                showPauseOverlay = !showPauseOverlay
                pushState()
            }

            is GameIntent.DragStarted -> {
                dragPreview = dragPreview.copy(trayIndex = intent.trayIndex)
                pushState()
            }

            is GameIntent.DragMoved -> {
                dragPreview = dragPreview.copy(boardRow = intent.boardRow, boardCol = intent.boardCol)
                pushState()
            }

            is GameIntent.DropRequested -> {
                val result = applyPlacementUseCase(
                    gameState,
                    PlacementCommand(intent.trayIndex, intent.boardRow, intent.boardCol)
                )
                gameState = result.state
                if (result.outcome == TurnOutcome.Applied) {
                    persistGameUseCase(gameState)
                }

                when (result.outcome) {
                    TurnOutcome.Applied -> {
                        effectQueue.add(GameUiEffect.PlayPlacementSound)
                        if (gameState.streak > 0) {
                            effectQueue.add(GameUiEffect.PlayClearSound)
                        }
                        effectQueue.add(GameUiEffect.TriggerHaptic)
                    }

                    TurnOutcome.InvalidDrop -> {
                        effectQueue.add(GameUiEffect.PlayInvalidDropSound)
                    }

                    TurnOutcome.Ignored -> {
                        // No-op for paused/non-running states in this contract.
                    }
                }

                dragPreview = DragPreview()
                pushState()
            }
        }
    }

    override fun consumeEffects(): List<GameUiEffect> {
        val effects = effectQueue.toList()
        effectQueue.clear()
        return effects
    }

    override fun addStateListener(listener: (GameUiState) -> Unit) {
        listeners.add(listener)
    }

    override fun removeStateListener(listener: (GameUiState) -> Unit) {
        listeners.remove(listener)
    }

    private fun pushState() {
        currentState = mapper.map(gameState, dragPreview, showPauseOverlay)
        listeners.forEach { listener -> listener(currentState) }
    }
}
