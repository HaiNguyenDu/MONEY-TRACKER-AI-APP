package com.example.moneytrackerai.feature.budget_report.data.remote.dto

data class BudgetCategoryDto(
    val id: String?,
    val name: String?,
    val displayName: String?,
    val displayDescription: String?,
    val locale: String?,
    val icon: String?,
    val color: String?,
    val type: String?,
    val isSystem: Boolean?,
)
