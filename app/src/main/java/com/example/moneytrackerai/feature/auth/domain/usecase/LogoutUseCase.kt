package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    suspend operator fun invoke() {
        authRepository.logout()
    }
}
