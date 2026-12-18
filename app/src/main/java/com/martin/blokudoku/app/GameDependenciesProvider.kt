package com.martin.blokudoku.app

import android.content.Context
import com.martin.blokudoku.feature.game.vm.GameViewModelContract

object GameDependenciesProvider {
    @Volatile
    var overrideFactory: ((Context) -> GameViewModelContract)? = null

    fun createGameViewModel(context: Context): GameViewModelContract {
        val factory = overrideFactory
        return if (factory != null) {
            factory(context)
        } else {
            GameDependencies.createGameViewModel(context)
        }
    }
}
