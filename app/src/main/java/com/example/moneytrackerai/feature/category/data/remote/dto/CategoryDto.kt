package com.example.moneytrackerai.feature.category.data.remote.dto

import com.google.gson.annotations.SerializedName

data class CategoriesResponseDto(
    @SerializedName("data")
    val data: List<CategoryDto?>? = emptyList(),
)

data class CategoryDto(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("displayName")
    val displayName: String?,
    @SerializedName("displayDescription")
    val displayDescription: String?,
    @SerializedName("locale")
    val locale: String?,
    @SerializedName("icon")
    val icon: String?,
    @SerializedName("color")
    val color: String?,
    @SerializedName("type")
    val type: String,
    @SerializedName("parentId")
    val parentId: String?,
    @SerializedName("userId")
    val userId: String?,
    @SerializedName("isSystem")
    val isSystem: Boolean,
    @SerializedName("createdAt")
    val createdAt: String?,
    @SerializedName("updatedAt")
    val updatedAt: String?,
    @SerializedName("deletedAt")
    val deletedAt: String?,
    @SerializedName("children")
    val children: List<CategoryDto>? = emptyList(),
)
