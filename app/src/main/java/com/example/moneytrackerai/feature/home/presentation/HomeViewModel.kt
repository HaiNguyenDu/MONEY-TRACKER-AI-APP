package com.example.moneytrackerai.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.SessionDataStore
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.location.AppLocationRepository
import com.example.moneytrackerai.core.location.AppLocationSource
import com.example.moneytrackerai.feature.report.domain.model.ReportBudgetProgress
import com.example.moneytrackerai.feature.report.domain.model.ReportCategorySummary
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportBudgetProgressUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByCategoryUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportOverviewUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionsUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.FlowPreview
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
class HomeViewModel @Inject constructor(
    private val getReportOverviewUseCase: GetReportOverviewUseCase,
    private val getReportByCategoryUseCase: GetReportByCategoryUseCase,
    private val getReportBudgetProgressUseCase: GetReportBudgetProgressUseCase,
    private val getWalletsUseCase: GetWalletsUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val sessionDataStore: SessionDataStore,
    private val appDataChangeBus: AppDataChangeBus,
    private val appLocationRepository: AppLocationRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _effects = Channel<HomeUiEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    init {
        observeSessionName()
        observeAppLocation()
        observeDataChanges()
        loadHomeData()
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.OnNotificationClick -> emitEffect(HomeUiEffect.NavigateNotifications)
            HomeUiEvent.OnRefresh,
            HomeUiEvent.OnRetryClick,
            -> loadHomeData(refresh = true)
            HomeUiEvent.OnPreviousPeriodClick -> changeMonth(delta = -1)
            HomeUiEvent.OnNextPeriodClick -> changeMonth(delta = 1)
            is HomeUiEvent.OnTimeframeSelected -> {
                _uiState.update { it.copy(selectedTimeframe = event.timeframe) }
                loadHomeData(refresh = true)
            }
            HomeUiEvent.OnMonthClick -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = true) }
            }
            HomeUiEvent.OnTimePeriodPickerDismiss -> {
                _uiState.update { it.copy(isTimePeriodPickerVisible = false) }
            }
            HomeUiEvent.OnTimePeriodPickerClear -> {
                val currentMonth = com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate.today()
                _uiState.update {
                    it.copy(
                        selectedTimeframe = HomeTimeframe.Month,
                        selectedMonthYear = currentMonth.year,
                        selectedMonth = currentMonth.month,
                        monthLabel = formatHomeMonthLabel(currentMonth.year, currentMonth.month),
                        isTimePeriodPickerVisible = false,
                    )
                }
                loadHomeData(refresh = true)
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
                loadHomeData(refresh = true)
            }
            is HomeUiEvent.OnQuickActionClick -> handleQuickAction(event.actionType)
            is HomeUiEvent.OnWalletClick -> emitEffect(HomeUiEffect.NavigateWallets)
            HomeUiEvent.OnSeeAllWalletsClick -> emitEffect(HomeUiEffect.NavigateWallets)
            HomeUiEvent.OnInsightClick -> emitEffect(HomeUiEffect.NavigateAiChat)
            HomeUiEvent.OnViewFullReportClick -> emitEffect(HomeUiEffect.NavigateReports)
            HomeUiEvent.OnSeeAllTransactionsClick -> emitEffect(HomeUiEffect.NavigateAddTransaction)
            is HomeUiEvent.OnTransactionClick -> {
                emitEffect(HomeUiEffect.NavigateTransactionDetail(event.transactionId))
            }
            HomeUiEvent.OnViewFullMapClick -> emitEffect(HomeUiEffect.NavigateMap)
        }
    }

    private fun observeSessionName() {
        viewModelScope.launch {
            sessionDataStore.observeSession().collect { session ->
                val displayName = listOfNotNull(
                    session.firstName?.trim()?.takeIf { it.isNotEmpty() },
                    session.lastName?.trim()?.takeIf { it.isNotEmpty() },
                ).joinToString(" ").ifBlank {
                    session.username?.trim()?.takeIf { it.isNotEmpty() }
                        ?: session.email?.substringBefore("@")?.takeIf { it.isNotEmpty() }
                        ?: "Coiny user"
                }
                _uiState.update { it.copy(userName = displayName) }
            }
        }
    }

    private fun observeAppLocation() {
        appLocationRepository.locationState
            .onEach { location ->
                _uiState.update {
                    it.copy(
                        mapCenter = HomeMapCenterUiModel(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            isDeviceLocation = location.source == AppLocationSource.Device,
                        )
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                event is AppDataChangeEvent.TransactionChanged ||
                    event is AppDataChangeEvent.BudgetChanged ||
                    event is AppDataChangeEvent.WalletChanged ||
                    event is AppDataChangeEvent.ReportsInvalidated ||
                    event is AppDataChangeEvent.DashboardInvalidated
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadHomeData(refresh = true) }
            .launchIn(viewModelScope)
    }

    private fun changeMonth(delta: Int) {
        val state = uiState.value
        val calendar = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            clear()
            set(Calendar.YEAR, state.selectedMonthYear)
            set(Calendar.MONTH, state.selectedMonth - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, delta)
        }
        _uiState.update {
            it.copy(
                selectedTimeframe = HomeTimeframe.Month,
                selectedMonthYear = calendar.get(Calendar.YEAR),
                selectedMonth = calendar.get(Calendar.MONTH) + 1,
                monthLabel = formatHomeMonthLabel(calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH) + 1),
            )
        }
        loadHomeData(refresh = true)
    }

    private fun loadHomeData(refresh: Boolean = false) {
        viewModelScope.launch {
            val initialLoad = uiState.value.wallets.isEmpty() &&
                uiState.value.transactions.isEmpty() &&
                uiState.value.transactionCount == 0
            val range = uiState.value.selectedDateRange()
            _uiState.update {
                it.copy(
                    isLoading = !refresh && initialLoad,
                    isRefreshing = refresh,
                    error = null,
                    selectedStartDate = range.startDate,
                    selectedEndDate = range.endDate,
                )
            }

            val overviewDeferred = async { getReportOverviewUseCase(range.startDate, range.endDate) }
            val categoriesDeferred = async {
                getReportByCategoryUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    type = "expense",
                    limit = 5,
                )
            }
            val budgetDeferred = async {
                getReportBudgetProgressUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    period = if (uiState.value.selectedTimeframe == HomeTimeframe.Week) "weekly" else "monthly",
                    includeCategoryBudgets = true,
                )
            }
            val walletsDeferred = async { getWalletsUseCase(page = 1, limit = 20) }
            val transactionsDeferred = async {
                getTransactionsUseCase(
                    startDate = range.startDate,
                    endDate = range.endDate,
                    page = 1,
                    limit = HomeTransactionQueryLimit,
                )
            }

            val overviewResult = overviewDeferred.await()
            val categoriesResult = categoriesDeferred.await()
            val budgetResult = budgetDeferred.await()
            val walletsResult = walletsDeferred.await()
            val transactionsResult = transactionsDeferred.await()
            val wallets = (walletsResult as? AppResult.Success)?.data.orEmpty()
            val transactions = (transactionsResult as? AppResult.Success)?.data.orEmpty()
            val budget = (budgetResult as? AppResult.Success)?.data

            if (overviewResult is AppResult.Error) {
                if (walletsResult is AppResult.Success || transactionsResult is AppResult.Success) {
                    val currencyCode = wallets.displayCurrencyCode()
                        ?: transactions.firstOrNull()?.currencyCode
                        ?: "VND"
                    val income = transactions
                        .filter { it.type == TransactionType.Income }
                        .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
                    val expense = transactions
                        .filter { it.type == TransactionType.Expense }
                        .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
                    val net = income - expense
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            error = null,
                            income = income.formatMoney(currencyCode),
                            expense = expense.formatMoney(currencyCode),
                            netBalance = net.formatMoney(currencyCode, signed = true),
                            transactionCount = transactions.size,
                            totalBalance = wallets.totalVisibleBalance().formatCompactMoney(currencyCode),
                            topExpenseCategory = transactions.topExpenseCategoryName(),
                            aiInsightText = "Reports are unavailable on this backend. Showing recent activity instead.",
                            wallets = wallets.mapIndexed { index, wallet -> wallet.toHomeUiModel(isFirst = index == 0) },
                            transactions = transactions.take(HomeRecentTransactionLimit)
                                .map { transaction -> transaction.toHomeUiModel() },
                            mapTransactions = transactions.mapNotNull { transaction -> transaction.toHomeMapUiModel() },
                            budgetRemaining = budget?.budgetRemainingLabel() ?: "No monthly budget yet",
                            budgetProgress = budget?.progressPercent?.toProgressFraction() ?: 0f,
                            budgetWarningCount = budget?.warningCount ?: 0,
                        )
                    }
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = overviewResult.error,
                    )
                }
                emitEffect(HomeUiEffect.ShowError(overviewResult.error))
                return@launch
            }

            val overview = (overviewResult as AppResult.Success).data
            val categories = (categoriesResult as? AppResult.Success)?.data.orEmpty()
            val currencyCode = overview.currencyCode

            _uiState.update {
                it.copy(
                    isLoading = false,
                    isRefreshing = false,
                    error = null,
                    income = overview.totalIncome.formatMoney(currencyCode),
                    expense = overview.totalExpense.formatMoney(currencyCode),
                    netBalance = overview.netBalance.formatMoney(currencyCode, signed = true),
                    transactionCount = overview.transactionCount,
                    totalBalance = wallets.totalVisibleBalance().formatCompactMoney(
                        wallets.displayCurrencyCode() ?: currencyCode,
                    ),
                    topExpenseCategory = overview.topExpenseCategory?.name ?: categories.firstOrNull()?.name,
                    aiInsightText = insightText(overview = overview, categories = categories, budget = budget),
                    wallets = wallets.mapIndexed { index, wallet -> wallet.toHomeUiModel(isFirst = index == 0) },
                    transactions = transactions.take(HomeRecentTransactionLimit)
                        .map { transaction -> transaction.toHomeUiModel() },
                    mapTransactions = transactions.mapNotNull { transaction -> transaction.toHomeMapUiModel() },
                    budgetRemaining = budget?.budgetRemainingLabel() ?: "No monthly budget yet",
                    budgetProgress = budget?.progressPercent?.toProgressFraction() ?: 0f,
                    budgetWarningCount = budget?.warningCount ?: 0,
                )
            }
        }
    }

    private fun handleQuickAction(actionType: HomeQuickActionType) {
        when (actionType) {
            HomeQuickActionType.Expense,
            HomeQuickActionType.Income,
            -> emitEffect(HomeUiEffect.NavigateAddTransaction)
            HomeQuickActionType.ScanBill -> emitEffect(HomeUiEffect.NavigateScanBill)
            HomeQuickActionType.Report -> emitEffect(HomeUiEffect.NavigateReports)
        }
    }

    private fun HomeUiState.selectedDateRange(): HomeDateRange {
        return when (selectedTimeframe) {
            HomeTimeframe.Month -> monthDateRange(selectedMonthYear, selectedMonth)
            HomeTimeframe.Week -> currentWeekDateRange()
        }
    }

    private fun monthDateRange(year: Int, month: Int): HomeDateRange {
        val start = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            clear()
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = start.clone() as Calendar
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH))
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)
        return HomeDateRange(startDate = start.toIsoString(), endDate = end.toIsoString())
    }

    private fun currentWeekDateRange(): HomeDateRange {
        val start = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val end = start.clone() as Calendar
        end.add(Calendar.DAY_OF_YEAR, 6)
        end.set(Calendar.HOUR_OF_DAY, 23)
        end.set(Calendar.MINUTE, 59)
        end.set(Calendar.SECOND, 59)
        end.set(Calendar.MILLISECOND, 999)
        return HomeDateRange(startDate = start.toIsoString(), endDate = end.toIsoString())
    }

    private fun insightText(
        overview: ReportOverview,
        categories: List<ReportCategorySummary>,
        budget: ReportBudgetProgress?,
    ): String {
        if (budget != null && budget.warningCount > 0) {
            return "${budget.warningCount} budget ${if (budget.warningCount == 1) "needs" else "need"} attention this month."
        }
        val topCategory = overview.topExpenseCategory?.name ?: categories.firstOrNull()?.name
        if (!topCategory.isNullOrBlank()) {
            return "$topCategory is your top expense this month."
        }
        return if (overview.transactionCount == 0) {
            "No transactions found for this period yet."
        } else {
            "You have ${overview.transactionCount} transactions in this period."
        }
    }

    private fun Wallet.toHomeUiModel(isFirst: Boolean): HomeWalletUiModel {
        return HomeWalletUiModel(
            id = id,
            name = name,
            balance = balance.formatMoney(currencyCode),
            subtitle = type.label(),
            iconRes = type.iconRes(),
            accent = type.accent(),
            isPrimary = isDefault || isFirst,
        )
    }

    private fun List<Wallet>.totalVisibleBalance(): BigDecimal {
        return filterNot { it.isExcludedFromReport }
            .fold(BigDecimal.ZERO) { acc, wallet -> acc + wallet.balance }
    }

    private fun List<Wallet>.displayCurrencyCode(): String? {
        return firstOrNull { !it.isExcludedFromReport }?.currencyCode ?: firstOrNull()?.currencyCode
    }

    private fun Transaction.toHomeUiModel(): HomeTransactionUiModel {
        val isIncome = type == TransactionType.Income
        val displayAmount = amount.abs().formatMoney(currencyCode, signed = isIncome)
            .let { if (isIncome) it else "-$it" }
        return HomeTransactionUiModel(
            id = id,
            title = title.ifBlank { categoryName ?: if (isIncome) "Income" else "Expense" },
            subtitle = listOfNotNull(categoryName, walletName, occurredAt.toDisplayDate()).joinToString(" - "),
            amount = displayAmount,
            categoryIconKey = categoryIcon ?: if (isIncome) "salary" else "other_expense",
            isIncome = isIncome,
        )
    }

    private fun Transaction.toHomeMapUiModel(): HomeMapTransactionUiModel? {
        val location = location ?: return null
        val latitude = location.latitude ?: return null
        val longitude = location.longitude ?: return null
        if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
        val isIncome = type == TransactionType.Income
        val displayAmount = amount.abs().formatMoney(currencyCode, signed = isIncome)
            .let { if (isIncome) it else "-$it" }
        return HomeMapTransactionUiModel(
            id = id,
            title = title.ifBlank { categoryName ?: if (isIncome) "Income" else "Expense" },
            dateText = occurredAt.toDisplayDate() ?: "--",
            amountText = displayAmount,
            typeText = if (isIncome) "Income" else "Expense",
            isIncome = isIncome,
            latitude = latitude,
            longitude = longitude,
        )
    }

    private fun List<Transaction>.topExpenseCategoryName(): String? {
        return filter { it.type == TransactionType.Expense }
            .groupBy { it.categoryName?.takeIf { name -> name.isNotBlank() } ?: "Spending" }
            .maxByOrNull { entry ->
                entry.value.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
            }
            ?.key
    }

    private fun ReportBudgetProgress.budgetRemainingLabel(): String {
        return if (!hasBudget) {
            "No monthly budget yet"
        } else if (remainingAmount >= BigDecimal.ZERO) {
            "${remainingAmount.formatMoney(currencyCode)} remaining"
        } else {
            "${remainingAmount.abs().formatMoney(currencyCode)} over budget"
        }
    }

    private fun WalletType.label(): String {
        return when (this) {
            WalletType.Cash -> "Cash"
            WalletType.BankAccount -> "Bank Account"
            WalletType.EWallet -> "E-Wallet"
            WalletType.Savings -> "Savings"
            WalletType.CreditCard -> "Credit Card"
        }
    }

    private fun WalletType.iconRes(): Int {
        return when (this) {
            WalletType.Cash -> R.drawable.ic_wallet_cash
            WalletType.BankAccount -> R.drawable.ic_wallet_bank
            WalletType.EWallet -> R.drawable.ic_wallet_phone
            WalletType.Savings -> R.drawable.ic_wallet_savings
            WalletType.CreditCard -> R.drawable.ic_wallet_card
        }
    }

    private fun WalletType.accent(): HomeAccent {
        return when (this) {
            WalletType.Cash -> HomeAccent.Green
            WalletType.BankAccount -> HomeAccent.Purple
            WalletType.EWallet -> HomeAccent.Pink
            WalletType.Savings -> HomeAccent.Blue
            WalletType.CreditCard -> HomeAccent.Purple
        }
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

    private fun BigDecimal.formatCompactMoney(currencyCode: String): String {
        val absValue = abs()
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val compactScale = when {
            absValue >= Billion -> Billion to "B"
            absValue >= Million -> Million to "M"
            absValue >= Thousand -> Thousand to "K"
            else -> null
        }
        if (compactScale == null) {
            return formatMoney(currencyCode)
        }
        val (divisor, suffix) = compactScale
        val compactValue = divide(divisor, 2, RoundingMode.HALF_UP)
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 2
        }
        val formatted = formatter.format(compactValue)
        return when (normalizedCode) {
            "USD" -> "$$formatted$suffix"
            else -> "$formatted$suffix $normalizedCode"
        }
    }

    private fun String?.toDisplayDate(): String? {
        val value = this ?: return null
        val calendar = value.toCalendar() ?: return null
        return SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(calendar.time)
    }

    private fun Double.toProgressFraction(): Float {
        return (if (this > 1.0) this / 100.0 else this).toFloat().coerceIn(0f, 1f)
    }

    private fun String.toCalendar(): Calendar? {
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
                        timeZone = UtcTimeZone
                    }.parse(this@toCalendar) ?: return@runCatching null
                }
            }.getOrNull()
        }
    }

    private fun Calendar.toIsoString(): String {
        return "%04d-%02d-%02dT%02d:%02d:%02d.%03dZ".format(
            Locale.US,
            get(Calendar.YEAR),
            get(Calendar.MONTH) + 1,
            get(Calendar.DAY_OF_MONTH),
            get(Calendar.HOUR_OF_DAY),
            get(Calendar.MINUTE),
            get(Calendar.SECOND),
            get(Calendar.MILLISECOND),
        )
    }

    private fun emitEffect(effect: HomeUiEffect) {
        viewModelScope.launch {
            _effects.send(effect)
        }
    }

    private data class HomeDateRange(
        val startDate: String,
        val endDate: String,
    )

    companion object {
        private val UtcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")
        private val Thousand = BigDecimal("1000")
        private val Million = BigDecimal("1000000")
        private val Billion = BigDecimal("1000000000")
        private const val DataChangeDebounceMillis = 250L
        private const val HomeRecentTransactionLimit = 5
        private const val HomeTransactionQueryLimit = 100
    }
}
