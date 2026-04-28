package com.example.moneytrackerai.feature.auth.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.User

interface AuthRepository {
    suspend fun login(
        email: String,
        password: String,
    ): AppResult<User>
}
