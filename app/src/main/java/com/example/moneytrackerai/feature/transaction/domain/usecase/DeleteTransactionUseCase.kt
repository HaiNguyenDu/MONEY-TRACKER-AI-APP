package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
) {
    suspend operator fun invoke(transactionId: String): AppResult<Unit> {
        return repository.deleteTransaction(transactionId)
    }
}
