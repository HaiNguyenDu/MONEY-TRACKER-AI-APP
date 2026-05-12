package com.example.moneytrackerai.feature.budget_report.presentation.add

import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.shared.component.UiMessage
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import java.math.BigDecimal

data class AddBudgetUiState(
    val mode: BudgetFormMode = BudgetFormMode.Create,
    val budgetId: String? = null,
    val isLoading: Boolean = false,
    val isInitialLoading: Boolean = false,
    val budgetName: String = "",
    val amount: String = "",
    val currencyCode: String = "VND",
    val budgetScope: AddBudgetScope = AddBudgetScope.Total,
    val periodType: AddBudgetPeriodType = AddBudgetPeriodType.Monthly,
    val selectedMonth: BudgetPeriod = BudgetPeriod.current(),
    val selectedRangeStart: TimePeriodDate = TimePeriodDate.today(),
    val selectedRangeEnd: TimePeriodDate = TimePeriodDate.today(),
    val categories: List<CategoryPickerUiModel> = emptyList(),
    val selectedCategoryId: String? = null,
    val isCategoryPickerVisible: Boolean = false,
    val isLoadingCategories: Boolean = false,
    val categoriesError: AppError? = null,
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

    val selectedCategory: CategoryPickerUiModel?
        get() = categories.flattenCategories().firstOrNull { it.id == selectedCategoryId }

    val isCreateEnabled: Boolean
        get() {
            val amountValue = parsedAmount
            return !isLoading &&
                !isInitialLoading &&
                budgetName.isNotBlank() &&
                amountValue != null &&
                amountValue > BigDecimal.ZERO &&
                currencyCode.isNotBlank() &&
                (budgetScope == AddBudgetScope.Total || selectedCategoryId != null)
        }

    val previewName: String
        get() = budgetName.ifBlank {
            if (budgetScope == AddBudgetScope.Total) "Monthly Budget" else selectedCategory?.name?.let { "$it Budget" } ?: "Category Budget"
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

private fun List<CategoryPickerUiModel>.flattenCategories(): List<CategoryPickerUiModel> {
    return flatMap { category ->
        listOf(category) + category.children.flattenCategories()
    }
}
