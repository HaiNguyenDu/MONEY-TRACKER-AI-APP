package com.example.moneytrackerai.feature.budget_report.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetPeriod
import com.example.moneytrackerai.feature.budget_report.domain.model.BudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.model.CategoryBudget
import com.example.moneytrackerai.feature.budget_report.domain.model.TotalBudgetSummary
import com.example.moneytrackerai.feature.budget_report.domain.usecase.GetBudgetSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val getBudgetSummaryUseCase: GetBudgetSummaryUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<BudgetUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeDataChanges()
        loadBudgetSummary()
    }

    fun onEvent(event: BudgetUiEvent) {
        when (event) {
            BudgetUiEvent.OnAddBudgetClick,
            BudgetUiEvent.OnCreateBudgetClick -> sendEffect(BudgetUiEffect.NavigateToAddBudget)
            BudgetUiEvent.OnPeriodClick -> sendEffect(BudgetUiEffect.NavigateToPeriodPicker)
            BudgetUiEvent.OnPreviousMonthClick -> updatePeriod(uiState.value.selectedPeriod.previousMonth())
            BudgetUiEvent.OnNextMonthClick -> updatePeriod(uiState.value.selectedPeriod.nextMonth())
            BudgetUiEvent.OnRetryClick,
            BudgetUiEvent.OnRefresh -> loadBudgetSummary()
            is BudgetUiEvent.OnBudgetClick -> sendEffect(BudgetUiEffect.NavigateToBudgetDetail(event.budgetId))
            is BudgetUiEvent.OnReviewSpendingClick -> sendEffect(BudgetUiEffect.NavigateToBudgetDetail(event.budgetId))
            BudgetUiEvent.OnSeeAllCategoryBudgetsClick -> {
                uiState.value.categoryBudgets.firstOrNull()?.let { budget ->
                    sendEffect(BudgetUiEffect.NavigateToBudgetDetail(budget.id))
                }
            }
        }
    }

    private fun updatePeriod(period: BudgetPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadBudgetSummary(period)
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                event is AppDataChangeEvent.BudgetChanged ||
                    event is AppDataChangeEvent.TransactionChanged ||
                    event is AppDataChangeEvent.ReportsInvalidated
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadBudgetSummary() }
            .launchIn(viewModelScope)
    }

    private fun loadBudgetSummary(period: BudgetPeriod = uiState.value.selectedPeriod) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, selectedPeriod = period) }
            when (val result = getBudgetSummaryUseCase(period)) {
                is AppResult.Success -> {
                    _uiState.update {
                        result.data.toUiState(period)
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error)
                    }
                    sendEffect(BudgetUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun BudgetSummary.toUiState(period: BudgetPeriod): BudgetUiState {
        val totalCurrency = totalBudget?.currencyCode
            ?: categoryBudgets.firstOrNull()?.currencyCode
            ?: "VND"
        return BudgetUiState(
            isLoading = false,
            selectedPeriod = period,
            totalBudget = totalBudget?.toUiModel(defaultCurrencyCode = totalCurrency),
            categoryBudgets = categoryBudgets.map { it.toUiModel(defaultCurrencyCode = totalCurrency) },
            exceededBudgets = exceededBudgets.map { it.toUiModel(defaultCurrencyCode = totalCurrency) },
            warningCount = warningCount,
            error = null,
        )
    }

    private fun TotalBudgetSummary.toUiModel(defaultCurrencyCode: String): TotalBudgetUiModel {
        return TotalBudgetUiModel(
            budgetAmount = budgetAmount.formatMoney(currencyCode.ifBlank { defaultCurrencyCode }),
            spentAmount = spentAmount.formatMoney(currencyCode.ifBlank { defaultCurrencyCode }),
            remainingAmount = remainingAmount.formatMoney(currencyCode.ifBlank { defaultCurrencyCode }),
            progressPercent = progressPercent.roundToPercent(),
            progress = progressPercent.toProgress(),
            isExceeded = isExceeded,
        )
    }

    private fun CategoryBudget.toUiModel(defaultCurrencyCode: String): CategoryBudgetUiModel {
        val displayCurrencyCode = currencyCode.ifBlank { defaultCurrencyCode }
        return CategoryBudgetUiModel(
            id = id,
            name = displayName.ifBlank { category?.displayName.orEmpty().ifBlank { name.ifBlank { category?.name.orEmpty() } } },
            iconKey = category?.icon,
            spentAmount = spentAmount.formatMoney(displayCurrencyCode),
            budgetAmount = budgetAmount.formatMoney(displayCurrencyCode),
            remainingAmount = remainingAmount.formatMoney(displayCurrencyCode),
            exceededAmount = exceededAmount.formatMoney(displayCurrencyCode),
            progressPercent = progressPercent.roundToPercent(),
            progress = progressPercent.toProgress(),
            isExceeded = isExceeded,
            status = status,
        )
    }

    private fun BigDecimal.formatMoney(currencyCode: String): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (normalizedCode == "VND") 0 else 2
            maximumFractionDigits = if (normalizedCode == "VND") 0 else 2
        }
        val scaled = setScale(if (normalizedCode == "VND") 0 else 2, RoundingMode.HALF_UP)
        return when (normalizedCode) {
            "USD" -> "$${formatter.format(scaled)}"
            "EUR" -> "EUR ${formatter.format(scaled)}"
            "VND" -> "${formatter.format(scaled)} VND"
            else -> "${formatter.format(scaled)} $normalizedCode"
        }
    }

    private fun Double.roundToPercent(): Int = Math.round(this).toInt()

    private fun Double.toProgress(): Float = (this / 100.0).toFloat().coerceIn(0f, 1f)

    private fun sendEffect(effect: BudgetUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private companion object {
        const val DataChangeDebounceMillis = 250L
    }
}
