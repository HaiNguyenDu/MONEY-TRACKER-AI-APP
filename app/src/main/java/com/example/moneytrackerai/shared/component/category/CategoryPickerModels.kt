package com.example.moneytrackerai.shared.component.category

enum class CategoryPickerType {
    Expense,
    Income,
}

data class CategoryPickerUiModel(
    val id: String,
    val name: String,
    val type: CategoryPickerType,
    val iconKey: String?,
    val parentId: String?,
    val color: String? = null,
    val isSystem: Boolean = true,
    val children: List<CategoryPickerUiModel> = emptyList(),
) {
    val isParent: Boolean
        get() = parentId == null

    val isSelectable: Boolean
        get() = parentId != null
}
