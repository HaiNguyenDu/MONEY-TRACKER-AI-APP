package com.example.moneytrackerai.feature.auth.data.remote

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.SessionData
import com.example.moneytrackerai.core.network.TokenRefresher
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.auth.data.mapper.toDomain
import com.example.moneytrackerai.feature.auth.data.mapper.toSessionData
import com.example.moneytrackerai.feature.auth.data.remote.dto.RefreshTokenRequestDto
import javax.inject.Inject

class AuthTokenRefresher @Inject constructor(
    private val authRefreshApi: AuthRefreshApi,
) : TokenRefresher {

    override suspend fun refresh(refreshToken: String): AppResult<SessionData> {
        return when (
            val result = safeApiCall {
                authRefreshApi.refresh(
                    RefreshTokenRequestDto(refreshToken = refreshToken),
                )
            }
        ) {
            is AppResult.Success -> {
                val sessionData = result.data.toDomain().toSessionData()
                if (sessionData.accessToken.isNullOrBlank()) {
                    AppResult.Error(AppError.Unknown(message = "Refresh response missing access token"))
                } else {
                    AppResult.Success(sessionData)
                }
            }
            is AppResult.Error -> result
        }
    }
}
