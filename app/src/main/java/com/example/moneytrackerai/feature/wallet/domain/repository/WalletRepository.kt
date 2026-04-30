package com.example.moneytrackerai.feature.wallet.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import java.math.BigDecimal

interface WalletRepository {
    suspend fun getWallets(page: Int = 1, limit: Int = 20): AppResult<List<Wallet>>

    suspend fun createWallet(
        name: String,
        icon: String,
        description: String?,
        balance: BigDecimal,
        color: String,
        currencyCode: String,
        isDefault: Boolean,
        isExcludedFromReport: Boolean,
    ): AppResult<Wallet>
}
