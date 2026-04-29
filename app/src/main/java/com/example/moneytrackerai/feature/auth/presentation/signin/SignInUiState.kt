package com.example.moneytrackerai.feature.auth.presentation.signin

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.shared.component.UiMessage

data class SignInUiState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: UiMessage? = null,
    val passwordError: UiMessage? = null,
    val generalError: AppError? = null,
)
