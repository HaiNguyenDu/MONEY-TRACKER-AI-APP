package com.example.moneytrackerai.feature.auth.presentation.signin

import com.example.moneytrackerai.shared.component.UiMessage

sealed interface SignInUiEffect {
    data object NavigateToSignUp : SignInUiEffect
    data object NavigateForgotPassword : SignInUiEffect
    data object NavigateHome : SignInUiEffect
    data object NavigateFirstWalletSetup : SignInUiEffect
    data class ShowMessage(val message: UiMessage) : SignInUiEffect
}
