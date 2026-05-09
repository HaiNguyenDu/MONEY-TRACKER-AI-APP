package com.example.moneytrackerai.feature.transaction.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPeriod
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    private val getTransactionsUseCase: GetTransactionsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TransactionsUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<TransactionsUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadedTransactions: List<Transaction> = emptyList()

    init {
        loadTransactions()
    }

    fun onEvent(event: TransactionsUiEvent) {
        when (event) {
            TransactionsUiEvent.OnAddTransactionClick -> sendEffect(TransactionsUiEffect.NavigateToAddTransaction)
            TransactionsUiEvent.OnFilterClick -> sendEffect(TransactionsUiEffect.OpenFilterSheet)
            TransactionsUiEvent.OnPreviousPeriodClick -> updatePeriod(uiState.value.selectedPeriod.previousMonth())
            TransactionsUiEvent.OnNextPeriodClick -> updatePeriod(uiState.value.selectedPeriod.nextMonth())
            TransactionsUiEvent.OnPeriodClick -> sendEffect(TransactionsUiEffect.OpenPeriodPicker)
            is TransactionsUiEvent.OnSearchChanged -> {
                _uiState.update { it.copy(searchQuery = event.query) }
                rebuildUi()
            }
            is TransactionsUiEvent.OnTypeFilterSelected -> {
                _uiState.update { it.copy(selectedTypeFilter = event.filter) }
                loadTransactions()
            }
            TransactionsUiEvent.OnWalletFilterClick -> sendEffect(TransactionsUiEffect.OpenWalletFilter)
            TransactionsUiEvent.OnCategoryFilterClick -> sendEffect(TransactionsUiEffect.OpenCategoryFilter)
            TransactionsUiEvent.OnDateFilterClick -> sendEffect(TransactionsUiEffect.OpenDatePicker)
            TransactionsUiEvent.OnMoreFiltersClick -> sendEffect(TransactionsUiEffect.OpenFilterSheet)
            is TransactionsUiEvent.OnTransactionClick -> {
                sendEffect(TransactionsUiEffect.NavigateToTransactionDetail(event.transactionId))
            }
            TransactionsUiEvent.OnRetryClick,
            TransactionsUiEvent.OnRefresh,
            -> loadTransactions()
            TransactionsUiEvent.OnClearFiltersClick -> {
                _uiState.update {
                    it.copy(
                        selectedTypeFilter = TransactionTypeFilter.All,
                        searchQuery = "",
                        selectedWalletName = null,
                        selectedCategoryName = null,
                    )
                }
                loadTransactions()
            }
            TransactionsUiEvent.OnAskAiClick -> sendEffect(TransactionsUiEffect.NavigateToAiChat)
        }
    }

    private fun updatePeriod(period: TransactionPeriod) {
        _uiState.update { it.copy(selectedPeriod = period) }
        loadTransactions()
    }

    private fun loadTransactions() {
        val state = uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (
                val result = getTransactionsUseCase(
                    period = state.selectedPeriod,
                    type = state.selectedTypeFilter.apiKey(),
                    limit = 80,
                )
            ) {
                is AppResult.Success -> {
                    loadedTransactions = result.data
                    rebuildUi(isLoading = false)
                }
                is AppResult.Error -> {
                    loadedTransactions = emptyList()
                    _uiState.update { it.copy(isLoading = false, error = result.error) }
                    sendEffect(TransactionsUiEffect.ShowError(result.error))
                }
            }
        }
    }

    private fun rebuildUi(isLoading: Boolean = uiState.value.isLoading) {
        val state = uiState.value
        val filtered = loadedTransactions
            .filter { transaction ->
                val query = state.searchQuery.trim()
                query.isBlank() ||
                    transaction.title.contains(query, ignoreCase = true) ||
                    transaction.note.orEmpty().contains(query, ignoreCase = true) ||
                    transaction.categoryName.orEmpty().contains(query, ignoreCase = true) ||
                    transaction.walletName.orEmpty().contains(query, ignoreCase = true)
            }

        val income = loadedTransactions
            .filter { it.type == TransactionType.Income }
            .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
        val expense = loadedTransactions
            .filter { it.type == TransactionType.Expense || it.type == TransactionType.Transfer }
            .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
        val net = income - expense
        val currencyCode = loadedTransactions.firstOrNull()?.currencyCode ?: "VND"

        _uiState.update {
            it.copy(
                isLoading = isLoading,
                error = null,
                incomeTotal = income.formatMoney(currencyCode, signed = true),
                expenseTotal = "-${expense.formatMoney(currencyCode)}",
                netBalance = net.formatMoney(currencyCode, signed = true),
                isNetPositive = net >= BigDecimal.ZERO,
                aiInsight = filtered.topExpenseCategoryInsight(),
                groups = filtered.toDateGroups(),
                activeFilterCount = activeFilterCount(it),
            )
        }
    }

    private fun List<Transaction>.toDateGroups(): List<TransactionDateGroupUiModel> {
        return sortedByDescending { it.occurredAt.orEmpty() }
            .groupBy { it.dateGroupLabel() }
            .map { (label, items) ->
                TransactionDateGroupUiModel(
                    label = label,
                    transactions = items.map { it.toUiModel() },
                )
            }
    }

    private fun Transaction.toUiModel(): TransactionUiModel {
        val isIncome = type == TransactionType.Income
        val displayAmount = amount.abs().formatMoney(currencyCode, signed = isIncome)
            .let { if (isIncome) it else "-$it" }
        return TransactionUiModel(
            id = id,
            title = title.ifBlank { categoryName ?: if (isIncome) "Income" else "Expense" },
            subtitle = listOfNotNull(categoryName, walletName).joinToString(" - "),
            note = note?.takeIf { it.isNotBlank() },
            amount = displayAmount,
            isIncome = isIncome,
            categoryIconKey = categoryIcon,
            displayTime = occurredAt.toDisplayTime(),
            hasLocation = hasLocation,
            hasAttachment = hasAttachment,
            isExcludedFromReport = isExcludedFromReport,
        )
    }

    private fun Transaction.dateGroupLabel(): String {
        val calendar = occurredAt.toCalendar() ?: return "OTHER"
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return when {
            calendar.sameDay(today) -> "TODAY"
            calendar.sameDay(yesterday) -> "YESTERDAY"
            else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(calendar.time).uppercase(Locale.US)
        }
    }

    private fun List<Transaction>.topExpenseCategoryInsight(): String {
        val top = filter { it.type == TransactionType.Expense }
            .groupBy { it.categoryName ?: "Spending" }
            .maxByOrNull { entry -> entry.value.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() } }
            ?.key
            ?: "Spending"
        return "$top has been your top expense this week."
    }

    private fun TransactionTypeFilter.apiKey(): String? {
        return when (this) {
            TransactionTypeFilter.All -> null
            TransactionTypeFilter.Income -> "income"
            TransactionTypeFilter.Expense -> "expense"
        }
    }

    private fun activeFilterCount(state: TransactionsUiState): Int {
        return listOf(
            state.selectedTypeFilter != TransactionTypeFilter.All,
            state.searchQuery.isNotBlank(),
            state.selectedWalletName != null,
            state.selectedCategoryName != null,
        ).count { it }
    }

    private fun BigDecimal.formatMoney(currencyCode: String, signed: Boolean = false): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val fractionDigits = if (normalizedCode == "VND") 0 else 2
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        val value = setScale(fractionDigits, RoundingMode.HALF_UP)
        val prefix = if (signed && this >= BigDecimal.ZERO) "+" else ""
        return when (normalizedCode) {
            "USD" -> prefix + "$" + formatter.format(value)
            "VND" -> "$prefix${formatter.format(value)} VND"
            else -> "$prefix${formatter.format(value)} $normalizedCode"
        }
    }

    private fun String?.toDisplayTime(): String {
        val calendar = toCalendar() ?: return ""
        return SimpleDateFormat("hh:mm a", Locale.US).format(calendar.time)
    }

    private fun String?.toCalendar(): Calendar? {
        val value = this ?: return null
        val patterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd HH:mm:ss",
        )
        return patterns.firstNotNullOfOrNull { pattern ->
            runCatching {
                Calendar.getInstance().apply {
                    time = SimpleDateFormat(pattern, Locale.US).apply {
                        timeZone = TimeZone.getTimeZone("UTC")
                    }.parse(value) ?: return@runCatching null
                }
            }.getOrNull()
        }
    }

    private fun Calendar.sameDay(other: Calendar): Boolean {
        return get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
            get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)
    }

    private fun sendEffect(effect: TransactionsUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }
}
