package com.example.moneytrackerai.feature.auth.presentation.login

import com.example.moneytrackerai.core.common.result.AppError

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: AppError? = null,
)
