package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import javax.inject.Inject

class GetWalletsUseCase @Inject constructor(
    private val repository: WalletRepository,
) {
    suspend operator fun invoke(page: Int = 1, limit: Int = 20): AppResult<List<Wallet>> {
        return repository.getWallets(page = page, limit = limit)
    }
}
