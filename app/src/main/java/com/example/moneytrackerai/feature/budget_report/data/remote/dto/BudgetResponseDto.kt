package com.example.moneytrackerai.feature.budget_report.data.remote.dto

data class BudgetResponseDto(
    val id: String?,
    val name: String?,
    val amount: String?,
    val currencyCode: String?,
    val period: String?,
    val startDate: String?,
    val endDate: String?,
    val categoryId: String?,
    val category: BudgetCategoryDto?,
    val spentAmount: String?,
    val remainingAmount: String?,
    val exceededAmount: String?,
    val progressPercent: Double?,
    val isExceeded: Boolean?,
    val createdAt: String?,
    val updatedAt: String?,
    val deletedAt: String?,
)
