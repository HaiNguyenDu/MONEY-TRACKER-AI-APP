package com.example.moneytrackerai.feature.report.domain.usecase

import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class GetReportByCategoryUseCase @Inject constructor(
    private val repository: ReportsRepository,
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        type: String? = null,
        limit: Int = 5,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
        sortOrder: String = "desc",
    ) = repository.getByCategory(
        startDate = startDate,
        endDate = endDate,
        type = type,
        limit = limit,
        period = period,
        walletId = walletId,
        categoryId = categoryId,
        currencyCode = currencyCode,
        includeExcludedFromReport = includeExcludedFromReport,
        sortOrder = sortOrder,
    )
}
