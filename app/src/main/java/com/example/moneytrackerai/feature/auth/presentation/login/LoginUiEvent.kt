package com.example.moneytrackerai.feature.auth.presentation.login

sealed interface LoginUiEvent {
    data class EmailChanged(val value: String) : LoginUiEvent
    data class PasswordChanged(val value: String) : LoginUiEvent
    data object SubmitClicked : LoginUiEvent
}
