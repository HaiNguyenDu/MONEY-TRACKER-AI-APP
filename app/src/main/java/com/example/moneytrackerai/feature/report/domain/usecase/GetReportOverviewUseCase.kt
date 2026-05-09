package com.example.moneytrackerai.feature.report.domain.usecase

import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class GetReportOverviewUseCase @Inject constructor(
    private val repository: ReportsRepository,
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
    ) = repository.getOverview(
        startDate = startDate,
        endDate = endDate,
    )
}
