package com.example.moneytrackerai.feature.auth.presentation.signin

sealed interface SignInUiEvent {
    data class EmailChanged(val value: String) : SignInUiEvent
    data class PasswordChanged(val value: String) : SignInUiEvent
    data object TogglePasswordVisibility : SignInUiEvent
    data object SubmitClicked : SignInUiEvent
    data object GoogleAuthClicked : SignInUiEvent
    data object ForgotPasswordClicked : SignInUiEvent
    data object SignUpClicked : SignInUiEvent
}
