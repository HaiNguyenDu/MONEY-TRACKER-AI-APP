package com.example.moneytrackerai.feature.transaction.data.remote

import com.example.moneytrackerai.feature.transaction.data.remote.dto.CreateTransactionRequestDto
import com.google.gson.JsonElement
import retrofit2.http.Body
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface TransactionApi {
    @POST("transactions")
    suspend fun createTransaction(
        @Body request: CreateTransactionRequestDto,
    ): Response<JsonElement>

    @GET("transactions")
    suspend fun getTransactions(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("type") type: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("search") search: String?,
        @Query("sortBy") sortBy: String?,
        @Query("sortOrder") sortOrder: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<JsonElement>
}
