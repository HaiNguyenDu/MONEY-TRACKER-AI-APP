package com.example.moneytrackerai.feature.transaction.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun TransactionsRoute(
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onOpenFilterSheet: () -> Unit,
    onOpenWalletFilter: () -> Unit,
    onOpenCategoryFilter: () -> Unit,
    onOpenDatePicker: () -> Unit,
    onOpenPeriodPicker: () -> Unit,
    onNavigateToAiChat: () -> Unit,
    onShowError: (com.example.moneytrackerai.core.common.result.AppError) -> Unit = {},
    viewModel: TransactionsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                TransactionsUiEffect.NavigateToAddTransaction -> onNavigateToAddTransaction()
                is TransactionsUiEffect.NavigateToTransactionDetail -> {
                    onNavigateToTransactionDetail(effect.transactionId)
                }
                TransactionsUiEffect.OpenFilterSheet -> onOpenFilterSheet()
                TransactionsUiEffect.OpenWalletFilter -> onOpenWalletFilter()
                TransactionsUiEffect.OpenCategoryFilter -> onOpenCategoryFilter()
                TransactionsUiEffect.OpenDatePicker -> onOpenDatePicker()
                TransactionsUiEffect.OpenPeriodPicker -> onOpenPeriodPicker()
                TransactionsUiEffect.NavigateToAiChat -> onNavigateToAiChat()
                is TransactionsUiEffect.ShowError -> onShowError(effect.error)
            }
        }
    }

    TransactionsScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
