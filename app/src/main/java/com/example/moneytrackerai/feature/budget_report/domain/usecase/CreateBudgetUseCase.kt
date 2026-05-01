package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import java.math.BigDecimal
import javax.inject.Inject

class CreateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(
        name: String,
        amount: BigDecimal,
        currencyCode: String,
        period: String,
        startDate: String,
        endDate: String,
        categoryId: String?,
    ) = budgetRepository.createBudget(
        name = name,
        amount = amount,
        currencyCode = currencyCode,
        period = period,
        startDate = startDate,
        endDate = endDate,
        categoryId = categoryId,
    )
}
