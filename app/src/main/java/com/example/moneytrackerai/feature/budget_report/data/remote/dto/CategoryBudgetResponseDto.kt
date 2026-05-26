package com.example.moneytrackerai.feature.budget_report.data.remote.dto

data class CategoryBudgetResponseDto(
    val id: String?,
    val name: String?,
    val displayName: String?,
    val category: BudgetCategoryDto?,
    val budgetAmount: String?,
    val spentAmount: String?,
    val remainingAmount: String?,
    val exceededAmount: String?,
    val progressPercent: Double?,
    val isExceeded: Boolean?,
    val currencyCode: String?,
)
