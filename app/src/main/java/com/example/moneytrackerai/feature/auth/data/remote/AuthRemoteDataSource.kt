package com.example.moneytrackerai.feature.auth.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.auth.data.remote.dto.AuthResponseDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.LoginRequestDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.UserDto
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val authApi: AuthApi,
) {

    suspend fun login(request: LoginRequestDto): AppResult<AuthResponseDto> {
        return safeApiCall {
            authApi.login(request)
        }
    }

    suspend fun register(request: RegisterRequestDto): AppResult<AuthResponseDto> {
        return safeApiCall {
            authApi.register(request)
        }
    }

    suspend fun me(): AppResult<UserDto> {
        return safeApiCall {
            authApi.me()
        }
    }
}
