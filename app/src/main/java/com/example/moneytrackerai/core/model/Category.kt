package com.example.moneytrackerai.core.model

data class Category(
    val id: String,
    val name: String,
    val displayName: String,
    val displayDescription: String? = null,
    val locale: String? = null,
    val type: CategoryType,
    val iconKey: String? = null,
    val color: String? = null,
    val parentId: String? = null,
    val userId: String? = null,
    val isSystem: Boolean = true,
    val children: List<Category> = emptyList(),
) {
    val isParent: Boolean
        get() = parentId == null

    val isSelectable: Boolean
        get() = parentId != null
}

enum class CategoryType(val key: String) {
    Income("income"),
    Expense("expense");

    companion object {
        fun fromKey(key: String?): CategoryType {
            return when (key?.trim()?.lowercase()) {
                "income" -> Income
                "expense" -> Expense
                else -> Expense
            }
        }
    }
}
