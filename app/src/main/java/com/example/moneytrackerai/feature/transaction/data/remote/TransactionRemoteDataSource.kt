package com.example.moneytrackerai.feature.transaction.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.google.gson.JsonElement
import javax.inject.Inject

class TransactionRemoteDataSource @Inject constructor(
    private val api: TransactionApi,
) {
    suspend fun getTransactions(
        startDate: String,
        endDate: String,
        type: String?,
        walletId: String?,
        categoryId: String?,
        page: Int,
        limit: Int,
    ): AppResult<JsonElement> {
        return safeApiCall {
            api.getTransactions(
                startDate = startDate,
                endDate = endDate,
                type = type,
                walletId = walletId,
                categoryId = categoryId,
                page = page,
                limit = limit,
            )
        }
    }
}
