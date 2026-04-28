package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(
        identifier: String,
        password: String,
    ): AppResult<AuthSession> {
        if (identifier.isBlank() || password.isBlank()) {
            return AppResult.Error(
                AppError.Validation("Identifier and password are required."),
            )
        }

        return authRepository.login(
            identifier = identifier,
            password = password,
        )
    }
}
