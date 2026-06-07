package com.example.moneytrackerai.feature.transaction.domain.usecase

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.feature.transaction.domain.model.CreateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPage
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.model.UpdateTransactionDraft
import com.example.moneytrackerai.feature.transaction.domain.repository.TransactionRepository
import java.math.BigDecimal
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Test

class CreateTransactionUseCaseTest {

    @Test
    fun `success emits transaction wallet report and dashboard invalidation`() = runBlocking {
        val bus = AppDataChangeBus()
        val transaction = transaction()
        val useCase = CreateTransactionUseCase(
            repository = FakeTransactionRepository(AppResult.Success(transaction)),
            appDataChangeBus = bus,
        )
        val received = async { bus.events.take(4).toList() }
        yield()

        val result = useCase(createDraft())

        assertEquals(AppResult.Success(transaction), result)
        assertEquals(
            listOf(
                AppDataChangeEvent.TransactionChanged(transaction.id),
                AppDataChangeEvent.WalletChanged(transaction.walletId),
                AppDataChangeEvent.ReportsInvalidated,
                AppDataChangeEvent.DashboardInvalidated,
            ),
            received.await(),
        )
    }

    @Test
    fun `failure emits nothing`() = runBlocking {
        val bus = AppDataChangeBus()
        val useCase = CreateTransactionUseCase(
            repository = FakeTransactionRepository(AppResult.Error(AppError.Network)),
            appDataChangeBus = bus,
        )

        val result = useCase(createDraft())

        assertEquals(AppResult.Error(AppError.Network), result)
        val received = mutableListOf<AppDataChangeEvent>()
        assertEquals(true, bus.events.replayCache.isEmpty())
        assertEquals(emptyList<AppDataChangeEvent>(), received)
    }

    private class FakeTransactionRepository(
        private val createResult: AppResult<Transaction>,
    ) : TransactionRepository {
        override suspend fun createTransaction(draft: CreateTransactionDraft): AppResult<Transaction> = createResult
        override suspend fun updateTransaction(draft: UpdateTransactionDraft): AppResult<Transaction> = error("unused")
        override suspend fun getTransaction(id: String): AppResult<Transaction> = error("unused")
        override suspend fun deleteTransaction(id: String): AppResult<Unit> = error("unused")
        override suspend fun getTransactions(
            startDate: String,
            endDate: String,
            type: String?,
            walletId: String?,
            categoryId: String?,
            search: String?,
            sortBy: String?,
            sortOrder: String?,
            page: Int,
            limit: Int,
        ): AppResult<List<Transaction>> = error("unused")

        override suspend fun getTransactionPage(
            startDate: String,
            endDate: String,
            type: String?,
            walletId: String?,
            categoryId: String?,
            search: String?,
            sortBy: String?,
            sortOrder: String?,
            page: Int,
            limit: Int,
        ): AppResult<TransactionPage> = error("unused")
    }
}

private fun createDraft(): CreateTransactionDraft {
    return CreateTransactionDraft(
        title = "Coffee",
        description = null,
        type = TransactionType.Expense,
        amount = BigDecimal("50000"),
        currencyCode = "VND",
        date = "2026-05-31T00:00:00.000Z",
        note = null,
        imageUrls = emptyList(),
        isAiDetection = false,
        isExcludedFromReport = false,
        exchangeRate = null,
        rawAmount = null,
        rawCurrencyCode = null,
        walletId = "wallet-1",
        categoryId = "category-1",
        locationId = null,
        placeId = null,
        location = null,
        items = emptyList(),
    )
}

private fun transaction(): Transaction {
    return Transaction(
        id = "transaction-1",
        title = "Coffee",
        description = null,
        note = null,
        amount = BigDecimal("50000"),
        currencyCode = "VND",
        type = TransactionType.Expense,
        categoryId = "category-1",
        categoryName = "Coffee",
        categoryIcon = null,
        walletId = "wallet-1",
        walletName = "Cash",
        walletType = "cash",
        occurredAt = "2026-05-31T00:00:00.000Z",
        createdAt = null,
        updatedAt = null,
        imageUrls = emptyList(),
        items = emptyList(),
        locationId = null,
        placeId = null,
        location = null,
        hasLocation = false,
        hasAttachment = false,
        isExcludedFromReport = false,
        isAiDetection = false,
    )
}
