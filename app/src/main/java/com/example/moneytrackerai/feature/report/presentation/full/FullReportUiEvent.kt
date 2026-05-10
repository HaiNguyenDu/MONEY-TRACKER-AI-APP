package com.example.moneytrackerai.feature.report.presentation.full

sealed interface FullReportUiEvent {
    data object OnBackClick : FullReportUiEvent
    data object OnRefreshClick : FullReportUiEvent
    data object OnExportClick : FullReportUiEvent
    data object OnPreviousPeriodClick : FullReportUiEvent
    data object OnNextPeriodClick : FullReportUiEvent
    data object OnPeriodClick : FullReportUiEvent
    data class OnTabSelected(val tab: FullReportTab) : FullReportUiEvent
    data class OnTrendGroupSelected(val group: ReportTrendGroup) : FullReportUiEvent
    data object OnRetryClick : FullReportUiEvent
    data object OnAskAiClick : FullReportUiEvent
    data object OnAddTransactionClick : FullReportUiEvent
    data class OnCategoryClick(val categoryId: String?) : FullReportUiEvent
    data class OnWalletClick(val walletId: String?) : FullReportUiEvent
}
