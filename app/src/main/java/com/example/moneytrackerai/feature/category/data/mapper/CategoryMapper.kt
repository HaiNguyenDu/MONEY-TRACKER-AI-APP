package com.example.moneytrackerai.feature.category.data.mapper

import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.core.locale.CategoryDisplayNameLocalizer
import com.example.moneytrackerai.feature.category.data.remote.dto.CategoryDto

fun CategoryDto.toDomain(): Category {
    val stableName = name.takeIfNotBlank() ?: displayName.takeIfNotBlank().orEmpty()
    return Category(
        id = id,
        name = stableName,
        displayName = CategoryDisplayNameLocalizer.localize(
            stableName = stableName,
            displayName = displayName,
            iconKey = icon,
            locale = locale,
        ),
        displayDescription = displayDescription.takeIfNotBlank(),
        locale = locale.takeIfNotBlank(),
        type = CategoryType.fromKey(type),
        iconKey = icon,
        color = color,
        parentId = parentId,
        userId = userId,
        isSystem = isSystem,
        children = children.orEmpty().map { it.toDomain() },
    )
}

private fun String?.takeIfNotBlank(): String? {
    return this?.trim()?.takeIf { it.isNotEmpty() }
}
