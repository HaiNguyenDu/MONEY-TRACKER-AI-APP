package com.example.moneytrackerai.core.navigation

sealed interface AppStartUiState {
    data object Loading : AppStartUiState
    data object LanguageSelectionRequired : AppStartUiState
    data object Authenticated : AppStartUiState
    data object FirstWalletRequired : AppStartUiState
    data object Unauthenticated : AppStartUiState
}
