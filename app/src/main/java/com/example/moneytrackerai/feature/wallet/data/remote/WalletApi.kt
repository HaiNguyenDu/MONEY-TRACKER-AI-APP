package com.example.moneytrackerai.feature.wallet.data.remote

import com.example.moneytrackerai.feature.wallet.data.remote.dto.CreateWalletRequestDto
import com.example.moneytrackerai.feature.wallet.data.remote.dto.UpdateWalletRequestDto
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.POST
import retrofit2.http.Query

interface WalletApi {

    @GET("wallets")
    suspend fun getWallets(
        @Query("page") page: Int,
        @Query("limit") limit: Int,
    ): Response<JsonElement>

    @GET("wallets/{id}")
    suspend fun getWallet(
        @Path("id") id: String,
    ): Response<JsonElement>

    @POST("wallets")
    suspend fun createWallet(
        @Body request: CreateWalletRequestDto,
    ): Response<JsonElement>

    @PATCH("wallets/{id}")
    suspend fun updateWallet(
        @Path("id") id: String,
        @Body request: UpdateWalletRequestDto,
    ): Response<JsonElement>

    @DELETE("wallets/{id}")
    suspend fun deleteWallet(
        @Path("id") id: String,
    ): Response<JsonElement>
}
