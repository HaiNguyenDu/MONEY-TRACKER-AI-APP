package com.example.moneytrackerai.feature.transaction.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.transaction.data.remote.dto.CreateTransactionRequestDto
import com.example.moneytrackerai.feature.transaction.data.remote.dto.UpdateTransactionRequestDto
import com.google.gson.JsonElement
import javax.inject.Inject

class TransactionRemoteDataSource @Inject constructor(
    private val api: TransactionApi,
) {
    suspend fun createTransaction(
        request: CreateTransactionRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall {
            api.createTransaction(request)
        }
    }

    suspend fun getTransactions(
        startDate: String,
        endDate: String,
        type: String?,
        walletId: String?,
        categoryId: String?,
        search: String?,
        sortBy: String?,
        sortOrder: String?,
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
                search = search,
                sortBy = sortBy,
                sortOrder = sortOrder,
                page = page,
                limit = limit,
            )
        }
    }

    suspend fun getTransaction(id: String): AppResult<JsonElement> {
        return safeApiCall {
            api.getTransaction(id)
        }
    }

    suspend fun updateTransaction(
        id: String,
        request: UpdateTransactionRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall {
            api.updateTransaction(id, request)
        }
    }

    suspend fun deleteTransaction(id: String): AppResult<JsonElement> {
        return safeApiCall {
            api.deleteTransaction(id)
        }
    }
}
