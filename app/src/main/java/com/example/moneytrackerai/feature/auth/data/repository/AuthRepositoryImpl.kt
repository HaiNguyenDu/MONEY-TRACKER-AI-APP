package com.example.moneytrackerai.feature.auth.data.repository

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.SessionDataStore
import com.example.moneytrackerai.core.device.DeviceIdProvider
import com.example.moneytrackerai.feature.auth.data.mapper.toAuthSession
import com.example.moneytrackerai.feature.auth.data.mapper.toDomain
import com.example.moneytrackerai.feature.auth.data.mapper.toSessionData
import com.example.moneytrackerai.feature.auth.data.remote.AuthRemoteDataSource
import com.example.moneytrackerai.feature.auth.data.remote.dto.LoginRequestDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.moneytrackerai.feature.auth.domain.model.AuthSession
import com.example.moneytrackerai.feature.auth.domain.model.User
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepositoryImpl @Inject constructor(
    private val remoteDataSource: AuthRemoteDataSource,
    private val sessionDataStore: SessionDataStore,
    private val deviceIdProvider: DeviceIdProvider,
) : AuthRepository {

    override suspend fun login(
        identifier: String,
        password: String,
    ): AppResult<AuthSession> {
        return when (
            val result = remoteDataSource.login(
                LoginRequestDto(
                    identifier = identifier.trim(),
                    password = password,
                    deviceId = deviceIdProvider.getDeviceId(),
                ),
            )
        ) {
            is AppResult.Success -> saveAuthSession(result.data.toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun register(
        fullName: String,
        email: String,
        password: String,
    ): AppResult<AuthSession> {
        val nameParts = fullName.trim().split(Regex("\\s+"), limit = 2)
        val firstName = nameParts.firstOrNull().orEmpty()
        val lastName = nameParts.getOrNull(1)

        return when (
            val result = remoteDataSource.register(
                RegisterRequestDto(
                    email = email.trim(),
                    password = password,
                    username = email.substringBefore("@").ifBlank { null },
                    firstName = firstName.ifBlank { null },
                    lastName = lastName,
                ),
            )
        ) {
            is AppResult.Success -> saveAuthSession(result.data.toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun getCurrentUser(): AppResult<User> {
        return when (val result = remoteDataSource.me()) {
            is AppResult.Success -> AppResult.Success(result.data.toDomain())
            is AppResult.Error -> result
        }
    }

    override fun observeSession(): Flow<AuthSession> {
        return sessionDataStore.observeSession().map { it.toAuthSession() }
    }

    override suspend fun logout() {
        sessionDataStore.clearSession()
    }

    private suspend fun saveAuthSession(authSession: AuthSession): AppResult<AuthSession> {
        if (authSession.accessToken.isNullOrBlank()) {
            return AppResult.Error(
                AppError.Validation("Authentication response did not include an access token."),
            )
        }

        sessionDataStore.saveSession(authSession.toSessionData())
        return AppResult.Success(authSession)
    }
}
