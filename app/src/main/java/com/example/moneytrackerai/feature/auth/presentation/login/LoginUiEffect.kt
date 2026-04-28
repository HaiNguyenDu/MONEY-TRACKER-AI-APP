package com.example.moneytrackerai.feature.auth.presentation.login

sealed interface LoginUiEffect {
    data object NavigateHome : LoginUiEffect
    data class ShowMessage(val message: String) : LoginUiEffect
}
