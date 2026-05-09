package com.example.moneytrackerai.feature.report.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview

interface ReportsRepository {
    suspend fun getOverview(
        startDate: String,
        endDate: String,
    ): AppResult<ReportOverview>

    suspend fun getByCategory(
        startDate: String,
        endDate: String,
        type: String?,
        limit: Int,
    ): AppResult<List<ReportCategorySummary>>

    suspend fun getBudgetProgress(
        startDate: String,
        endDate: String,
        period: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<ReportBudgetProgress>
}
