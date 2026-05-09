package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import java.math.BigDecimal
import javax.inject.Inject

class UpdateWalletUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(
        id: String,
        name: String? = null,
        type: WalletType? = null,
        icon: String? = null,
        description: String? = null,
        balance: BigDecimal? = null,
        currencyCode: String? = null,
        color: String? = null,
        isDefault: Boolean? = null,
        isExcludedFromReport: Boolean? = null,
    ): AppResult<Wallet> {
        return repository.updateWallet(
            id = id,
            name = name,
            type = type,
            icon = icon,
            description = description,
            balance = balance,
            currencyCode = currencyCode,
            color = color,
            isDefault = isDefault,
            isExcludedFromReport = isExcludedFromReport,
        )
    }
}
