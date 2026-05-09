package com.example.moneytrackerai.feature.budget_report.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.CreateBudgetRequestDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.UpdateBudgetRequestDto
import com.google.gson.JsonElement
import javax.inject.Inject

class BudgetRemoteDataSource @Inject constructor(
    private val budgetApi: BudgetApi,
) {
    suspend fun getBudgetSummary(
        period: String,
        startDate: String,
        endDate: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<JsonElement> {
        return safeApiCall {
            budgetApi.getBudgetSummary(
                period = period,
                startDate = startDate,
                endDate = endDate,
                includeCategoryBudgets = includeCategoryBudgets,
            )
        }
    }

    suspend fun getBudgets(): AppResult<JsonElement> {
        return safeApiCall { budgetApi.getBudgets() }
    }

    suspend fun getBudget(id: String): AppResult<JsonElement> {
        return safeApiCall { budgetApi.getBudget(id) }
    }

    suspend fun createBudget(request: CreateBudgetRequestDto): AppResult<JsonElement> {
        return safeApiCall { budgetApi.createBudget(request) }
    }

    suspend fun updateBudget(
        id: String,
        request: UpdateBudgetRequestDto,
    ): AppResult<JsonElement> {
        return safeApiCall { budgetApi.updateBudget(id = id, request = request) }
    }

    suspend fun deleteBudget(id: String): AppResult<JsonElement> {
        return safeApiCall { budgetApi.deleteBudget(id) }
    }
}
