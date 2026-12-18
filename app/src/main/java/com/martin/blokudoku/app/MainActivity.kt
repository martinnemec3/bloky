package com.martin.blokudoku.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.martin.blokudoku.app.ui.GameScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        actionBar?.hide()
        setContent {
            val holder: AppGameViewModel = viewModel(
                factory = AppGameViewModelFactory(applicationContext)
            )
            GameScreen(holder.gameViewModel)
        }
    }
}
