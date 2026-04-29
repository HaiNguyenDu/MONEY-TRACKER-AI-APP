package com.example.moneytrackerai.feature.auth.presentation.signup

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface SignUpUiEffect {
    data object NavigateToSignIn : SignUpUiEffect
    data object NavigateHome : SignUpUiEffect
    data object NavigateFirstWalletSetup : SignUpUiEffect
    data class ShowMessage(val message: UiMessage) : SignUpUiEffect
}
