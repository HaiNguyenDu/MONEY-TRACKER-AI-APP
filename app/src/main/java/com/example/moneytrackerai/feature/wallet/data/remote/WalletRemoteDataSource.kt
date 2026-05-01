package com.example.moneytrackerai.feature.wallet.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.wallet.data.remote.dto.CreateWalletRequestDto
import com.example.moneytrackerai.feature.wallet.data.remote.dto.UpdateWalletRequestDto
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

    suspend fun getWallet(id: String): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.getWallet(id = id)
        }
    }

    suspend fun createWallet(request: CreateWalletRequestDto): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.createWallet(request)
        }
    }

    suspend fun updateWallet(id: String, request: UpdateWalletRequestDto): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.updateWallet(id = id, request = request)
        }
    }

    suspend fun deleteWallet(id: String): AppResult<JsonElement> {
        return safeApiCall {
            walletApi.deleteWallet(id = id)
        }
    }
}
