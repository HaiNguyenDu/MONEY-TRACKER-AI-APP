package com.example.moneytrackerai.feature.report.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.report.data.mapper.toDomain
import com.example.moneytrackerai.feature.report.data.mapper.toReportBudgetProgressResponseDto
import com.example.moneytrackerai.feature.report.data.mapper.toReportCategoryListDto
import com.example.moneytrackerai.feature.report.data.mapper.toReportDatePointListDto
import com.example.moneytrackerai.feature.report.data.mapper.toReportOverviewResponseDto
import com.example.moneytrackerai.feature.report.data.mapper.toReportWalletListDto
import com.example.moneytrackerai.feature.report.data.remote.ReportsRemoteDataSource
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportDatePoint
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.model.ReportWalletSummary
import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class ReportsRepositoryImpl @Inject constructor(
    private val remoteDataSource: ReportsRemoteDataSource,
) : ReportsRepository {
    override suspend fun getOverview(
        startDate: String,
        endDate: String,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
    ): AppResult<ReportOverview> {
        return when (
            val result = remoteDataSource.getOverview(
                startDate = startDate,
                endDate = endDate,
                period = period,
                walletId = walletId,
                categoryId = categoryId,
                currencyCode = currencyCode,
                includeExcludedFromReport = includeExcludedFromReport,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toReportOverviewResponseDto().toDomain())
            is AppResult.Error -> result
        }
    }

    override suspend fun getByCategory(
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
    ): AppResult<List<ReportCategorySummary>> {
        return when (
            val result = remoteDataSource.getByCategory(
                startDate = startDate,
                endDate = endDate,
                type = type,
                limit = limit,
                period = period,
                walletId = walletId,
                categoryId = categoryId,
                currencyCode = currencyCode,
                includeExcludedFromReport = includeExcludedFromReport,
                sortOrder = sortOrder,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toReportCategoryListDto().map { it.toDomain() })
            is AppResult.Error -> result
        }
    }

    override suspend fun getByWallet(
        startDate: String,
        endDate: String,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
        type: String?,
        includeHiddenWallets: Boolean,
    ): AppResult<List<ReportWalletSummary>> {
        return when (
            val result = remoteDataSource.getByWallet(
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
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toReportWalletListDto().map { it.toDomain() })
            is AppResult.Error -> result
        }
    }

    override suspend fun getByDate(
        startDate: String,
        endDate: String,
        period: String?,
        walletId: String?,
        categoryId: String?,
        currencyCode: String?,
        includeExcludedFromReport: Boolean,
        groupBy: String,
    ): AppResult<List<ReportDatePoint>> {
        return when (
            val result = remoteDataSource.getByDate(
                startDate = startDate,
                endDate = endDate,
                period = period,
                walletId = walletId,
                categoryId = categoryId,
                currencyCode = currencyCode,
                includeExcludedFromReport = includeExcludedFromReport,
                groupBy = groupBy,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toReportDatePointListDto().map { it.toDomain() })
            is AppResult.Error -> result
        }
    }

    override suspend fun getBudgetProgress(
        startDate: String,
        endDate: String,
        period: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<ReportBudgetProgress> {
        return when (
            val result = remoteDataSource.getBudgetProgress(
                startDate = startDate,
                endDate = endDate,
                period = period,
                includeCategoryBudgets = includeCategoryBudgets,
            )
        ) {
            is AppResult.Success -> AppResult.Success(result.data.toReportBudgetProgressResponseDto().toDomain())
            is AppResult.Error -> result
        }
    }
}
