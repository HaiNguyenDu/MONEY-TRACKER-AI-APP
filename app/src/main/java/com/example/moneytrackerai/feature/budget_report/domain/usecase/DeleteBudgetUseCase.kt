package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitBudgetMutation
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import javax.inject.Inject

class DeleteBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(id: String): AppResult<Unit> {
        val result = budgetRepository.deleteBudget(id)
        if (result is AppResult.Success) {
            appDataChangeBus.emitBudgetMutation(id)
        }
        return result
    }
}
