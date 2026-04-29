package com.example.moneytrackerai.core.network

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.SessionData

interface TokenRefresher {
    suspend fun refresh(refreshToken: String): AppResult<SessionData>
}
