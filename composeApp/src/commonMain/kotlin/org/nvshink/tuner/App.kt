package org.nvshink.tuner

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import org.nvshink.tuner.features.tuner.presentation.TunerIntent
import org.nvshink.tuner.features.tuner.presentation.TunerScreen
import org.nvshink.tuner.features.tuner.presentation.TunerState
import org.nvshink.tuner.features.tuner.presentation.TunerViewModel

/**
 * Main App composable for the Tuner application
 */
@Composable
fun App() {
    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            // Create ViewModel - in production this would be injected via Koin
            val viewModel: TunerViewModel = viewModel()
            
            // Collect state
            val state by viewModel.state.collectAsState()
            
            // Render Tuner Screen
            TunerScreen(
                state = state,
                onIntent = { intent ->
                    viewModel.processIntent(intent)
                }
            )
        }
    }
}
