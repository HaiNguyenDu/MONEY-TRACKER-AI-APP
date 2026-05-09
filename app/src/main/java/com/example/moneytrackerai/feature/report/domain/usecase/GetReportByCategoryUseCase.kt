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
    ) = repository.getByCategory(
        startDate = startDate,
        endDate = endDate,
        type = type,
        limit = limit,
    )
}
