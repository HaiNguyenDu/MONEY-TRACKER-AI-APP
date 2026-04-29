package com.example.moneytrackerai.feature.wallet.data.remote

import com.example.moneytrackerai.feature.wallet.data.remote.dto.CreateWalletRequestDto
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface WalletApi {

    @GET("wallets")
    suspend fun getWallets(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<JsonElement>

    @POST("wallets")
    suspend fun createWallet(
        @Body request: CreateWalletRequestDto,
    ): Response<JsonElement>
}
