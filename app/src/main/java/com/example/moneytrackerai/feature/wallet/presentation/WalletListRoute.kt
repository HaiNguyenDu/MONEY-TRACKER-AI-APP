package com.example.moneytrackerai.feature.wallet.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun WalletListRoute(
    onBackClick: () -> Unit,
    onNavigateToAddWallet: () -> Unit,
    onNavigateToWalletDetail: (String) -> Unit,
    viewModel: WalletListViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                WalletListUiEffect.NavigateBack -> onBackClick()
                WalletListUiEffect.NavigateToAddWallet -> onNavigateToAddWallet()
                is WalletListUiEffect.NavigateToWalletDetail -> {
                    onNavigateToWalletDetail(effect.walletId)
                }
            }
        }
    }

    WalletListScreen(
        uiState = uiState,
        onEvent = viewModel::onEvent,
    )
}
