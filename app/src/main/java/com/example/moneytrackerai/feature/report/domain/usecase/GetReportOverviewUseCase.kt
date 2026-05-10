package com.example.moneytrackerai.feature.report.domain.usecase

import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class GetReportOverviewUseCase @Inject constructor(
    private val repository: ReportsRepository,
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        period: String? = null,
        walletId: String? = null,
        categoryId: String? = null,
        currencyCode: String? = null,
        includeExcludedFromReport: Boolean = false,
    ) = repository.getOverview(
        startDate = startDate,
        endDate = endDate,
        period = period,
        walletId = walletId,
        categoryId = categoryId,
        currencyCode = currencyCode,
        includeExcludedFromReport = includeExcludedFromReport,
    )
}
