package com.example.moneytrackerai.feature.home.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    onNavigateToNotifications: () -> Unit,
    onNavigateToWallets: () -> Unit,
    onNavigateToAddTransaction: () -> Unit,
    onNavigateToScanBill: () -> Unit,
    onNavigateToAiChat: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToTransactionDetail: (String) -> Unit,
    onNavigateToMap: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeUiEffect.NavigateNotifications -> onNavigateToNotifications()
                HomeUiEffect.NavigateWallets -> onNavigateToWallets()
                HomeUiEffect.NavigateAddTransaction -> onNavigateToAddTransaction()
                HomeUiEffect.NavigateScanBill -> onNavigateToScanBill()
                HomeUiEffect.NavigateAiChat -> onNavigateToAiChat()
                HomeUiEffect.NavigateReports -> onNavigateToReports()
                is HomeUiEffect.NavigateTransactionDetail -> {
                    onNavigateToTransactionDetail(effect.transactionId)
                }
                HomeUiEffect.NavigateMap -> onNavigateToMap()
                is HomeUiEffect.ShowError -> Unit
            }
        }
    }

    HomeScreen(
        uiState = uiState.value,
        onEvent = viewModel::onEvent,
    )
}
