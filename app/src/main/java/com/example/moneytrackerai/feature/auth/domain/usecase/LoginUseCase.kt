package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.User
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(
        email: String,
        password: String,
    ): AppResult<User> {
        if (email.isBlank() || password.isBlank()) {
            return AppResult.Error(
                AppError.Validation("Email and password are required."),
            )
        }

        return authRepository.login(
            email = email,
            password = password,
        )
    }
}
