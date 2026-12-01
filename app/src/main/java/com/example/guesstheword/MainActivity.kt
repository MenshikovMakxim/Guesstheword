package com.example.guesstheword

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import com.example.guesstheword.ui.GameScreen
import com.example.guesstheword.ui.GameViewModel
import com.example.guesstheword.ui.theme.GuessTheWordTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GuessTheWordTheme {
                GameScreen(viewModel)
            }
        }
    }
}
