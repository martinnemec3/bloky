package com.martin.blokudoku.app

import android.content.Context
import com.martin.blokudoku.app.data.DataStoreGamePersistenceDataSource
import com.martin.blokudoku.app.data.MigratingGamePersistenceDataSource
import com.martin.blokudoku.app.data.SharedPrefsGamePersistenceDataSource
import com.martin.blokudoku.app.data.SharedPrefsGameRepository
import com.martin.blokudoku.core.domain.engine.GameTurnProcessor
import com.martin.blokudoku.core.domain.engine.TrayRefillStrategy
import com.martin.blokudoku.core.domain.generator.PieceCatalogLoader
import com.martin.blokudoku.core.domain.generator.PieceGenerator
import com.martin.blokudoku.core.domain.usecase.ApplyPlacementUseCase
import com.martin.blokudoku.core.domain.usecase.PersistGameUseCase
import com.martin.blokudoku.core.domain.usecase.ResumeGameUseCase
import com.martin.blokudoku.core.domain.usecase.StartNewGameUseCase
import com.martin.blokudoku.feature.game.vm.GameViewModel
import com.martin.blokudoku.feature.game.vm.GameViewModelContract

object GameDependencies {
    fun createGameViewModel(context: Context): GameViewModelContract {
        val catalogJson = context.assets.open("piece_catalog_v1.json").bufferedReader().use { it.readText() }
        val catalog = PieceCatalogLoader().loadFromString(catalogJson)
        val generator = PieceGenerator(catalog)
        val persistenceDataSource = MigratingGamePersistenceDataSource(
            primary = DataStoreGamePersistenceDataSource(context),
            legacy = SharedPrefsGamePersistenceDataSource(context)
        )
        val repository = SharedPrefsGameRepository(persistenceDataSource)

        val start = StartNewGameUseCase(generator)
        val resume = ResumeGameUseCase(repository, start)
        val persist = PersistGameUseCase(repository)

        val processor = GameTurnProcessor(
            trayRefillStrategy = TrayRefillStrategy { state ->
                generator.generateTray(state.board)
            }
        )
        val apply = ApplyPlacementUseCase(processor)

        return GameViewModel(
            resumeGameUseCase = resume,
            startNewGameUseCase = start,
            applyPlacementUseCase = apply,
            persistGameUseCase = persist
        )
    }
}
