package com.example.moneytrackerai.feature.auth.presentation.signup

sealed interface SignUpUiEffect {
    data object NavigateToSignIn : SignUpUiEffect
    data object NavigateHome : SignUpUiEffect
    data class ShowMessage(val message: String) : SignUpUiEffect
}
