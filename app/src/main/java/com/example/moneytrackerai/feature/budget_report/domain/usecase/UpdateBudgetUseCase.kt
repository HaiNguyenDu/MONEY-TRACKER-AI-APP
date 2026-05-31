package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.emitBudgetMutation
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import java.math.BigDecimal
import javax.inject.Inject

class UpdateBudgetUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val appDataChangeBus: AppDataChangeBus,
) {
    suspend operator fun invoke(
        id: String,
        name: String? = null,
        amount: BigDecimal? = null,
        currencyCode: String? = null,
        period: String? = null,
        startDate: String? = null,
        endDate: String? = null,
        categoryId: String? = null,
    ): AppResult<Budget> {
        val result = budgetRepository.updateBudget(
            id = id,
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
