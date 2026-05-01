package com.example.moneytrackerai.feature.wallet.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import java.math.BigDecimal

interface WalletRepository {
    suspend fun getWallets(page: Int = 1, limit: Int = 20): AppResult<List<Wallet>>

    suspend fun getWallet(id: String): AppResult<Wallet>

    suspend fun createWallet(
        name: String,
        type: WalletType,
        icon: String,
        description: String?,
        balance: BigDecimal,
        color: String,
        currencyCode: String,
        isDefault: Boolean,
        isExcludedFromReport: Boolean,
    ): AppResult<Wallet>

    suspend fun updateWallet(
        id: String,
        name: String? = null,
        type: WalletType? = null,
        icon: String? = null,
        description: String? = null,
        balance: BigDecimal? = null,
        color: String? = null,
        currencyCode: String? = null,
        isDefault: Boolean? = null,
        isExcludedFromReport: Boolean? = null,
    ): AppResult<Wallet>

    suspend fun deleteWallet(id: String): AppResult<Unit>
}
