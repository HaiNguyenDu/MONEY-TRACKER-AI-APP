package com.example.moneytrackerai.feature.report.domain.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportDatePoint
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.model.ReportWalletSummary

interface ReportsRepository {
    suspend fun getOverview(
        startDate: String,
        endDate: String,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
    ): AppResult<ReportOverview>

    suspend fun getByCategory(
        startDate: String,
        endDate: String,
        type: String?,
        limit: Int,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
        sortOrder: String = "desc",
    ): AppResult<List<ReportCategorySummary>>

    suspend fun getByWallet(
        startDate: String,
        endDate: String,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
        type: String? = "all",
        includeHiddenWallets: Boolean = false,
    ): AppResult<List<ReportWalletSummary>>

    suspend fun getByDate(
        startDate: String,
        endDate: String,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
        groupBy: String = "day",
    ): AppResult<List<ReportDatePoint>>

    suspend fun getBudgetProgress(
        startDate: String,
        endDate: String,
        period: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<ReportBudgetProgress>
}
