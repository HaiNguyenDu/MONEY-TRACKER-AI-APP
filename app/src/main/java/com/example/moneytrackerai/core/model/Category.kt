package com.example.moneytrackerai.core.model

data class Category(
    val id: String,
    val name: String,
    val type: CategoryType,
)

enum class CategoryType {
    Income,
    Expense,
}
