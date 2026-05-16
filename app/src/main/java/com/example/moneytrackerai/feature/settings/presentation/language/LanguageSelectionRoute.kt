package com.example.moneytrackerai.feature.settings.presentation.language

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun LanguageSelectionRoute(
    onContinueToApp: () -> Unit,
    viewModel: LanguageSelectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BackHandler(enabled = true) {
        // First launch language selection is required before entering the app.
    }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                LanguageSelectionUiEffect.ContinueToApp -> onContinueToApp()
            }
        }
    }

    LanguageSelectionScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
