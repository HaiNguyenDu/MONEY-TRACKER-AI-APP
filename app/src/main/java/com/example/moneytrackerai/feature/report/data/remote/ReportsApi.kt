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
        @Query("period") period: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("currencyCode") currencyCode: String?,
        @Query("includeExcludedFromReport") includeExcludedFromReport: Boolean,
    ): Response<JsonElement>

    @GET("reports/by-category")
    suspend fun getByCategory(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("period") period: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("currencyCode") currencyCode: String?,
        @Query("includeExcludedFromReport") includeExcludedFromReport: Boolean,
        @Query("type") type: String?,
        @Query("limit") limit: Int,
        @Query("sortOrder") sortOrder: String,
    ): Response<JsonElement>

    @GET("reports/by-wallet")
    suspend fun getByWallet(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("period") period: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("currencyCode") currencyCode: String?,
        @Query("includeExcludedFromReport") includeExcludedFromReport: Boolean,
        @Query("type") type: String?,
        @Query("includeHiddenWallets") includeHiddenWallets: Boolean,
    ): Response<JsonElement>

    @GET("reports/by-date")
    suspend fun getByDate(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("period") period: String?,
        @Query("walletId") walletId: String?,
        @Query("categoryId") categoryId: String?,
        @Query("currencyCode") currencyCode: String?,
        @Query("includeExcludedFromReport") includeExcludedFromReport: Boolean,
        @Query("groupBy") groupBy: String,
    ): Response<JsonElement>

    @GET("reports/budget-progress")
    suspend fun getBudgetProgress(
        @Query("startDate") startDate: String,
        @Query("endDate") endDate: String,
        @Query("period") period: String,
        @Query("includeCategoryBudgets") includeCategoryBudgets: Boolean,
    ): Response<JsonElement>
}
