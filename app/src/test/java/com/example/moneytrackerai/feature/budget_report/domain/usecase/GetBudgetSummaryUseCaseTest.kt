package com.example.moneytrackerai.feature.budget_report.domain.usecase

import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetCategory
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.model.CategoryBudget
import com.example.moneytrackerai.feature.budget_report.domain.repository.BudgetRepository
import com.example.moneytrackerai.feature.category.domain.repository.CategoryRepository
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportDatePoint
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.model.ReportWalletSummary
import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import java.math.BigDecimal
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class GetBudgetSummaryUseCaseTest {

    @Test
    fun `merges spending from duplicate system category ids with the same stable name`() = runBlocking {
        val budgetCategoryId = "legacy-food"
        val transactionCategoryId = "current-food"
        val summary = budgetSummary(
            categoryBudget(
                categoryId = budgetCategoryId,
                budgetAmount = "5000000",
                spentAmount = "670000",
            ),
        )
        val useCase = GetBudgetSummaryUseCase(
            budgetRepository = FakeBudgetRepository(summary),
            categoryRepository = FakeCategoryRepository(
                listOf(
                    category(id = budgetCategoryId, name = "Food & Drinks"),
                    category(
                        id = "food-parent",
                        name = "Food & Living",
                        children = listOf(
                            category(
                                id = transactionCategoryId,
                                name = "Food & Drinks",
                                parentId = "food-parent",
                            ),
                        ),
                    ),
                ),
            ),
            reportsRepository = FakeReportsRepository(
                listOf(
                    report(categoryId = budgetCategoryId, amount = "670000"),
                    report(categoryId = transactionCategoryId, amount = "3210000"),
                ),
            ),
        )

        val result = useCase(BudgetPeriod(year = 2026, month = 6)) as AppResult.Success
        val reconciled = result.data.categoryBudgets.single()

        assertEquals(BigDecimal("3880000"), reconciled.spentAmount)
        assertEquals(BigDecimal("1120000"), reconciled.remainingAmount)
        assertEquals(BigDecimal.ZERO, reconciled.exceededAmount)
        assertEquals(77.6, reconciled.progressPercent, 0.001)
        assertFalse(reconciled.isExceeded)
    }

    @Test
    fun `does not merge user categories that happen to have the same name`() = runBlocking {
        val firstCategoryId = "user-food-1"
        val secondCategoryId = "user-food-2"
        val originalBudget = categoryBudget(
            categoryId = firstCategoryId,
            budgetAmount = "5000000",
            spentAmount = "670000",
        )
        val useCase = GetBudgetSummaryUseCase(
            budgetRepository = FakeBudgetRepository(budgetSummary(originalBudget)),
            categoryRepository = FakeCategoryRepository(
                listOf(
                    category(id = firstCategoryId, name = "Food", isSystem = false),
                    category(id = secondCategoryId, name = "Food", isSystem = false),
                ),
            ),
            reportsRepository = FakeReportsRepository(
                listOf(
                    report(categoryId = firstCategoryId, amount = "670000"),
                    report(categoryId = secondCategoryId, amount = "3210000"),
                ),
            ),
        )

        val result = useCase(BudgetPeriod(year = 2026, month = 6)) as AppResult.Success

        assertEquals(originalBudget, result.data.categoryBudgets.single())
    }

    private class FakeBudgetRepository(
        private val summary: BudgetSummary,
    ) : BudgetRepository {
        override suspend fun getBudgetSummary(
            period: String,
            startDate: String,
            endDate: String,
            includeCategoryBudgets: Boolean,
        ): AppResult<BudgetSummary> = AppResult.Success(summary)

        override suspend fun getBudgets(): AppResult<List<Budget>> = error("unused")
        override suspend fun getBudget(id: String): AppResult<Budget> = error("unused")
        override suspend fun createBudget(
            name: String,
            amount: BigDecimal,
            currencyCode: String,
            period: String,
            startDate: String,
            endDate: String,
            categoryId: String?,
        ): AppResult<Budget> = error("unused")

        override suspend fun updateBudget(
            id: String,
            name: String?,
            amount: BigDecimal?,
            currencyCode: String?,
            period: String?,
            startDate: String?,
            endDate: String?,
            categoryId: String?,
        ): AppResult<Budget> = error("unused")

        override suspend fun deleteBudget(id: String): AppResult<Unit> = error("unused")
    }

    private class FakeCategoryRepository(
        private val categories: List<Category>,
    ) : CategoryRepository {
        override suspend fun getCategories(
            type: CategoryType?,
            includeChildren: Boolean,
        ): AppResult<List<Category>> = AppResult.Success(categories)
    }

    private class FakeReportsRepository(
        private val categoryReports: List<ReportCategorySummary>,
    ) : ReportsRepository {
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
        ): AppResult<List<ReportCategorySummary>> = AppResult.Success(categoryReports)

        override suspend fun getOverview(
            startDate: String,
            endDate: String,
            period: String?,
            walletId: String?,
            categoryId: String?,
            currencyCode: String?,
            includeExcludedFromReport: Boolean,
        ): AppResult<ReportOverview> = error("unused")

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
        ): AppResult<List<ReportWalletSummary>> = error("unused")

        override suspend fun getByDate(
            startDate: String,
            endDate: String,
            period: String?,
            walletId: String?,
            categoryId: String?,
            currencyCode: String?,
            includeExcludedFromReport: Boolean,
            groupBy: String,
        ): AppResult<List<ReportDatePoint>> = error("unused")

        override suspend fun getBudgetProgress(
            startDate: String,
            endDate: String,
            period: String,
            includeCategoryBudgets: Boolean,
        ): AppResult<ReportBudgetProgress> = error("unused")
    }
}

private fun budgetSummary(categoryBudget: CategoryBudget): BudgetSummary {
    return BudgetSummary(
        totalBudget = null,
        categoryBudgets = listOf(categoryBudget),
        exceededBudgets = emptyList(),
        warningCount = 0,
    )
}

private fun categoryBudget(
    categoryId: String,
    budgetAmount: String,
    spentAmount: String,
): CategoryBudget {
    val budget = BigDecimal(budgetAmount)
    val spent = BigDecimal(spentAmount)
    return CategoryBudget(
        id = "budget-1",
        name = "Food budget",
        displayName = "Food budget",
        category = BudgetCategory(
            id = categoryId,
            name = "Food & Drinks",
            displayName = "Ăn uống",
            displayDescription = null,
            locale = "vi-VN",
            icon = "food",
            color = null,
            type = "expense",
            isSystem = true,
        ),
        budgetAmount = budget,
        spentAmount = spent,
        remainingAmount = budget - spent,
        exceededAmount = BigDecimal.ZERO,
        progressPercent = spent.multiply(BigDecimal("100")).divide(budget).toDouble(),
        isExceeded = false,
        currencyCode = "VND",
    )
}

private fun category(
    id: String,
    name: String,
    parentId: String? = null,
    isSystem: Boolean = true,
    children: List<Category> = emptyList(),
): Category {
    return Category(
        id = id,
        name = name,
        displayName = name,
        type = CategoryType.Expense,
        parentId = parentId,
        isSystem = isSystem,
        children = children,
    )
}

private fun report(categoryId: String, amount: String): ReportCategorySummary {
    return ReportCategorySummary(
        id = categoryId,
        name = "Food & Drinks",
        iconKey = "food",
        type = "expense",
        amount = BigDecimal(amount),
        currencyCode = "VND",
    )
}
