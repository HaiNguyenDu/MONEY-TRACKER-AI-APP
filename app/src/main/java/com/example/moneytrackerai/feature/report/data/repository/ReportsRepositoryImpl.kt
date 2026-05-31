package com.example.moneytrackerai.feature.report.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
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
    private val categoryRepository: CategoryRepository,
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
            is AppResult.Success -> {
                val localizedCategoryNames = localizedCategoryNamesById()
                AppResult.Success(
                    result.data.toReportOverviewResponseDto()
                        .toDomain()
                        .withLocalizedCategoryNames(localizedCategoryNames),
                )
            }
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
            is AppResult.Success -> {
                val localizedCategoryNames = localizedCategoryNamesById()
                AppResult.Success(
                    result.data.toReportCategoryListDto()
                        .map { it.toDomain().withLocalizedCategoryName(localizedCategoryNames) },
                )
            }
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
            is AppResult.Success -> {
                val localizedCategoryNames = localizedCategoryNamesById()
                AppResult.Success(
                    result.data.toReportBudgetProgressResponseDto()
                        .toDomain()
                        .withLocalizedCategoryNames(localizedCategoryNames),
                )
            }
            is AppResult.Error -> result
        }
    }

    private suspend fun localizedCategoryNamesById(): Map<String, String> {
        return when (val result = categoryRepository.getCategories(includeChildren = true)) {
            is AppResult.Success -> result.data.flattenCategories()
                .associate { category -> category.id to category.displayName }
            is AppResult.Error -> emptyMap()
        }
    }

    private fun ReportOverview.withLocalizedCategoryNames(
        localizedCategoryNames: Map<String, String>,
    ): ReportOverview {
        if (localizedCategoryNames.isEmpty()) return this
        return copy(
            topExpenseCategory = topExpenseCategory?.withLocalizedCategoryName(localizedCategoryNames),
        )
    }

    private fun ReportCategorySummary.withLocalizedCategoryName(
        localizedCategoryNames: Map<String, String>,
    ): ReportCategorySummary {
        if (localizedCategoryNames.isEmpty()) return this
        return copy(name = id?.let(localizedCategoryNames::get) ?: name)
    }

    private fun ReportBudgetProgress.withLocalizedCategoryNames(
        localizedCategoryNames: Map<String, String>,
    ): ReportBudgetProgress {
        if (localizedCategoryNames.isEmpty()) return this
        return copy(
            categoryBudgets = categoryBudgets.map { budget ->
                budget.copy(
                    categoryName = budget.categoryId?.let(localizedCategoryNames::get)
                        ?: budget.categoryName,
                )
            },
        )
    }

    private fun List<Category>.flattenCategories(): List<Category> {
        return flatMap { category -> listOf(category) + category.children.flattenCategories() }
    }
}
