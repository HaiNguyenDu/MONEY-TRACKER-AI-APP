package com.example.moneytrackerai.feature.auth.data.remote

import com.example.moneytrackerai.feature.auth.data.remote.dto.AuthResponseDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.RefreshTokenRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthRefreshApi {

    @POST("auth/refresh")
    suspend fun refresh(
        @Body request: RefreshTokenRequestDto,
    ): Response<AuthResponseDto>
}
