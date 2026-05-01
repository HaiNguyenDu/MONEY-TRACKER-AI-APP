package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class GetWalletDetailUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(walletId: String): AppResult<Wallet> {
        return repository.getWallet(walletId)
    }
}
