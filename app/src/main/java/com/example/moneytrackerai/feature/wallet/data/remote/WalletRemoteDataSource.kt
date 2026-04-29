package com.example.moneytrackerai.feature.wallet.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.wallet.data.remote.dto.CreateWalletRequestDto
import com.google.gson.JsonElement
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val walletApi: WalletApi,
) {
    suspend fun getWallets(page: Int, limit: Int): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.getWallets(page = page, limit = limit)
        }
    }

    suspend fun createWallet(request: CreateWalletRequestDto): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.createWallet(request)
        }
    }
}
