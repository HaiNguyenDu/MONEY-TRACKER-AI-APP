package com.example.moneytrackerai.feature.report.presentation.full

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun FullReportRoute(
    onBackClick: () -> Unit,
    onAskAiClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
    viewModel: FullReportViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                FullReportUiEffect.NavigateBack -> onBackClick()
                FullReportUiEffect.NavigateToAiChat -> onAskAiClick()
                FullReportUiEffect.NavigateToAddTransaction -> onAddTransactionClick()
                is FullReportUiEffect.ShowError -> Unit
            }
        }
    }

    FullReportScreen(
        uiState = uiState.value,
        onEvent = viewModel::onEvent,
    )
}
