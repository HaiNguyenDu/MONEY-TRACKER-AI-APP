package com.example.moneytrackerai.feature.transaction.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.data.mapper.toDomain
import com.example.moneytrackerai.feature.transaction.data.mapper.toRequestDto
import com.example.moneytrackerai.feature.transaction.data.mapper.toTransactionDtoOrNull
import com.example.moneytrackerai.feature.transaction.data.mapper.toTransactionList
import com.example.moneytrackerai.feature.transaction.data.mapper.toTransactionPage
import com.example.moneytrackerai.feature.transaction.data.remote.TransactionRemoteDataSource
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPage
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val remoteDataSource: TransactionRemoteDataSource,
) : TransactionRepository {
    override suspend fun createTransaction(draft: CreateTransactionDraft): AppResult<Transaction> {
        return when (val result = remoteDataSource.createTransaction(draft.toRequestDto())) {
            is AppResult.Success -> {
                val transaction = result.data.toTransactionDtoOrNull()?.toDomain()
                    ?: Transaction(
                        id = "",
                        title = draft.title.orEmpty(),
                        description = draft.description,
                        note = draft.note,
                        amount = draft.amount,
                        currencyCode = draft.currencyCode,
                        type = draft.type,
                        categoryId = draft.categoryId,
                        categoryName = null,
                        categoryIcon = null,
                        walletId = draft.walletId,
                        walletName = null,
                        walletType = null,
                        occurredAt = draft.date,
                        createdAt = null,
                        updatedAt = null,
                        imageUrls = draft.imageUrls,
                        items = emptyList(),
                        hasLocation = draft.locationId != null || draft.placeId != null,
                        hasAttachment = draft.imageUrls.isNotEmpty(),
                        isExcludedFromReport = draft.isExcludedFromReport,
                        isAiDetection = draft.isAiDetection,
                    )
                AppResult.Success(transaction)
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun updateTransaction(draft: UpdateTransactionDraft): AppResult<Transaction> {
        return when (
            val result = remoteDataSource.updateTransaction(
                id = draft.transactionId,
                request = draft.toRequestDto(),
            )
        ) {
            is AppResult.Success -> {
                val transaction = result.data.toTransactionDtoOrNull()?.toDomain()
                    ?: Transaction(
                        id = draft.transactionId,
                        title = draft.title.orEmpty(),
                        description = draft.description,
                        note = draft.note,
                        amount = draft.amount,
                        currencyCode = draft.currencyCode,
                        type = draft.type,
                        categoryId = draft.categoryId,
                        categoryName = null,
                        categoryIcon = null,
                        walletId = draft.walletId,
                        walletName = null,
                        walletType = null,
                        occurredAt = draft.date,
                        createdAt = null,
                        updatedAt = null,
                        imageUrls = draft.imageUrls,
                        items = emptyList(),
                        hasLocation = draft.locationId != null || draft.placeId != null,
                        hasAttachment = draft.imageUrls.isNotEmpty(),
                        isExcludedFromReport = draft.isExcludedFromReport,
                        isAiDetection = draft.isAiDetection,
                    )
                AppResult.Success(transaction)
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getTransaction(id: String): AppResult<Transaction> {
        return when (val result = remoteDataSource.getTransaction(id)) {
            is AppResult.Success -> {
                val transaction = result.data.toTransactionDtoOrNull()?.toDomain()
                if (transaction != null && transaction.id.isNotBlank()) {
                    AppResult.Success(transaction)
                } else {
                    AppResult.Error(com.example.moneytrackerai.core.common.result.AppError.NotFound())
                }
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun deleteTransaction(id: String): AppResult<Unit> {
        return when (val result = remoteDataSource.deleteTransaction(id)) {
            is AppResult.Success -> AppResult.Success(Unit)
            is AppResult.Error -> result
        }
    }

    override suspend fun getTransactions(
        startDate: String,
        endDate: String,
        type: String?,
        walletId: String?,
        categoryId: String?,
        search: String?,
        sortBy: String?,
        sortOrder: String?,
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
                search = search,
                sortBy = sortBy,
                sortOrder = sortOrder,
                page = page,
                limit = limit,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toTransactionList().map { it.toDomain() })
            is AppResult.Error -> result
        }
    }

    override suspend fun getTransactionPage(
        startDate: String,
        endDate: String,
        type: String?,
        walletId: String?,
        categoryId: String?,
        search: String?,
        sortBy: String?,
        sortOrder: String?,
        page: Int,
        limit: Int,
    ): AppResult<TransactionPage> {
        return when (
            val result = remoteDataSource.getTransactions(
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
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toTransactionPage())
            is AppResult.Error -> result
        }
    }
}
