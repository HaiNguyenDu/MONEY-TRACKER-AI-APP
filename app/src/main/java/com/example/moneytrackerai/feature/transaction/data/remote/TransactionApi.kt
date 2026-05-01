package com.example.moneytrackerai.feature.transaction.data.remote

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface TransactionApi {
    @GET("transactions")
    suspend fun getTransactions(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("type") type: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<JsonElement>
}
