package com.example.moneytrackerai.feature.report.data.remote

import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface ReportsApi {
    @GET("reports/overview")
    suspend fun getOverview(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
    ): Response<JsonElement>

    @GET("reports/by-category")
    suspend fun getByCategory(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("type") type: String?,
        @Query("limit") limit: Int,
    ): Response<JsonElement>

    @GET("reports/budget-progress")
    suspend fun getBudgetProgress(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("period") period: String,
        @Query("includeCategoryBudgets") includeCategoryBudgets: Boolean,
    ): Response<JsonElement>
}
