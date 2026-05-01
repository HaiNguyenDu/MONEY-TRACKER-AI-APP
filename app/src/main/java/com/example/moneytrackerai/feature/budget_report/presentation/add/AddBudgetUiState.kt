package com.example.moneytrackerai.feature.budget_report.presentation.add

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.model.CategoryIcon
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.shared.component.UiMessage
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.math.BigDecimal

data class AddBudgetUiState(
    val isLoading: Boolean = false,
    val budgetName: String = "",
    val amount: String = "",
    val currencyCode: String = "VND",
    val budgetScope: AddBudgetScope = AddBudgetScope.Total,
    val periodType: AddBudgetPeriodType = AddBudgetPeriodType.Monthly,
    val selectedMonth: BudgetPeriod = BudgetPeriod.current(),
    val selectedRangeStart: TimePeriodDate = TimePeriodDate.today(),
    val selectedRangeEnd: TimePeriodDate = TimePeriodDate.today(),
    val categories: List<AddBudgetCategoryOption> = defaultExpenseBudgetCategories(),
    val selectedCategoryId: String? = null,
    val isCategoryPickerVisible: Boolean = false,
    val isTimePeriodPickerVisible: Boolean = false,
    val nameError: UiMessage? = null,
    val amountError: UiMessage? = null,
    val categoryError: UiMessage? = null,
    val generalError: AppError? = null,
) {
    val parsedAmount: BigDecimal?
        get() = amount
            .replace(",", "")
            .trim()
            .takeIf { it.isNotEmpty() }
            ?.toBigDecimalOrNull()

    val selectedCategory: AddBudgetCategoryOption?
        get() = categories.firstOrNull { it.id == selectedCategoryId }

    val isCreateEnabled: Boolean
        get() {
            val amountValue = parsedAmount
            return !isLoading &&
                budgetName.isNotBlank() &&
                amountValue != null &&
                amountValue > BigDecimal.ZERO &&
                currencyCode.isNotBlank() &&
                (budgetScope == AddBudgetScope.Total || selectedCategoryId != null)
        }

    val previewName: String
        get() = budgetName.ifBlank {
            if (budgetScope == AddBudgetScope.Total) "Monthly Budget" else "Food Budget"
        }
}

enum class AddBudgetScope {
    Total,
    Category,
}

enum class AddBudgetPeriodType(val apiValue: String) {
    Monthly("monthly"),
    Weekly("weekly"),
    Yearly("yearly"),
}

data class AddBudgetCategoryOption(
    val id: String,
    val name: String,
    val iconKey: String,
)

fun defaultExpenseBudgetCategories(): List<AddBudgetCategoryOption> {
    return listOf(
        AddBudgetCategoryOption("food_and_drinks", "Food & Drinks", CategoryIcon.FOOD_AND_DRINKS.key),
        AddBudgetCategoryOption("shopping", "Shopping", CategoryIcon.SHOPPING.key),
        AddBudgetCategoryOption("transportation", "Transport", CategoryIcon.TRANSPORTATION.key),
        AddBudgetCategoryOption("entertainment", "Entertainment", CategoryIcon.ENTERTAINMENT.key),
        AddBudgetCategoryOption("bills", "Bills", CategoryIcon.BILLS.key),
        AddBudgetCategoryOption("healthcare", "Healthcare", CategoryIcon.HEALTHCARE.key),
    )
}
