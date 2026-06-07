package com.example.moneytrackerai.feature.ai_chat.presentation

import com.example.moneytrackerai.core.model.Category

internal fun AiChatMessageUiModel.withLocalizedCategoryLabels(
    localizedCategoryNames: Map<String, String>,
): AiChatMessageUiModel {
    return copy(
        draftTransaction = draftTransaction?.let { draft ->
            draft.copy(
                categoryDisplayName = draft.categoryId?.let(localizedCategoryNames::get)
                    ?: draft.categoryDisplayName,
            )
        },
        draftBudget = draftBudget?.let { draft ->
            draft.copy(
                categoryDisplayName = draft.categoryId?.let(localizedCategoryNames::get)
                    ?: draft.categoryDisplayName,
            )
        },
    )
}

internal fun List<Category>.flattenCategories(): List<Category> {
    return flatMap { category -> listOf(category) + category.children.flattenCategories() }
}
