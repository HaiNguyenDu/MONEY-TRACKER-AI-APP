package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class DeleteWalletUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(walletId: String): AppResult<Unit> {
        return repository.deleteWallet(walletId)
    }
}
