package com.example.moneytrackerai.feature.category.data.mapper

import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.data.remote.dto.CategoryDto

fun CategoryDto.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        type = CategoryType.fromKey(type),
        iconKey = icon,
        color = color,
        parentId = parentId,
        userId = userId,
        isSystem = isSystem,
        children = children.orEmpty().mapNotNull { it?.toDomain() },
    )
}
