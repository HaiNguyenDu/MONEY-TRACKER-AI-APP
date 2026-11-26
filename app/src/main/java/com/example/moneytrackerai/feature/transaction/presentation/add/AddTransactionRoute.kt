package com.example.moneytrackerai.feature.transaction.presentation.add

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.shared.component.image.ImageSourcePickerHost

@Composable
fun AddTransactionRoute(
    onBackClick: () -> Unit,
    onTransactionSaved: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit = {},
    onOpenCurrencyPicker: () -> Unit,
    onOpenLocationPicker: () -> Unit,
    onShowSuccess: () -> Unit,
    onShowError: (AppError) -> Unit,
    viewModel: AddTransactionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showImageSourcePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                AddTransactionUiEffect.NavigateBack -> onBackClick()
                AddTransactionUiEffect.OpenCurrencyPicker -> onOpenCurrencyPicker()
                AddTransactionUiEffect.OpenAttachmentOptions -> {
                    showImageSourcePicker = true
                }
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

    ImageSourcePickerHost(
        visible = showImageSourcePicker,
        onDismiss = { showImageSourcePicker = false },
        onImageSelected = { uri ->
            viewModel.onEvent(AddTransactionUiEvent.OnImageSelected(uri))
        },
        onError = { pickerError ->
            onShowError(
                AppError.Unknown(
                    message = context.getString(pickerError.messageResId),
                )
            )
        },
    )
}
