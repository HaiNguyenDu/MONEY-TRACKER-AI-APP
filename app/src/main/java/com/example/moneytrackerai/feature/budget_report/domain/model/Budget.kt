package com.example.moneytrackerai.feature.budget_report.domain.model

import java.math.BigDecimal

data class Budget(
    val id: String,
    val name: String,
    val amount: BigDecimal,
    val currencyCode: String,
    val period: String,
    val startDate: String?,
    val endDate: String?,
    val categoryId: String?,
    val category: BudgetCategory?,
    val spentAmount: BigDecimal,
    val remainingAmount: BigDecimal,
    val exceededAmount: BigDecimal,
    val progressPercent: Double,
    val isExceeded: Boolean,
    val createdAt: String?,
    val updatedAt: String?,
)
