package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitWalletMutation
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class DeleteWalletUseCase @Inject constructor(
    private val repository: WalletRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(walletId: String): AppResult<Unit> {
        val result = repository.deleteWallet(walletId)
        if (result is AppResult.Success) {
            appDataChangeBus.emitWalletMutation(walletId)
        }
        return result
    }
}
