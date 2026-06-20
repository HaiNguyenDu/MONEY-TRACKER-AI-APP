package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.model.CategoryBudget
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import javax.inject.Inject

class GetBudgetSummaryUseCase @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val reportsRepository: ReportsRepository,
) {
    suspend operator fun invoke(
        budgetPeriod: BudgetPeriod,
        includeCategoryBudgets: Boolean = true,
    ): AppResult<BudgetSummary> {
        val startDate = budgetPeriod.startDateIso()
        val endDate = budgetPeriod.endDateIso()
        val summaryResult = budgetRepository.getBudgetSummary(
            period = "monthly",
            startDate = startDate,
            endDate = endDate,
            includeCategoryBudgets = includeCategoryBudgets,
        )
        if (summaryResult !is AppResult.Success || !includeCategoryBudgets) {
            return summaryResult
        }

        val summary = summaryResult.data
        if (summary.categoryBudgets.isEmpty()) return summaryResult

        val categoriesResult = categoryRepository.getCategories(
            type = CategoryType.Expense,
            includeChildren = true,
        )
        if (categoriesResult !is AppResult.Success) return summaryResult

        val systemCategoriesById = categoriesResult.data
            .flattenCategories()
            .filter { it.isSystem }
            .associateBy { it.id }
        val equivalentIdsByCategoryId = systemCategoriesById.values
            .groupBy { it.name.toStableCategoryKey() }
            .filterKeys { it.isNotEmpty() }
            .filterValues { equivalentCategories -> equivalentCategories.size > 1 }
            .values
            .flatMap { equivalentCategories ->
                val ids = equivalentCategories.mapTo(linkedSetOf()) { it.id }
                ids.map { categoryId -> categoryId to ids }
            }
            .toMap()

        val hasAffectedBudget = summary.categoryBudgets.any { budget ->
            budget.category?.id?.let(equivalentIdsByCategoryId::containsKey) == true
        }
        if (!hasAffectedBudget) return summaryResult

        val currencyCode = summary.totalBudget?.currencyCode
            ?: summary.categoryBudgets.firstOrNull()?.currencyCode
            ?: "VND"
        val categoryReportsResult = reportsRepository.getByCategory(
            startDate = startDate,
            endDate = endDate,
            type = ExpenseType,
            limit = ReportCategoryLimit,
            currencyCode = currencyCode,
            includeExcludedFromReport = false,
        )
        if (categoryReportsResult !is AppResult.Success) return summaryResult

        return AppResult.Success(
            summary.reconcileEquivalentSystemCategories(
                reports = categoryReportsResult.data,
                equivalentIdsByCategoryId = equivalentIdsByCategoryId,
            ),
        )
    }

    private fun BudgetSummary.reconcileEquivalentSystemCategories(
        reports: List<ReportCategorySummary>,
        equivalentIdsByCategoryId: Map<String, Set<String>>,
    ): BudgetSummary {
        val reportsById = reports.mapNotNull { report ->
            report.id?.let { categoryId -> categoryId to report }
        }.toMap()
        val previousWarningCount = categoryBudgets.count { it.isWarning() }
        val reconciledBudgets = categoryBudgets.map { budget ->
            val categoryId = budget.category?.id ?: return@map budget
            val equivalentIds = equivalentIdsByCategoryId[categoryId] ?: return@map budget
            val matchingReports = equivalentIds.mapNotNull(reportsById::get)
                .filter { report -> report.currencyCode.equals(budget.currencyCode, ignoreCase = true) }
            if (matchingReports.isEmpty()) {
                budget
            } else {
                budget.withSpentAmount(
                    matchingReports.fold(BigDecimal.ZERO) { total, report -> total + report.amount },
                )
            }
        }
        val newWarningCount = reconciledBudgets.count { it.isWarning() }
        val nonCategoryWarningCount = (warningCount - previousWarningCount).coerceAtLeast(0)
        return copy(
            categoryBudgets = reconciledBudgets,
            exceededBudgets = reconciledBudgets.filter { it.isExceeded },
            warningCount = nonCategoryWarningCount + newWarningCount,
        )
    }

    private fun CategoryBudget.withSpentAmount(spent: BigDecimal): CategoryBudget {
        val safeSpent = spent.max(BigDecimal.ZERO)
        val remaining = (budgetAmount - safeSpent).max(BigDecimal.ZERO)
        val exceeded = (safeSpent - budgetAmount).max(BigDecimal.ZERO)
        val progress = if (budgetAmount > BigDecimal.ZERO) {
            safeSpent
                .multiply(OneHundred)
                .divide(budgetAmount, ProgressScale, RoundingMode.HALF_UP)
                .toDouble()
        } else {
            0.0
        }
        return copy(
            spentAmount = safeSpent,
            remainingAmount = remaining,
            exceededAmount = exceeded,
            progressPercent = progress,
            isExceeded = safeSpent > budgetAmount,
        )
    }

    private fun CategoryBudget.isWarning(): Boolean = isExceeded || progressPercent >= WarningPercent

    private fun List<Category>.flattenCategories(): List<Category> {
        return flatMap { category -> listOf(category) + category.children.flattenCategories() }
    }

    private fun String.toStableCategoryKey(): String {
        return trim().lowercase(Locale.US).replace(WhitespaceRegex, " ")
    }

    private companion object {
        const val ExpenseType = "expense"
        const val ReportCategoryLimit = 100
        const val ProgressScale = 2
        const val WarningPercent = 80.0
        val OneHundred: BigDecimal = BigDecimal("100")
        val WhitespaceRegex = Regex("\\s+")
    }
}
