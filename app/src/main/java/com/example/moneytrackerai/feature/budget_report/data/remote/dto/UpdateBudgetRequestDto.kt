package com.example.moneytrackerai.feature.budget_report.data.remote.dto

import java.math.BigDecimal

data class UpdateBudgetRequestDto(
    val name: String?,
    val amount: BigDecimal?,
    val currencyCode: String?,
    val period: String?,
    val startDate: String?,
    val endDate: String?,
    val categoryId: String?,
)
