package com.shahtott.composed_logic

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shahtott.composed_logic.ui.home.HomeScreen
import com.shahtott.composed_logic.ui.home.HomeViewModel
import com.shahtott.composed_logic.ui.theme.Composed_logicTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Composed_logicTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                HomeScreen(state = state, controllers = viewModel.controllers)
            }
        }
    }
}
