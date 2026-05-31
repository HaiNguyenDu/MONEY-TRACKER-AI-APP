package com.example.moneytrackerai.feature.report.presentation.full

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategoryBudget
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportDatePoint
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.model.ReportWalletSummary
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportBudgetProgressUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByCategoryUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByDateUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByWalletUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportOverviewUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class FullReportViewModel @Inject constructor(
    private val getReportOverviewUseCase: GetReportOverviewUseCase,
    private val getReportByCategoryUseCase: GetReportByCategoryUseCase,
    private val getReportByWalletUseCase: GetReportByWalletUseCase,
    private val getReportByDateUseCase: GetReportByDateUseCase,
    private val getReportBudgetProgressUseCase: GetReportBudgetProgressUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {
    private val _uiState = MutableStateFlow(FullReportUiState())
    val uiState: StateFlow<FullReportUiState> = _uiState.asStateFlow()

    private val _effects = Channel<FullReportUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeDataChanges()
        loadReports(refresh = false)
    }

    fun onEvent(event: FullReportUiEvent) {
        when (event) {
            FullReportUiEvent.OnBackClick -> emitEffect(FullReportUiEffect.NavigateBack)
            FullReportUiEvent.OnExportClick -> emitEffect(FullReportUiEffect.ShowExportComingSoon)
            FullReportUiEvent.OnRefreshClick,
            FullReportUiEvent.OnRetryClick,
            -> loadReports(refresh = true)
            FullReportUiEvent.OnPreviousPeriodClick -> changeMonth(-1)
            FullReportUiEvent.OnNextPeriodClick -> changeMonth(1)
            FullReportUiEvent.OnPeriodClick -> Unit
            is FullReportUiEvent.OnTabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            is FullReportUiEvent.OnTrendGroupSelected -> {
                if (uiState.value.selectedTrendGroup != event.group) {
                    _uiState.update { it.copy(selectedTrendGroup = event.group) }
                    loadDateReport()
                }
            }
            FullReportUiEvent.OnAskAiClick -> emitEffect(FullReportUiEffect.NavigateToAiChat)
            FullReportUiEvent.OnAddTransactionClick -> emitEffect(FullReportUiEffect.NavigateToAddTransaction)
            is FullReportUiEvent.OnCategoryClick -> Unit
            is FullReportUiEvent.OnWalletClick -> Unit
        }
    }

    private fun changeMonth(delta: Int) {
        val state = uiState.value
        val calendar = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            clear()
            set(Calendar.YEAR, state.selectedYear)
            set(Calendar.MONTH, state.selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        _uiState.update {
            it.copy(
                selectedYear = calendar.get(Calendar.YEAR),
                selectedMonth = calendar.get(Calendar.MONTH) + 1,
                selectedMonthLabel = formatReportMonth(
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH) + 1,
                ),
            )
        }
        loadReports(refresh = true)
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                event is AppDataChangeEvent.TransactionChanged ||
                    event is AppDataChangeEvent.BudgetChanged ||
                    event is AppDataChangeEvent.WalletChanged ||
                    event is AppDataChangeEvent.CategoryChanged ||
                    event is AppDataChangeEvent.ReportsInvalidated
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadReports(refresh = true) }
            .launchIn(viewModelScope)
    }

    private fun loadReports(refresh: Boolean) {
        viewModelScope.launch {
            val range = monthDateRange(uiState.value.selectedYear, uiState.value.selectedMonth)
            val hasLoadedData = uiState.value.overview != null ||
                uiState.value.categories.isNotEmpty() ||
                uiState.value.wallets.isNotEmpty() ||
                uiState.value.datePoints.isNotEmpty() ||
                uiState.value.budget != null

            _uiState.update {
                it.copy(
                    isLoading = !refresh && !hasLoadedData,
                    isRefreshing = refresh,
                    error = null,
                    selectedStartDate = range.startDate,
                    selectedEndDate = range.endDate,
                    selectedMonthLabel = formatReportMonth(it.selectedYear, it.selectedMonth),
                )
            }

            val overviewDeferred = async {
                getReportOverviewUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = MonthlyPeriod,
                    includeExcludedFromReport = false,
                )
            }
            val categoriesDeferred = async {
                getReportByCategoryUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    type = ExpenseType,
                    limit = 10,
                    period = MonthlyPeriod,
                    includeExcludedFromReport = false,
                    sortOrder = DescSort,
                )
            }
            val walletsDeferred = async {
                getReportByWalletUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = MonthlyPeriod,
                    type = AllType,
                    includeHiddenWallets = false,
                )
            }
            val datesDeferred = async {
                getReportByDateUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = MonthlyPeriod,
                    groupBy = uiState.value.selectedTrendGroup.queryValue,
                )
            }
            val budgetDeferred = async {
                getReportBudgetProgressUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = MonthlyPeriod,
                    includeCategoryBudgets = true,
                )
            }

            val overviewResult = overviewDeferred.await()
            val categoryResult = categoriesDeferred.await()
            val walletResult = walletsDeferred.await()
            val dateResult = datesDeferred.await()
            val budgetResult = budgetDeferred.await()

            val firstError = listOf(overviewResult, categoryResult, walletResult, dateResult, budgetResult)
                .filterIsInstance<AppResult.Error>()
                .firstOrNull()

            val overview = (overviewResult as? AppResult.Success)?.data
            val categories = (categoryResult as? AppResult.Success)?.data.orEmpty()
            val wallets = (walletResult as? AppResult.Success)?.data.orEmpty()
            val datePoints = (dateResult as? AppResult.Success)?.data.orEmpty()
            val budget = (budgetResult as? AppResult.Success)?.data
            val currency = overview?.currencyCode
                ?: categories.firstOrNull()?.currencyCode
                ?: wallets.firstOrNull()?.currencyCode
                ?: budget?.currencyCode
                ?: "VND"

            if (overview == null && categories.isEmpty() && wallets.isEmpty() && datePoints.isEmpty() && budget == null) {
                val error = firstError?.error ?: AppError.Unknown()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = error,
                        activeCurrencyCode = currency,
                    )
                }
                emitEffect(FullReportUiEffect.ShowError(error.toPlainMessage()))
                return@launch
            }

            val overviewUi = overview?.toUiModel()
            val categoryUi = categories.toUiModels(currency)
            val budgetUi = budget?.toUiModel()

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = null,
                    activeCurrencyCode = currency,
                    overview = overviewUi,
                    categories = categoryUi,
                    wallets = wallets.map { wallet -> wallet.toUiModel(currency) },
                    datePoints = datePoints.map { point -> point.toUiModel(currency) },
                    budget = budgetUi,
                    aiInsightText = buildInsight(overview, categoryUi, budgetUi),
                )
            }
        }
    }

    private fun loadDateReport() {
        viewModelScope.launch {
            val state = uiState.value
            val range = monthDateRange(state.selectedYear, state.selectedMonth)
            _uiState.update {
                it.copy(
                    isRefreshing = true,
                    error = null,
                    selectedStartDate = range.startDate,
                    selectedEndDate = range.endDate,
                )
            }

            when (
                val result = getReportByDateUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = MonthlyPeriod,
                    groupBy = state.selectedTrendGroup.queryValue,
                    includeExcludedFromReport = false,
                )
            ) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isRefreshing = false,
                            datePoints = result.data.map { point -> point.toUiModel(it.activeCurrencyCode) },
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { it.copy(isRefreshing = false, error = result.error) }
                    emitEffect(FullReportUiEffect.ShowError(result.error.toPlainMessage()))
                }
            }
        }
    }

    private fun ReportOverview.toUiModel(): ReportOverviewUiModel {
        return ReportOverviewUiModel(
            netBalance = netBalance.formatMoney(currencyCode, signed = true),
            totalIncome = totalIncome.formatMoney(currencyCode),
            totalExpense = totalExpense.formatMoney(currencyCode),
            transactionCount = transactionCount,
            averageDailyExpense = averageDailyExpense.formatMoney(currencyCode),
            topExpenseCategory = topExpenseCategory?.name,
        )
    }

    private fun List<ReportCategorySummary>.toUiModels(currencyCode: String): List<CategoryReportUiModel> {
        val total = fold(BigDecimal.ZERO) { acc, item -> acc + item.amount }.takeIf { it > BigDecimal.ZERO }
        return map { category ->
            val percent = when {
                category.percent > 0.0 -> category.percent.toProgressPercent()
                total != null -> category.amount.divide(total, 4, RoundingMode.HALF_UP)
                    .multiply(BigDecimal("100"))
                    .toFloat()
                else -> 0f
            }
            CategoryReportUiModel(
                id = category.id,
                name = category.name,
                iconKey = category.iconKey,
                amount = category.amount.formatMoney(category.currencyCode.ifBlank { currencyCode }),
                rawAmount = category.amount.toFloat(),
                percent = percent.coerceIn(0f, 100f),
                transactionCount = category.transactionCount,
            )
        }
    }

    private fun ReportWalletSummary.toUiModel(defaultCurrencyCode: String): WalletReportUiModel {
        val currency = currencyCode.ifBlank { defaultCurrencyCode }
        return WalletReportUiModel(
            id = walletId,
            name = walletName,
            typeLabel = walletType.toWalletTypeLabel(),
            iconRes = walletType.toWalletIconRes(walletIcon),
            income = totalIncome.formatMoney(currency),
            expense = totalExpense.formatMoney(currency),
            net = netBalance.formatMoney(currency, signed = true),
            transactionCount = transactionCount,
            percentOfExpense = percentOfExpense.toProgressPercent().coerceIn(0f, 100f),
        )
    }

    private fun ReportDatePoint.toUiModel(currencyCode: String): DateReportPointUiModel {
        return DateReportPointUiModel(
            label = label,
            income = totalIncome.formatMoney(currencyCode),
            expense = totalExpense.formatMoney(currencyCode),
            net = netBalance.formatMoney(currencyCode, signed = true),
            rawIncome = totalIncome.toFloat(),
            rawExpense = totalExpense.toFloat(),
            rawNet = netBalance.toFloat(),
            transactionCount = transactionCount,
        )
    }

    private fun ReportBudgetProgress.toUiModel(): BudgetProgressUiModel {
        val progress = progressPercent.toProgressFraction()
        return BudgetProgressUiModel(
            name = name.orEmpty().ifBlank { "Monthly Budget" },
            budgetAmount = budgetAmount.formatMoney(currencyCode),
            spentAmount = spentAmount.formatMoney(currencyCode),
            remainingAmount = remainingAmount.formatMoney(currencyCode),
            exceededAmount = exceededAmount.formatMoney(currencyCode),
            progressPercent = progress,
            progressLabel = "${(progress * 100).toInt()}%",
            warningCount = warningCount,
            isExceeded = isExceeded || remainingAmount < BigDecimal.ZERO,
            hasBudget = hasBudget,
            categoryBudgets = categoryBudgets.map { it.toUiModel(currencyCode) },
        )
    }

    private fun ReportCategoryBudget.toUiModel(defaultCurrencyCode: String): CategoryBudgetUiModel {
        val currency = currencyCode.ifBlank { defaultCurrencyCode }
        val progress = progressPercent.toProgressFraction()
        val status = when {
            isExceeded || progress >= 1f -> "Over Budget"
            progress >= 0.8f -> "Near Limit"
            else -> "On Track"
        }
        return CategoryBudgetUiModel(
            categoryId = categoryId,
            name = categoryName,
            iconKey = categoryIcon,
            spentAmount = spentAmount.formatMoney(currency),
            budgetAmount = budgetAmount.formatMoney(currency),
            remainingAmount = remainingAmount.formatMoney(currency),
            progressPercent = progress,
            isExceeded = isExceeded || progress >= 1f,
            statusLabel = status,
        )
    }

    private fun buildInsight(
        overview: ReportOverview?,
        categories: List<CategoryReportUiModel>,
        budget: BudgetProgressUiModel?,
    ): String {
        if (budget != null && budget.warningCount > 0) {
            return "You have ${budget.warningCount} budget ${if (budget.warningCount == 1) "warning" else "warnings"} this month."
        }
        val top = overview?.topExpenseCategory?.name ?: categories.firstOrNull()?.name
        if (!top.isNullOrBlank()) {
            val percent = categories.firstOrNull { it.name == top }?.percent?.toInt()
            return if (percent != null && percent > 0) {
                "$top is your top expense this month, taking $percent% of total spending."
            } else {
                "$top is your top expense this month."
            }
        }
        return if (overview?.transactionCount == 0 || overview == null) {
            "Add more transactions to unlock smarter insights."
        } else {
            "You logged ${overview.transactionCount} transactions this month."
        }
    }

    private fun monthDateRange(year: Int, month: Int): ReportDateRange {
        val calendar = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val start = "%04d-%02d-01".format(Locale.US, year, month)
        val end = "%04d-%02d-%02d".format(
            Locale.US,
            year,
            month,
            calendar.getActualMaximum(Calendar.DAY_OF_MONTH),
        )
        return ReportDateRange(startDate = start, endDate = end)
    }

    private fun BigDecimal.formatMoney(currencyCode: String, signed: Boolean = false): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val fractionDigits = if (normalizedCode == "VND") 0 else 2
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        val prefix = if (signed && this >= BigDecimal.ZERO) "+" else ""
        val value = setScale(fractionDigits, RoundingMode.HALF_UP)
        return when (normalizedCode) {
            "USD" -> prefix + "$" + formatter.format(value)
            "VND" -> "$prefix${formatter.format(value)} VND"
            else -> "$prefix${formatter.format(value)} $normalizedCode"
        }
    }

    private fun Double.toProgressFraction(): Float {
        return (if (this > 1.0) this / 100.0 else this).toFloat().coerceIn(0f, 1f)
    }

    private fun Double.toProgressPercent(): Float {
        return (if (this <= 1.0) this * 100.0 else this).toFloat()
    }

    private fun String?.toWalletTypeLabel(): String {
        return when (this?.lowercase(Locale.US)?.replace("_", "-")) {
            "cash" -> "Cash"
            "bank-account", "bankaccount", "bank" -> "Bank Account"
            "e-wallet", "ewallet" -> "E-Wallet"
            "savings" -> "Savings"
            "credit-card", "creditcard" -> "Credit Card"
            else -> this?.replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.US) else it.toString() }
                ?: "Wallet"
        }
    }

    private fun String?.toWalletIconRes(iconKey: String?): Int {
        val key = (iconKey ?: this).orEmpty().lowercase(Locale.US).replace("_", "-")
        return when (key) {
            "cash" -> R.drawable.ic_wallet_cash
            "bank", "bank-account", "bankaccount" -> R.drawable.ic_wallet_bank
            "e-wallet", "ewallet", "phone" -> R.drawable.ic_wallet_phone
            "savings" -> R.drawable.ic_wallet_savings
            "credit-card", "creditcard", "card" -> R.drawable.ic_wallet_card
            else -> R.drawable.ic_wallet_cash
        }
    }

    private fun AppError.toPlainMessage(): String {
        return when (this) {
            AppError.Network -> "Unable to connect to the server."
            AppError.Timeout -> "The request timed out."
            is AppError.Unauthorized -> message ?: "Your session expired."
            is AppError.Forbidden -> message ?: "You do not have permission to view this report."
            is AppError.NotFound -> message ?: "Report data was not found."
            is AppError.Validation -> details.firstOrNull() ?: message ?: "Please check the report filters."
            is AppError.Server -> message ?: "Server error while loading report."
            is AppError.Unknown -> message ?: "Unable to load report."
        }
    }

    private fun emitEffect(effect: FullReportUiEffect) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }

    private data class ReportDateRange(
        val startDate: String,
        val endDate: String,
    )

    companion object {
        private val UtcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")
        private const val MonthlyPeriod = "monthly"
        private const val ExpenseType = "expense"
        private const val AllType = "all"
        private const val DescSort = "desc"
        private const val DataChangeDebounceMillis = 250L
    }
}
