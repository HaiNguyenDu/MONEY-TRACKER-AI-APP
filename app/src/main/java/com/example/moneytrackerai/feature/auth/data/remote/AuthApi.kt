package com.example.moneytrackerai.feature.auth.data.remote

import com.example.moneytrackerai.feature.auth.data.remote.dto.AuthResponseDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.LoginRequestDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.RegisterRequestDto
import com.example.moneytrackerai.feature.auth.data.remote.dto.UserDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequestDto,
    ): Response<AuthResponseDto>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequestDto,
    ): Response<AuthResponseDto>

    @GET("auth/me")
    suspend fun me(): Response<UserDto>
}
