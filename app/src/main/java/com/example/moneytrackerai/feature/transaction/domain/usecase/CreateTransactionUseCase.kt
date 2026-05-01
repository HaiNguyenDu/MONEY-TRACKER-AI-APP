package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    suspend operator fun invoke(draft: CreateTransactionDraft): AppResult<Transaction> {
        return repository.createTransaction(draft)
    }
}
