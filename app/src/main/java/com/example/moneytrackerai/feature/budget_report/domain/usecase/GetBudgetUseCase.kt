package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import javax.inject.Inject

class GetBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
) {
    suspend operator fun invoke(id: String) = budgetRepository.getBudget(id)
}
