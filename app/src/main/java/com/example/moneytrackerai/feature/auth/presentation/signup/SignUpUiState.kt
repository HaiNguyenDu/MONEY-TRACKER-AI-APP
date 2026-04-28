package com.example.moneytrackerai.feature.auth.presentation.signup

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.shared.component.UiMessage

data class SignUpUiState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isPasswordVisible: Boolean = false,
    val isConfirmPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val fullNameError: UiMessage? = null,
    val emailError: UiMessage? = null,
    val passwordError: UiMessage? = null,
    val confirmPasswordError: UiMessage? = null,
    val generalError: AppError? = null,
)
