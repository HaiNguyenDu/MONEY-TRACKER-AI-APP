package com.example.moneytrackerai.feature.transaction.presentation.add

sealed interface TransactionFormMode {
    data object Create : TransactionFormMode
    data class Edit(val transactionId: String) : TransactionFormMode
    data class DraftEdit(val draftId: String) : TransactionFormMode
}
