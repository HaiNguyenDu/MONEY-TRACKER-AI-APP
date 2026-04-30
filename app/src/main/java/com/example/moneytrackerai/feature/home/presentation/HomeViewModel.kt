package com.example.moneytrackerai.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.OnNotificationClick -> emitEffect(HomeUiEffect.NavigateNotifications)
            is HomeUiEvent.OnTimeframeSelected -> {
                _uiState.update { it.copy(selectedTimeframe = event.timeframe) }
            }
            HomeUiEvent.OnMonthClick -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = true) }
            }
            HomeUiEvent.OnTimePeriodPickerDismiss -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = false) }
            }
            HomeUiEvent.OnTimePeriodPickerClear -> {
                _uiState.update {
                    val currentMonth = TimePeriodDate.today()
                    it.copy(
                        selectedMonthYear = currentMonth.year,
                        selectedMonth = currentMonth.month,
                        monthLabel = formatHomeMonthLabel(currentMonth.year, currentMonth.month),
                        isTimePeriodPickerVisible = false,
                    )
                }
            }
            is HomeUiEvent.OnMonthPickerApplied -> {
                _uiState.update {
                    it.copy(
                        selectedTimeframe = HomeTimeframe.Month,
                        selectedMonthYear = event.year,
                        selectedMonth = event.month,
                        monthLabel = formatHomeMonthLabel(event.year, event.month),
                        isTimePeriodPickerVisible = false,
                    )
                }
            }
            is HomeUiEvent.OnQuickActionClick -> handleQuickAction(event.actionType)
            is HomeUiEvent.OnWalletClick -> emitEffect(HomeUiEffect.NavigateWallets)
            HomeUiEvent.OnSeeAllWalletsClick -> emitEffect(HomeUiEffect.NavigateWallets)
            HomeUiEvent.OnInsightClick -> emitEffect(HomeUiEffect.NavigateAiChat)
            HomeUiEvent.OnSeeAllTransactionsClick -> emitEffect(HomeUiEffect.NavigateAddTransaction)
            is HomeUiEvent.OnTransactionClick -> {
                emitEffect(HomeUiEffect.NavigateTransactionDetail(event.transactionId))
            }
            HomeUiEvent.OnViewFullMapClick -> emitEffect(HomeUiEffect.NavigateMap)
        }
    }

    private fun handleQuickAction(actionType: HomeQuickActionType) {
        when (actionType) {
            HomeQuickActionType.Expense,
            HomeQuickActionType.Income -> emitEffect(HomeUiEffect.NavigateAddTransaction)
            HomeQuickActionType.ScanBill -> emitEffect(HomeUiEffect.NavigateScanBill)
            HomeQuickActionType.More -> emitEffect(HomeUiEffect.NavigateReports)
        }
    }

    private fun emitEffect(effect: HomeUiEffect) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }
}
