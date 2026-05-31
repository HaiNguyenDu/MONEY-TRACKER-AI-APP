package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitTransactionMutation
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import javax.inject.Inject

class UpdateTransactionUseCase @Inject constructor(
    private val repository: TransactionRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(draft: UpdateTransactionDraft): AppResult<Transaction> {
        val result = repository.updateTransaction(draft)
        if (result is AppResult.Success) {
            appDataChangeBus.emitTransactionMutation(
                transactionId = result.data.id,
                walletId = result.data.walletId,
            )
        }
        return result
    }
}
