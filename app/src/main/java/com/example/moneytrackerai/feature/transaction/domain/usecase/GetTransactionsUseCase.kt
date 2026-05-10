package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPage
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPeriod
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class GetTransactionsUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    suspend operator fun invoke(
        period: TransactionPeriod,
        type: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        search: String? = null,
        sortBy: String? = null,
        sortOrder: String? = null,
        page: Int = 1,
        limit: Int = 50,
    ): AppResult<List<Transaction>> {
        return repository.getTransactions(
            startDate = period.startDateIso(),
            endDate = period.endDateIso(),
            type = type,
            walletId = walletId,
            categoryId = categoryId,
            search = search,
            sortBy = sortBy,
            sortOrder = sortOrder,
            page = page,
            limit = limit,
        )
    }

    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        type: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        search: String? = null,
        sortBy: String? = null,
        sortOrder: String? = null,
        page: Int = 1,
        limit: Int = 50,
    ): AppResult<List<Transaction>> {
        return repository.getTransactions(
            startDate = startDate,
            endDate = endDate,
            type = type,
            walletId = walletId,
            categoryId = categoryId,
            search = search,
            sortBy = sortBy,
            sortOrder = sortOrder,
            page = page,
            limit = limit,
        )
    }

    suspend fun page(
        period: TransactionPeriod,
        type: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        search: String? = null,
        sortBy: String? = null,
        sortOrder: String? = null,
        page: Int = 1,
        limit: Int = 30,
    ): AppResult<TransactionPage> {
        return repository.getTransactionPage(
            startDate = period.startDateIso(),
            endDate = period.endDateIso(),
            type = type,
            walletId = walletId,
            categoryId = categoryId,
            search = search,
            sortBy = sortBy,
            sortOrder = sortOrder,
            page = page,
            limit = limit,
        )
    }

    suspend fun page(
        startDate: String,
        endDate: String,
        type: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        search: String? = null,
        sortBy: String? = null,
        sortOrder: String? = null,
        page: Int = 1,
        limit: Int = 30,
    ): AppResult<TransactionPage> {
        return repository.getTransactionPage(
            startDate = startDate,
            endDate = endDate,
            type = type,
            walletId = walletId,
            categoryId = categoryId,
            search = search,
            sortBy = sortBy,
            sortOrder = sortOrder,
            page = page,
            limit = limit,
        )
    }
}
