package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    suspend operator fun invoke(draft: UpdateTransactionDraft): AppResult<Transaction> {
        return repository.updateTransaction(draft)
    }
}
