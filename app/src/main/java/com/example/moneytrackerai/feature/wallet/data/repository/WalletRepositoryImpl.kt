package com.example.moneytrackerai.feature.wallet.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.wallet.data.mapper.toDomain
import com.example.moneytrackerai.feature.wallet.data.mapper.toWalletListResponseDto
import com.example.moneytrackerai.feature.wallet.data.mapper.toWalletResponseDto
import com.example.moneytrackerai.feature.wallet.data.remote.WalletRemoteDataSource
import com.example.moneytrackerai.feature.wallet.data.remote.dto.CreateWalletRequestDto
import com.example.moneytrackerai.feature.wallet.data.remote.dto.UpdateWalletRequestDto
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.repository.WalletRepository
import java.math.BigDecimal
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val remoteDataSource: WalletRemoteDataSource,
) : WalletRepository {

    override suspend fun getWallets(page: Int, limit: Int): AppResult<List<Wallet>> {
        return when (val result = remoteDataSource.getWallets(page = page, limit = limit)) {
            is AppResult.Success -> AppResult.Success(
                result.data.toWalletListResponseDto().wallets.map { it.toDomain() }
            )

            is AppResult.Error -> result
        }
    }

    override suspend fun getWallet(id: String): AppResult<Wallet> {
        return when (val result = remoteDataSource.getWallet(id = id)) {
            is AppResult.Success -> AppResult.Success(result.data.toWalletResponseDto().toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun createWallet(
        name: String,
        type: WalletType,
        icon: String,
        description: String?,
        balance: BigDecimal,
        color: String,
        currencyCode: String,
        isDefault: Boolean,
        isExcludedFromReport: Boolean,
    ): AppResult<Wallet> {
        val request = CreateWalletRequestDto(
            name = name.trim(),
            type = type.key,
            icon = icon,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            balance = balance,
            currencyCode = currencyCode,
            color = color,
            isDefault = isDefault,
            isExcludedFromReport = isExcludedFromReport,
        )

        return when (val result = remoteDataSource.createWallet(request)) {
            is AppResult.Success -> AppResult.Success(result.data.toWalletResponseDto().toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun updateWallet(
        id: String,
        name: String?,
        type: WalletType?,
        icon: String?,
        description: String?,
        balance: BigDecimal?,
        color: String?,
        currencyCode: String?,
        isDefault: Boolean?,
        isExcludedFromReport: Boolean?,
    ): AppResult<Wallet> {
        val request = UpdateWalletRequestDto(
            name = name?.trim()?.takeIf { it.isNotEmpty() },
            type = type?.key,
            icon = icon,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            balance = balance,
            currencyCode = currencyCode,
            color = color,
            isDefault = isDefault,
            isExcludedFromReport = isExcludedFromReport,
        )

        return when (val result = remoteDataSource.updateWallet(id = id, request = request)) {
            is AppResult.Success -> AppResult.Success(result.data.toWalletResponseDto().toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun deleteWallet(id: String): AppResult<Unit> {
        return when (val result = remoteDataSource.deleteWallet(id = id)) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Error -> result
        }
    }
}
