package com.example.moneytrackerai.feature.transaction.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPage
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft

interface TransactionRepository {
    suspend fun createTransaction(draft: CreateTransactionDraft): AppResult<Transaction>

    suspend fun updateTransaction(draft: UpdateTransactionDraft): AppResult<Transaction>

    suspend fun getTransaction(id: String): AppResult<Transaction>

    suspend fun deleteTransaction(id: String): AppResult<Unit>

    suspend fun getTransactions(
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
    ): AppResult<List<Transaction>>

    suspend fun getTransactionPage(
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
    ): AppResult<TransactionPage>
}
