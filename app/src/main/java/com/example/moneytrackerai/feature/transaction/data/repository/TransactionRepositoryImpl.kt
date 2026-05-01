package com.example.moneytrackerai.feature.transaction.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.data.mapper.toDomain
import com.example.moneytrackerai.feature.transaction.data.mapper.toTransactionList
import com.example.moneytrackerai.feature.transaction.data.remote.TransactionRemoteDataSource
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val remoteDataSource: TransactionRemoteDataSource,
) : TransactionRepository {
    override suspend fun getTransactions(
        startDate: String,
        endDate: String,
        type: String?,
        walletId: String?,
        categoryId: String?,
        page: Int,
        limit: Int,
    ): AppResult<List<Transaction>> {
        return when (
            val result = remoteDataSource.getTransactions(
                startDate = startDate,
                endDate = endDate,
                type = type,
                walletId = walletId,
                categoryId = categoryId,
                page = page,
                limit = limit,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toTransactionList().map { it.toDomain() })
            is AppResult.Error -> result
        }
    }
}
