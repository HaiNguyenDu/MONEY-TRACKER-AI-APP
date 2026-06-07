package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitBudgetMutation
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import java.math.BigDecimal
import javax.inject.Inject

class CreateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(
        name: String,
        amount: BigDecimal,
        currencyCode: String,
        period: String,
        startDate: String,
        endDate: String,
        categoryId: String?,
    ): AppResult<Budget> {
        val result = budgetRepository.createBudget(
            name = name,
            amount = amount,
            currencyCode = currencyCode,
            period = period,
            startDate = startDate,
            endDate = endDate,
            categoryId = categoryId,
        )
        if (result is AppResult.Success) {
            appDataChangeBus.emitBudgetMutation(result.data.id)
        }
        return result
    }
}
