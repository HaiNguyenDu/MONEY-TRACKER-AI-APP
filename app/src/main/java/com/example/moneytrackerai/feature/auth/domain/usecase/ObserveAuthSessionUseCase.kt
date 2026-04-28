package com.example.moneytrackerai.feature.auth.domain.usecase

import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class ObserveAuthSessionUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {

    operator fun invoke(): Flow<AuthSession> {
        return authRepository.observeSession()
    }
}
