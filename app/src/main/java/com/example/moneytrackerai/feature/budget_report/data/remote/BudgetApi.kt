package com.example.moneytrackerai.feature.budget_report.data.remote

import com.example.moneytrackerai.feature.budget_report.data.remote.dto.CreateBudgetRequestDto
import com.example.moneytrackerai.feature.budget_report.data.remote.dto.UpdateBudgetRequestDto
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface BudgetApi {

    @GET("budgets/summary")
    suspend fun getBudgetSummary(
        @Query("period") period: String,
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("includeCategoryBudgets") includeCategoryBudgets: Boolean,
    ): Response<JsonElement>

    @GET("budgets")
    suspend fun getBudgets(): Response<JsonElement>

    @GET("budgets/{id}")
    suspend fun getBudget(
        @Path("id") id: String,
    ): Response<JsonElement>

    @POST("budgets")
    suspend fun createBudget(
        @Body request: CreateBudgetRequestDto,
    ): Response<JsonElement>

    @PATCH("budgets/{id}")
    suspend fun updateBudget(
        @Path("id") id: String,
        @Body request: UpdateBudgetRequestDto,
    ): Response<JsonElement>

    @DELETE("budgets/{id}")
    suspend fun deleteBudget(
        @Path("id") id: String,
    ): Response<JsonElement>
}
