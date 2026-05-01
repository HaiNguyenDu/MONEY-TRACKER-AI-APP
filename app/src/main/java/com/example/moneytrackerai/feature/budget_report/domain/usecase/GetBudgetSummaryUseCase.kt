package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import javax.inject.Inject

class GetBudgetSummaryUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(
        budgetPeriod: BudgetPeriod,
        includeCategoryBudgets: Boolean = true,
    ) = budgetRepository.getBudgetSummary(
        period = "monthly",
        startDate = budgetPeriod.startDateIso(),
        endDate = budgetPeriod.endDateIso(),
        includeCategoryBudgets = includeCategoryBudgets,
    )
}
