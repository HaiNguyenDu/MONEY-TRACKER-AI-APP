package com.example.moneytrackerai.feature.auth.presentation.signup

sealed interface SignUpUiEvent {
    data class FullNameChanged(val value: String) : SignUpUiEvent
    data class EmailChanged(val value: String) : SignUpUiEvent
    data class PasswordChanged(val value: String) : SignUpUiEvent
    data class ConfirmPasswordChanged(val value: String) : SignUpUiEvent
    data object TogglePasswordVisibility : SignUpUiEvent
    data object ToggleConfirmPasswordVisibility : SignUpUiEvent
    data object SubmitClicked : SignUpUiEvent
    data object GoogleAuthClicked : SignUpUiEvent
    data object SignInClicked : SignUpUiEvent
}
