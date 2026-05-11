package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun AddTransactionRoute(
    onBackClick: () -> Unit,
    onTransactionSaved: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit = {},
    onOpenCurrencyPicker: () -> Unit,
    onOpenDateTimePicker: () -> Unit,
    onOpenAttachmentOptions: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onShowSuccess: () -> Unit,
    onShowError: (com.example.moneytrackerai.core.common.result.AppError) -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddTransactionUiEffect.NavigateBack -> onBackClick()
                AddTransactionUiEffect.OpenCurrencyPicker -> onOpenCurrencyPicker()
                AddTransactionUiEffect.OpenDateTimePicker -> onOpenDateTimePicker()
                AddTransactionUiEffect.OpenAttachmentOptions -> onOpenAttachmentOptions()
                AddTransactionUiEffect.OpenLocationPicker -> onOpenLocationPicker()
                AddTransactionUiEffect.NavigateAfterSave -> onTransactionSaved()
                is AddTransactionUiEffect.NavigateToTransactionDetail -> onNavigateToTransactionDetail(effect.transactionId)
                AddTransactionUiEffect.ShowSuccess -> onShowSuccess()
                is AddTransactionUiEffect.ShowError -> onShowError(effect.error)
            }
        }
    }

    AddTransactionScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
