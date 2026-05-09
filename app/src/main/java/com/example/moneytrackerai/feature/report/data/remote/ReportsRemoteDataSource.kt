package com.example.moneytrackerai.feature.report.data.remote

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.network.safeApiCall
import com.google.gson.JsonElement
import javax.inject.Inject

class ReportsRemoteDataSource @Inject constructor(
    private val reportsApi: ReportsApi,
) {
    suspend fun getOverview(
        startDate: String,
        endDate: String,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getOverview(startDate = startDate, endDate = endDate)
    }

    suspend fun getByCategory(
        startDate: String,
        endDate: String,
        type: String?,
        limit: Int,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getByCategory(
            startDate = startDate,
            endDate = endDate,
            type = type,
            limit = limit,
        )
    }

    suspend fun getBudgetProgress(
        startDate: String,
        endDate: String,
        period: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getBudgetProgress(
            startDate = startDate,
            endDate = endDate,
            period = period,
            includeCategoryBudgets = includeCategoryBudgets,
        )
    }
}
