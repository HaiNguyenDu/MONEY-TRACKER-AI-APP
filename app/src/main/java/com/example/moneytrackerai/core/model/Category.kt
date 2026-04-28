package com.example.moneytrackerai.core.model

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
    val iconKey: String? = null,
)

enum class CategoryType {
    Income,
    Expense,
}
