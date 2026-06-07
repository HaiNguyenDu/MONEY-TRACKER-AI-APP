package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitTransactionMutation
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class CreateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(draft: CreateTransactionDraft): AppResult<Transaction> {
        val result = repository.createTransaction(draft)
        if (result is AppResult.Success) {
            appDataChangeBus.emitTransactionMutation(
                transactionId = result.data.id,
                walletId = result.data.walletId,
            )
        }
        return result
    }
}
