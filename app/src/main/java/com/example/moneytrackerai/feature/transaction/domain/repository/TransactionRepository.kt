package com.example.moneytrackerai.feature.transaction.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction

interface TransactionRepository {
    suspend fun getTransactions(
        startDate: String,
        endDate: String,
        type: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        page: Int = 1,
        limit: Int = 50,
    ): AppResult<List<Transaction>>
}
