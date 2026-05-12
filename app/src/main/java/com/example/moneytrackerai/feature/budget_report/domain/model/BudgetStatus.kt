package com.example.moneytrackerai.feature.budget_report.domain.model

enum class BudgetStatus {
    OnTrack,
    NearLimit,
    OverBudget,
}

fun budgetStatus(
    progressPercent: Double,
    isExceeded: Boolean,
): BudgetStatus {
    return when {
        isExceeded || progressPercent > 100.0 -> BudgetStatus.OverBudget
        progressPercent >= 80.0 -> BudgetStatus.NearLimit
        else -> BudgetStatus.OnTrack
    }
}
