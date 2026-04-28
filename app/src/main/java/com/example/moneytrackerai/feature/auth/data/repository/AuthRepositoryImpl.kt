package com.example.moneytrackerai.feature.auth.data.repository

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.User
import com.example.moneytrackerai.feature.auth.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    override suspend fun login(
        email: String,
        password: String,
    ): AppResult<User> {
        return AppResult.Error(
            AppError.Validation("Auth API contract is not configured yet."),
        )
    }
}
