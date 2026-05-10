package com.example.moneytrackerai.feature.report.presentation.full

sealed interface FullReportUiEffect {
    data object NavigateBack : FullReportUiEffect
    data object NavigateToAiChat : FullReportUiEffect
    data object NavigateToAddTransaction : FullReportUiEffect
    data object ShowExportComingSoon : FullReportUiEffect
    data class ShowError(val message: String) : FullReportUiEffect
}
