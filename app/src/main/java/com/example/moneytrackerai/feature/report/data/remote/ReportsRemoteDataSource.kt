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
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getOverview(
            startDate = startDate,
            endDate = endDate,
            period = period,
            walletId = walletId,
            categoryId = categoryId,
            currencyCode = currencyCode,
            includeExcludedFromReport = includeExcludedFromReport,
        )
    }

    suspend fun getByCategory(
        startDate: String,
        endDate: String,
        type: String?,
        limit: Int,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
        sortOrder: String,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getByCategory(
            startDate = startDate,
            endDate = endDate,
            period = period,
            walletId = walletId,
            categoryId = categoryId,
            currencyCode = currencyCode,
            includeExcludedFromReport = includeExcludedFromReport,
            type = type,
            limit = limit,
            sortOrder = sortOrder,
        )
    }

    suspend fun getByWallet(
        startDate: String,
        endDate: String,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
        type: String?,
        includeHiddenWallets: Boolean,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getByWallet(
            startDate = startDate,
            endDate = endDate,
            period = period,
            walletId = walletId,
            categoryId = categoryId,
            currencyCode = currencyCode,
            includeExcludedFromReport = includeExcludedFromReport,
            type = type,
            includeHiddenWallets = includeHiddenWallets,
        )
    }

    suspend fun getByDate(
        startDate: String,
        endDate: String,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
        groupBy: String,
    ): AppResult<JsonElement> = safeApiCall {
        reportsApi.getByDate(
            startDate = startDate,
            endDate = endDate,
            period = period,
            walletId = walletId,
            categoryId = categoryId,
            currencyCode = currencyCode,
            includeExcludedFromReport = includeExcludedFromReport,
            groupBy = groupBy,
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
