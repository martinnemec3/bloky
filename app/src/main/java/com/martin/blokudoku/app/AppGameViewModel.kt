package com.martin.blokudoku.app

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.martin.blokudoku.feature.game.vm.GameViewModelContract

class AppGameViewModel(
    context: Context
) : ViewModel() {
    val gameViewModel: GameViewModelContract = GameDependenciesProvider.createGameViewModel(context)
}

class AppGameViewModelFactory(
    private val appContext: Context
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppGameViewModel::class.java)) {
            return AppGameViewModel(appContext) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
