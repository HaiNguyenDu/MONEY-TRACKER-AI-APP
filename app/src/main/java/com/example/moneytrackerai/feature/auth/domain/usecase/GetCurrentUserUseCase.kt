package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.model.User
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class GetCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke(): AppResult<User> {
        return authRepository.getCurrentUser()
    }
}
