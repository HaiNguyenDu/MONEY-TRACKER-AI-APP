package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitTransactionMutation
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class DeleteTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(transactionId: String): AppResult<Unit> {
        val result = repository.deleteTransaction(transactionId)
        if (result is AppResult.Success) {
            appDataChangeBus.emitTransactionMutation(transactionId = transactionId)
        }
        return result
    }
}
