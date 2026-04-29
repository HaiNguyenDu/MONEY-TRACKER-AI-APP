package com.example.moneytrackerai.feature.wallet.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import javax.inject.Inject

class HasWalletsUseCase @Inject constructor(
    private val getWalletsUseCase: GetWalletsUseCase,
) {
    suspend operator fun invoke(): AppResult<Boolean> {
        return when (val result = getWalletsUseCase(page = 1, limit = 1)) {
            is AppResult.Success -> AppResult.Success(result.data.isNotEmpty())
            is AppResult.Error -> result
        }
    }
}
