package com.example.moneytrackerai.feature.budget_report.presentation.add

import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerResult

sealed interface AddBudgetUiEvent {
    data object OnBackClick : AddBudgetUiEvent
    data object OnCancelClick : AddBudgetUiEvent
    data object OnAiSuggestionIconClick : AddBudgetUiEvent
    data class OnBudgetNameChanged(val value: String) : AddBudgetUiEvent
    data class OnAmountChanged(val value: String) : AddBudgetUiEvent
    data class OnCurrencyChanged(val value: String) : AddBudgetUiEvent
    data class OnBudgetScopeChanged(val value: AddBudgetScope) : AddBudgetUiEvent
    data object OnCategoryClick : AddBudgetUiEvent
    data class OnCategorySelected(val categoryId: String) : AddBudgetUiEvent
    data object OnRetryLoadCategories : AddBudgetUiEvent
    data class OnPeriodSelected(val value: AddBudgetPeriodType) : AddBudgetUiEvent
    data object OnChangePeriodClick : AddBudgetUiEvent
    data class OnTimePeriodSelected(val result: TimePeriodPickerResult) : AddBudgetUiEvent
    data object OnDismissCategoryPicker : AddBudgetUiEvent
    data object OnDismissTimePeriodPicker : AddBudgetUiEvent
    data object OnRetryLoadBudget : AddBudgetUiEvent
    data object OnUseSuggestionClick : AddBudgetUiEvent
    data object OnCreateBudgetClick : AddBudgetUiEvent
    data object OnDismissError : AddBudgetUiEvent
}
