package com.example.moneytrackerai.feature.budget_report.data.repository

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import com.example.moneytrackerai.feature.budget_report.data.mapper.toBudgetResponseDto
import com.example.moneytrackerai.feature.budget_report.data.mapper.toBudgetSummaryResponseDto
import com.example.moneytrackerai.feature.budget_report.data.mapper.toBudgetsListResponseDto
import com.example.moneytrackerai.feature.budget_report.data.mapper.toDomain
import com.example.moneytrackerai.feature.budget_report.data.remote.BudgetRemoteDataSource
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.CreateBudgetRequestDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.UpdateBudgetRequestDto
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetCategory
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.model.CategoryBudget
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import java.math.BigDecimal
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val remoteDataSource: BudgetRemoteDataSource,
    private val categoryRepository: CategoryRepository,
) : BudgetRepository {

    override suspend fun getBudgetSummary(
        period: String,
        startDate: String,
        endDate: String,
        includeCategoryBudgets: Boolean,
    ): AppResult<BudgetSummary> {
        return when (
            val result = remoteDataSource.getBudgetSummary(
                period = period,
                startDate = startDate,
                endDate = endDate,
                includeCategoryBudgets = includeCategoryBudgets,
            )
        ) {
            is AppResult.Success -> {
                val localizedCategoryNames = localizedCategoryNamesById()
                AppResult.Success(
                    result.data.toBudgetSummaryResponseDto()
                        .toDomain()
                        .withLocalizedCategoryNames(localizedCategoryNames),
                )
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getBudgets(): AppResult<List<Budget>> {
        return when (val result = remoteDataSource.getBudgets()) {
            is AppResult.Success -> {
                val localizedCategoryNames = localizedCategoryNamesById()
                AppResult.Success(
                    result.data.toBudgetsListResponseDto().budgets
                        .map { it.toDomain().withLocalizedCategoryName(localizedCategoryNames) },
                )
            }
            is AppResult.Error -> result
        }
    }

    override suspend fun getBudget(id: String): AppResult<Budget> {
        return when (val result = remoteDataSource.getBudget(id)) {
            is AppResult.Success -> AppResult.Success(
                result.data.toBudgetResponseDto()
                    .toDomain()
                    .withLocalizedCategoryName(localizedCategoryNamesById()),
            )
            is AppResult.Error -> result
        }
    }

    override suspend fun createBudget(
        name: String,
        amount: BigDecimal,
        currencyCode: String,
        period: String,
        startDate: String,
        endDate: String,
        categoryId: String?,
    ): AppResult<Budget> {
        val request = CreateBudgetRequestDto(
            name = name.trim(),
            amount = amount,
            currencyCode = currencyCode,
            period = period,
            startDate = startDate,
            endDate = endDate,
            categoryId = categoryId,
        )
        return when (val result = remoteDataSource.createBudget(request)) {
            is AppResult.Success -> AppResult.Success(
                result.data.toBudgetResponseDto()
                    .toDomain()
                    .withLocalizedCategoryName(localizedCategoryNamesById()),
            )
            is AppResult.Error -> result
        }
    }

    override suspend fun updateBudget(
        id: String,
        name: String?,
        amount: BigDecimal?,
        currencyCode: String?,
        period: String?,
        startDate: String?,
        endDate: String?,
        categoryId: String?,
    ): AppResult<Budget> {
        val request = UpdateBudgetRequestDto(
            name = name?.trim()?.takeIf { it.isNotEmpty() },
            amount = amount,
            currencyCode = currencyCode,
            period = period,
            startDate = startDate,
            endDate = endDate,
            categoryId = categoryId,
        )
        return when (val result = remoteDataSource.updateBudget(id = id, request = request)) {
            is AppResult.Success -> AppResult.Success(
                result.data.toBudgetResponseDto()
                    .toDomain()
                    .withLocalizedCategoryName(localizedCategoryNamesById()),
            )
            is AppResult.Error -> result
        }
    }

    override suspend fun deleteBudget(id: String): AppResult<Unit> {
        return when (val result = remoteDataSource.deleteBudget(id)) {
            is AppResult.Success -> AppResult.Success(Unit)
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

    private fun BudgetSummary.withLocalizedCategoryNames(
        localizedCategoryNames: Map<String, String>,
    ): BudgetSummary {
        if (localizedCategoryNames.isEmpty()) return this
        return copy(
            categoryBudgets = categoryBudgets.map { it.withLocalizedCategoryName(localizedCategoryNames) },
            exceededBudgets = exceededBudgets.map { it.withLocalizedCategoryName(localizedCategoryNames) },
        )
    }

    private fun Budget.withLocalizedCategoryName(
        localizedCategoryNames: Map<String, String>,
    ): Budget {
        if (localizedCategoryNames.isEmpty()) return this
        val localizedName = categoryId?.let(localizedCategoryNames::get)
            ?: category?.id?.let(localizedCategoryNames::get)
        return copy(category = category?.withDisplayName(localizedName))
    }

    private fun CategoryBudget.withLocalizedCategoryName(
        localizedCategoryNames: Map<String, String>,
    ): CategoryBudget {
        if (localizedCategoryNames.isEmpty()) return this
        val localizedName = category?.id?.let(localizedCategoryNames::get)
        return copy(
            displayName = localizedName ?: displayName,
            category = category?.withDisplayName(localizedName),
        )
    }

    private fun BudgetCategory.withDisplayName(displayName: String?): BudgetCategory {
        return if (displayName.isNullOrBlank()) this else copy(displayName = displayName)
    }

    private fun List<Category>.flattenCategories(): List<Category> {
        return flatMap { category -> listOf(category) + category.children.flattenCategories() }
    }
}
