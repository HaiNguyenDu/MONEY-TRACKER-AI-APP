package com.example.moneytrackerai.feature.auth.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.model.User
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun login(
        identifier: String,
        password: String,
    ): AppResult<AuthSession>

    suspend fun register(
        fullName: String,
        email: String,
        password: String,
    ): AppResult<AuthSession>

    suspend fun getCurrentUser(): AppResult<User>

    fun observeSession(): Flow<AuthSession>

    suspend fun logout()
}
