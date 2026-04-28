package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(
        fullName: String,
        email: String,
        password: String,
        confirmPassword: String? = null,
    ): AppResult<AuthSession> {
        if (fullName.isBlank() || email.isBlank() || password.isBlank()) {
            return AppResult.Error(
                AppError.Validation("Full name, email, and password are required."),
            )
        }

        if (confirmPassword != null && confirmPassword != password) {
            return AppResult.Error(
                AppError.Validation("Passwords do not match."),
            )
        }

        return authRepository.register(
            fullName = fullName,
            email = email,
            password = password,
        )
    }
}
