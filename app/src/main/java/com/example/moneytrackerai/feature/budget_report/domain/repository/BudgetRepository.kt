package com.example.moneytrackerai.feature.budget_report.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import java.math.BigDecimal

interface BudgetRepository {
    suspend fun getBudgetSummary(
        period: String,
        startDate: String,
        endDate: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<BudgetSummary>

    suspend fun getBudgets(): AppResult<List<Budget>>

    suspend fun getBudget(id: String): AppResult<Budget>

    suspend fun createBudget(
        name: String,
        amount: BigDecimal,
        currencyCode: String,
        period: String,
        startDate: String,
        endDate: String,
        categoryId: String?,
    ): AppResult<Budget>

    suspend fun updateBudget(
        id: String,
        name: String?,
        amount: BigDecimal?,
        currencyCode: String?,
        period: String?,
        startDate: String?,
        endDate: String?,
        categoryId: String?,
    ): AppResult<Budget>

    suspend fun deleteBudget(id: String): AppResult<Unit>
}
