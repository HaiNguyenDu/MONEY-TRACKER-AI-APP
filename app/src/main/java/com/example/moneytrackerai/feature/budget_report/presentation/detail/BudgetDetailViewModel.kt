package com.example.moneytrackerai.feature.budget_report.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.budget_report.domain.model.Budget
import com.example.moneytrackerai.feature.budget_report.domain.usecase.DeleteBudgetUseCase
import com.example.moneytrackerai.feature.budget_report.domain.usecase.GetBudgetUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionsUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt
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
class BudgetDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getBudgetUseCase: GetBudgetUseCase,
    private val deleteBudgetUseCase: DeleteBudgetUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {

    private val budgetId: String = savedStateHandle.get<String>(AppRoute.BudgetDetail.BudgetIdArg).orEmpty()

    private val _uiState = MutableStateFlow(BudgetDetailUiState(budgetId = budgetId))
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<BudgetDetailUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeDataChanges()
        loadBudgetDetail()
    }

    fun onEvent(event: BudgetDetailUiEvent) {
        when (event) {
            BudgetDetailUiEvent.OnBackClick -> sendEffect(BudgetDetailUiEffect.NavigateBack)
            BudgetDetailUiEvent.OnEditClick -> {
                uiState.value.budget?.id?.takeIf { it.isNotBlank() }?.let {
                    sendEffect(BudgetDetailUiEffect.NavigateToEditBudget(it))
                }
            }
            BudgetDetailUiEvent.OnRetryClick -> loadBudgetDetail()
            BudgetDetailUiEvent.OnDeleteClick -> {
                if (!uiState.value.isDeleting) {
                    _uiState.update { it.copy(showDeleteConfirmDialog = true) }
                }
            }
            BudgetDetailUiEvent.OnDismissDeleteDialog -> {
                if (!uiState.value.isDeleting) {
                    _uiState.update { it.copy(showDeleteConfirmDialog = false) }
                }
            }
            BudgetDetailUiEvent.OnConfirmDeleteClick -> deleteBudget()
            BudgetDetailUiEvent.OnAddTransactionClick -> sendEffect(BudgetDetailUiEffect.NavigateToAddTransaction)
            BudgetDetailUiEvent.OnSeeAllTransactionsClick -> sendEffect(BudgetDetailUiEffect.NavigateToBudgetTransactions)
            BudgetDetailUiEvent.OnAskAiClick -> sendEffect(BudgetDetailUiEffect.NavigateToAiChat)
            BudgetDetailUiEvent.OnAutoCreateToggleClick -> sendEffect(BudgetDetailUiEffect.ShowMessage(UiMessage.BudgetAutoCreateUnavailable))
        }
    }

    private fun loadBudgetDetail() {
        if (budgetId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = AppError.NotFound(),
                    budget = null,
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isRefreshing = false,
                    error = null,
                    showDeleteConfirmDialog = false,
                )
            }
            when (val result = getBudgetUseCase(budgetId)) {
                is AppResult.Success -> {
                    val baseModel = result.data.toUiModel()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            budget = baseModel,
                            relatedTransactionsLoading = true,
                            trendLoading = true,
                        )
                    }
                    loadRelatedTransactions(result.data, baseModel)
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.error,
                            budget = null,
                            relatedTransactionsLoading = false,
                            trendLoading = false,
                        )
                    }
                }
            }
        }
    }

    private fun loadRelatedTransactions(
        budget: Budget,
        baseModel: BudgetDetailUiModel,
    ) {
        val startDate = budget.startDate ?: return finishTransactionLoading(baseModel)
        val endDate = budget.endDate ?: return finishTransactionLoading(baseModel)

        viewModelScope.launch {
            when (
                val result = getTransactionsUseCase(
                    startDate = startDate,
                    endDate = endDate,
                    type = "expense",
                    categoryId = budget.categoryId,
                    limit = 50,
                )
            ) {
                is AppResult.Success -> {
                    val sortedTransactions = result.data.sortedByDescending { it.occurredAt ?: it.createdAt.orEmpty() }
                    val trendPoints = buildTrendPoints(
                        transactions = sortedTransactions,
                        currencyCode = budget.currencyCode,
                        budgetAmount = budget.amount,
                        startDate = startDate,
                        endDate = endDate,
                    )
                    val transactionItems = sortedTransactions.take(5).map { it.toBudgetTransactionUiModel(budget.currencyCode) }
                    _uiState.update { state ->
                        state.copy(
                            relatedTransactionsLoading = false,
                            trendLoading = false,
                            budget = baseModel.copy(
                                trendPoints = trendPoints,
                                transactions = transactionItems,
                                transactionsEmpty = transactionItems.isEmpty(),
                            ),
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { state ->
                        state.copy(
                            relatedTransactionsLoading = false,
                            trendLoading = false,
                            budget = baseModel.copy(
                                trendPoints = emptyList(),
                                transactions = emptyList(),
                                transactionsEmpty = true,
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun finishTransactionLoading(baseModel: BudgetDetailUiModel) {
        _uiState.update {
            it.copy(
                relatedTransactionsLoading = false,
                trendLoading = false,
                budget = baseModel.copy(
                    trendPoints = emptyList(),
                    transactions = emptyList(),
                    transactionsEmpty = true,
                ),
            )
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                if (uiState.value.isDeleting) return@filter false
                when (event) {
                    is AppDataChangeEvent.BudgetChanged -> event.budgetId == null || event.budgetId == budgetId
                    is AppDataChangeEvent.TransactionChanged,
                    AppDataChangeEvent.ReportsInvalidated,
                    -> true
                    else -> false
                }
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadBudgetDetail() }
            .launchIn(viewModelScope)
    }

    private fun deleteBudget() {
        val currentBudgetId = uiState.value.budget?.id ?: return
        if (uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (deleteBudgetUseCase(currentBudgetId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false, showDeleteConfirmDialog = false) }
                    sendEffect(BudgetDetailUiEffect.ShowMessage(UiMessage.BudgetDeleted))
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false, showDeleteConfirmDialog = false) }
                    sendEffect(BudgetDetailUiEffect.ShowMessage(UiMessage.BudgetDeleteFailed))
                }
            }
        }
    }

    private fun Budget.toUiModel(): BudgetDetailUiModel {
        val safeAmount = amount.max(BigDecimal.ZERO)
        val safeSpent = spentAmount.max(BigDecimal.ZERO)
        val calculatedRemaining = safeAmount.subtract(safeSpent).max(BigDecimal.ZERO)
        val calculatedExceeded = safeSpent.subtract(safeAmount).max(BigDecimal.ZERO)
        val calculatedProgress = if (safeAmount > BigDecimal.ZERO) {
            safeSpent
                .divide(safeAmount, 4, RoundingMode.HALF_UP)
                .multiply(BigDecimal(100))
                .toFloat()
        } else {
            0f
        }
        val normalizedProgress = when {
            progressPercent > 0.0 -> progressPercent.toFloat()
            else -> calculatedProgress
        }
        val status = when {
            isExceeded || normalizedProgress > 100f -> BudgetStatusUi.OverBudget
            normalizedProgress >= 80f -> BudgetStatusUi.NearLimit
            else -> BudgetStatusUi.OnTrack
        }
        val scope = if (categoryId.isNullOrBlank()) BudgetScopeUi.Total else BudgetScopeUi.Category
        val periodLocalStart = parseIsoDate(startDate)
        val periodLocalEnd = parseIsoDate(endDate)
        val periodLabel = buildPeriodLabel(period, periodLocalStart, periodLocalEnd)
        val currency = currencyCode.ifBlank { "VND" }
        val budgetAmountText = formatMoney(safeAmount, currency)
        val spentAmountText = formatMoney(safeSpent, currency)
        val remainingText = formatMoney(calculatedRemaining, currency)
        val exceededText = formatMoney(calculatedExceeded, currency)
        val progressPercentText = "${normalizedProgress.roundToInt()}%"
        val categoryDisplayName = category?.displayName?.takeIf { it.isNotBlank() }
            ?: category?.name
        val insight = when (status) {
            BudgetStatusUi.OnTrack -> UiCopy.onTrackInsight
            BudgetStatusUi.NearLimit -> UiCopy.nearLimitInsight(categoryDisplayName)
            BudgetStatusUi.OverBudget -> UiCopy.overBudgetInsight
        }
        val progressMessage = when (status) {
            BudgetStatusUi.OnTrack -> UiCopy.onTrackProgress
            BudgetStatusUi.NearLimit -> UiCopy.nearLimitProgress
            BudgetStatusUi.OverBudget -> UiCopy.overBudgetProgress(exceededText)
        }

        return BudgetDetailUiModel(
            id = id,
            name = name.ifBlank {
                if (scope == BudgetScopeUi.Total) "Total Budget" else categoryDisplayName?.let { "$it Budget" } ?: "Budget"
            },
            scope = scope,
            categoryId = categoryId,
            categoryName = categoryDisplayName,
            categoryIconKey = category?.icon,
            amountText = if (status == BudgetStatusUi.OverBudget) exceededText else remainingText,
            spentAmountText = spentAmountText,
            remainingAmountText = remainingText,
            exceededAmountText = exceededText.takeIf { calculatedExceeded > BigDecimal.ZERO },
            progressPercent = normalizedProgress,
            progressPercentText = progressPercentText,
            currencyCode = currency,
            periodType = period,
            periodLabel = periodLabel,
            startDateText = periodLocalStart?.format(DisplayDateFormatter) ?: "--",
            endDateText = periodLocalEnd?.format(DisplayDateFormatter) ?: "--",
            status = status,
            autoCreateNextPeriod = null,
            isAutoGenerated = false,
            aiInsightText = insight,
            trendPoints = emptyList(),
            transactions = emptyList(),
            createdAtText = parseIsoDateTime(createdAt)?.format(DisplayDateTimeFormatter),
            updatedAtText = parseIsoDateTime(updatedAt)?.format(DisplayDateTimeFormatter),
            budgetAmountValueText = budgetAmountText,
            spentAmountValueText = spentAmountText,
            remainingOrExceededLabel = if (status == BudgetStatusUi.OverBudget) UiCopy.exceededLabel else UiCopy.remainingLabel,
            remainingOrExceededValueText = if (status == BudgetStatusUi.OverBudget) exceededText else remainingText,
            progressMessage = progressMessage,
            transactionsEmpty = true,
        )
    }

    private fun Transaction.toBudgetTransactionUiModel(defaultCurrencyCode: String): BudgetTransactionUiModel {
        val dateText = parseIsoDate(occurredAt ?: createdAt)?.format(ShortDateFormatter) ?: "--"
        val subtitle = listOfNotNull(
            walletName?.takeIf { it.isNotBlank() },
            dateText.takeIf { it.isNotBlank() && it != "--" },
        ).joinToString(separator = " • ")
        return BudgetTransactionUiModel(
            id = id,
            title = title.ifBlank { categoryName ?: "Expense" },
            subtitle = subtitle.ifBlank { dateText },
            amountText = "-${formatMoney(amount.abs(), currencyCode.ifBlank { defaultCurrencyCode })}",
            categoryIconKey = categoryIcon,
            walletName = walletName,
            dateText = dateText,
        )
    }

    private fun buildTrendPoints(
        transactions: List<Transaction>,
        currencyCode: String,
        budgetAmount: BigDecimal,
        startDate: String,
        endDate: String,
    ): List<BudgetTrendPointUiModel> {
        val end = parseIsoDate(endDate) ?: return emptyList()
        val start = parseIsoDate(startDate) ?: end.minusDays(6)
        val periodDays = (end.toEpochDay() - start.toEpochDay()).toInt() + 1
        val bucketDays = minOf(7, maxOf(periodDays, 1))
        val bucketStart = if (periodDays <= bucketDays) start else end.minusDays((bucketDays - 1).toLong())
        val grouped = transactions.groupBy { parseIsoDate(it.occurredAt ?: it.createdAt) }
        val budgetPerDay = if (bucketDays > 0 && budgetAmount > BigDecimal.ZERO) {
            budgetAmount.divide(BigDecimal(bucketDays), 2, RoundingMode.HALF_UP)
        } else {
            BigDecimal.ZERO
        }
        return (0 until bucketDays).map { index ->
            val day = bucketStart.plusDays(index.toLong())
            val total = grouped[day]
                .orEmpty()
                .fold(BigDecimal.ZERO) { acc, transaction -> acc + transaction.amount.abs() }
            BudgetTrendPointUiModel(
                label = day.dayOfMonth.toString(),
                amount = total.toFloat(),
                amountText = formatMoney(total, currencyCode),
                isHighlighted = budgetPerDay > BigDecimal.ZERO && total > budgetPerDay,
            )
        }
    }

    private fun buildPeriodLabel(
        period: String,
        start: LocalDate?,
        end: LocalDate?,
    ): String {
        val normalized = period.trim().lowercase(Locale.US)
        return when {
            normalized == "monthly" && start != null -> {
                "${start.month.getDisplayName(TextStyle.FULL, Locale.US)} ${start.year}"
            }
            normalized == "yearly" && start != null -> start.year.toString()
            start != null && end != null -> "${start.format(ShortDateFormatter)} - ${end.format(ShortDateFormatter)}"
            else -> period.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
        }
    }

    private fun parseIsoDate(value: String?): LocalDate? {
        return parseIsoDateTime(value)?.toLocalDate()
    }

    private fun parseIsoDateTime(value: String?): java.time.LocalDateTime? {
        val safeValue = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return runCatching {
            Instant.parse(safeValue).atZone(ZoneId.systemDefault()).toLocalDateTime()
        }.recoverCatching {
            java.time.OffsetDateTime.parse(safeValue).toLocalDateTime()
        }.recoverCatching {
            java.time.LocalDateTime.parse(safeValue)
        }.getOrNull()
    }

    private fun formatMoney(amount: BigDecimal, currencyCode: String): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = if (normalizedCode == "VND") 0 else 2
            maximumFractionDigits = if (normalizedCode == "VND") 0 else 2
        }
        val scaled = amount.setScale(if (normalizedCode == "VND") 0 else 2, RoundingMode.HALF_UP)
        return when (normalizedCode) {
            "USD" -> "$${formatter.format(scaled)}"
            "EUR" -> "EUR ${formatter.format(scaled)}"
            "VND" -> "${formatter.format(scaled)} VND"
            else -> "${formatter.format(scaled)} $normalizedCode"
        }
    }

    private fun sendEffect(effect: BudgetDetailUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private object UiCopy {
        const val remainingLabel = "Remaining"
        const val exceededLabel = "Exceeded"
        const val onTrackProgress = "You are on track this period."
        const val nearLimitProgress = "You are close to reaching this budget."
        fun overBudgetProgress(exceededAmount: String): String = "You are over budget by $exceededAmount."
        const val onTrackInsight = "You are on track this period. Keep your current spending pace."
        fun nearLimitInsight(categoryName: String?): String {
            return if (categoryName.isNullOrBlank()) {
                "You are spending slightly faster than usual for this time of the month. Consider reducing discretionary expenses."
            } else {
                "You are spending slightly faster than usual for this time of the month. Consider reducing $categoryName spending."
            }
        }
        const val overBudgetInsight = "This budget has been exceeded. Review recent transactions and adjust your plan."
    }

    private companion object {
        val DisplayDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)
        val ShortDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.US)
        val DisplayDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy • HH:mm", Locale.US)
    }
}

private const val DataChangeDebounceMillis = 250L
