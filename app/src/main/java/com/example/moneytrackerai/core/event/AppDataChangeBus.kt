package com.example.moneytrackerai.core.event

import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface AppDataChangeEvent {
    data class TransactionChanged(val transactionId: String? = null) : AppDataChangeEvent
    data class BudgetChanged(val budgetId: String? = null) : AppDataChangeEvent
    data class WalletChanged(val walletId: String? = null) : AppDataChangeEvent
    data class CategoryChanged(val categoryId: String? = null) : AppDataChangeEvent

    data object ReportsInvalidated : AppDataChangeEvent
    data object DashboardInvalidated : AppDataChangeEvent
}

@Singleton
class AppDataChangeBus @Inject constructor() {
    private val _events = MutableSharedFlow<AppDataChangeEvent>(
        extraBufferCapacity = 64,
    )
    val events: SharedFlow<AppDataChangeEvent> = _events.asSharedFlow()

    suspend fun emit(event: AppDataChangeEvent) {
        _events.emit(event)
    }

    fun tryEmit(event: AppDataChangeEvent): Boolean {
        return _events.tryEmit(event)
    }
}

suspend fun AppDataChangeBus.emitTransactionMutation(
    transactionId: String? = null,
    walletId: String? = null,
) {
    emit(AppDataChangeEvent.TransactionChanged(transactionId))
    emit(AppDataChangeEvent.WalletChanged(walletId))
    emit(AppDataChangeEvent.ReportsInvalidated)
    emit(AppDataChangeEvent.DashboardInvalidated)
}

suspend fun AppDataChangeBus.emitBudgetMutation(
    budgetId: String? = null,
) {
    emit(AppDataChangeEvent.BudgetChanged(budgetId))
    emit(AppDataChangeEvent.ReportsInvalidated)
    emit(AppDataChangeEvent.DashboardInvalidated)
}

suspend fun AppDataChangeBus.emitWalletMutation(
    walletId: String? = null,
    reportsAffected: Boolean = true,
) {
    emit(AppDataChangeEvent.WalletChanged(walletId))
    emit(AppDataChangeEvent.DashboardInvalidated)
    if (reportsAffected) {
        emit(AppDataChangeEvent.ReportsInvalidated)
    }
}
