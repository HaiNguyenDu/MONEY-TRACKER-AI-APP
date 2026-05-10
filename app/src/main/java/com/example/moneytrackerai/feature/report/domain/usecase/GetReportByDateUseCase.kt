package com.example.moneytrackerai.feature.report.domain.usecase

import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class GetReportByDateUseCase @Inject constructor(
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
        groupBy: String = "day",
    ) = repository.getByDate(
        startDate = startDate,
        endDate = endDate,
        period = period,
        walletId = walletId,
        categoryId = categoryId,
        currencyCode = currencyCode,
        includeExcludedFromReport = includeExcludedFromReport,
        groupBy = groupBy,
    )
}
