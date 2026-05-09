package com.example.moneytrackerai.feature.report.domain.usecase

import com.example.moneytrackerai.feature.report.domain.repository.ReportsRepository
import javax.inject.Inject

class GetReportBudgetProgressUseCase @Inject constructor(
    private val repository: ReportsRepository,
) {
    suspend operator fun invoke(
        startDate: String,
        endDate: String,
        period: String = "monthly",
        includeCategoryBudgets: Boolean = true,
    ) = repository.getBudgetProgress(
        startDate = startDate,
        endDate = endDate,
        period = period,
        includeCategoryBudgets = includeCategoryBudgets,
    )
}
