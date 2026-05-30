package com.example.moneytrackerai.feature.category.data.mapper

import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.feature.category.data.remote.dto.CategoryDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryMapperTest {

    @Test
    fun `category maps display name recursively for selected backend locale`() {
        val dto = CategoryDto(
            id = "food",
            name = "food_and_drinks",
            displayName = "An uong",
            displayDescription = "Chi phi an uong",
            locale = "vi-VN",
            icon = "food_and_drinks",
            color = "#FF5A96",
            type = "expense",
            parentId = null,
            userId = null,
            isSystem = true,
            createdAt = null,
            updatedAt = null,
            deletedAt = null,
            children = listOf(
                CategoryDto(
                    id = "coffee",
                    name = "coffee",
                    displayName = "Ca phe",
                    displayDescription = null,
                    locale = "vi-VN",
                    icon = "coffee",
                    color = null,
                    type = "expense",
                    parentId = "food",
                    userId = null,
                    isSystem = true,
                    createdAt = null,
                    updatedAt = null,
                    deletedAt = null,
                    children = emptyList(),
                ),
            ),
        )

        val category = dto.toDomain()

        assertEquals("food_and_drinks", category.name)
        assertEquals("An uong", category.displayName)
        assertEquals("Chi phi an uong", category.displayDescription)
        assertEquals("vi-VN", category.locale)
        assertEquals(CategoryType.Expense, category.type)
        assertEquals("coffee", category.children.single().name)
        assertEquals("Ca phe", category.children.single().displayName)
    }

    @Test
    fun `category maps Vietnamese fallback when backend display name is still English`() {
        val dto = CategoryDto(
            id = "legacy-food",
            name = "Food & Drinks",
            displayName = "Food & Drinks",
            displayDescription = null,
            locale = "vi-VN",
            icon = "food_and_drinks",
            color = null,
            type = "expense",
            parentId = null,
            userId = null,
            isSystem = true,
            createdAt = null,
            updatedAt = null,
            deletedAt = null,
            children = listOf(
                CategoryDto(
                    id = "legacy-groceries",
                    name = "Groceries",
                    displayName = "Groceries",
                    displayDescription = null,
                    locale = "vi-VN",
                    icon = "groceries",
                    color = null,
                    type = "expense",
                    parentId = "legacy-food",
                    userId = null,
                    isSystem = true,
                    createdAt = null,
                    updatedAt = null,
                    deletedAt = null,
                    children = emptyList(),
                ),
            ),
        )

        val category = dto.toDomain()

        assertEquals("Ăn uống", category.displayName)
        assertEquals("Đi chợ", category.children.single().displayName)
    }
}
