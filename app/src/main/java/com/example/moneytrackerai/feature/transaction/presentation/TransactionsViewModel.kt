package com.example.moneytrackerai.feature.transaction.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.core.model.CategoryType
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionPeriod
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionsUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletsUseCase
import com.example.moneytrackerai.shared.component.category.CategoryPickerType
import com.example.moneytrackerai.shared.component.category.CategoryPickerUiModel
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodDate
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import javax.inject.Inject
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@HiltViewModel
class TransactionsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getWalletsUseCase: GetWalletsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {

    private val initialWalletId: String = savedStateHandle
        .get<String>(AppRoute.Transactions.WalletIdArg)
        .orEmpty()

    private val _uiState = MutableStateFlow(
        TransactionsUiState(
            selectedWalletId = initialWalletId.takeIf { it.isNotBlank() },
        )
    )
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<TransactionsUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    private var loadedTransactions: List<Transaction> = emptyList()
    private var currentPage: Int = 1
    private var canLoadMore: Boolean = false
    private var isPageRequestInFlight: Boolean = false
    private var pendingRefreshAfterInFlight: Boolean = false
    private var searchJob: Job? = null

    init {
        observeDataChanges()
        if (initialWalletId.isNotBlank()) {
            loadWalletsForFilter()
        }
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
                searchJob?.cancel()
                searchJob = viewModelScope.launch {
                    delay(SearchDebounceMillis)
                    loadTransactions(refresh = true)
                }
            }
            is TransactionsUiEvent.OnTypeFilterSelected -> {
                _uiState.update { it.copy(selectedTypeFilter = event.filter) }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnWalletFilterClick -> {
                loadWalletsForFilter()
                _uiState.update { it.copy(isWalletFilterVisible = true) }
            }
            TransactionsUiEvent.OnCategoryFilterClick -> {
                loadCategoriesForFilter()
                _uiState.update { it.copy(isCategoryFilterVisible = true) }
            }
            TransactionsUiEvent.OnDateFilterClick -> {
                _uiState.update { it.copy(isDateFilterVisible = true) }
            }
            TransactionsUiEvent.OnSortFilterClick,
            TransactionsUiEvent.OnMoreFiltersClick -> {
                _uiState.update { it.copy(isSortFilterVisible = true) }
            }
            is TransactionsUiEvent.OnWalletFilterApplied -> {
                val wallet = _uiState.value.walletsForFilter.firstOrNull { it.id == event.walletId }
                _uiState.update {
                    it.copy(
                        selectedWalletId = wallet?.id,
                        selectedWalletName = wallet?.name,
                        isWalletFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnWalletFilterCleared -> {
                _uiState.update {
                    it.copy(
                        selectedWalletId = null,
                        selectedWalletName = null,
                        isWalletFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            is TransactionsUiEvent.OnCategoryFilterApplied -> {
                val category = _uiState.value.categoryTreeForFilter.flattenCategories()
                    .firstOrNull { it.id == event.categoryId && it.isSelectable }
                _uiState.update {
                    it.copy(
                        selectedCategoryId = category?.id,
                        selectedCategoryName = category?.name,
                        isCategoryFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnCategoryFilterCleared -> {
                _uiState.update {
                    it.copy(
                        selectedCategoryId = null,
                        selectedCategoryName = null,
                        isCategoryFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            is TransactionsUiEvent.OnDateFilterApplied -> {
                val range = event.startDate.toFilterRange(event.endDate)
                _uiState.update {
                    it.copy(
                        selectedDateRange = range,
                        selectedDateLabel = range.displayLabel(),
                        isDateFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnDateFilterCleared -> {
                _uiState.update {
                    it.copy(
                        selectedDateRange = null,
                        selectedDateLabel = null,
                        isDateFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            is TransactionsUiEvent.OnSortFilterApplied -> {
                _uiState.update {
                    it.copy(
                        selectedSortOption = event.sortOption,
                        isSortFilterVisible = false,
                    )
                }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnFilterSheetDismissed -> {
                _uiState.update {
                    it.copy(
                        isWalletFilterVisible = false,
                        isCategoryFilterVisible = false,
                        isDateFilterVisible = false,
                        isSortFilterVisible = false,
                    )
                }
            }
            TransactionsUiEvent.OnRetryLoadWallets -> loadWalletsForFilter(force = true)
            TransactionsUiEvent.OnRetryLoadCategories -> loadCategoriesForFilter(force = true)
            is TransactionsUiEvent.OnTransactionClick -> {
                sendEffect(TransactionsUiEffect.NavigateToTransactionDetail(event.transactionId))
            }
            TransactionsUiEvent.OnRetryClick,
            TransactionsUiEvent.OnRefresh,
            -> loadTransactions(refresh = true)
            TransactionsUiEvent.OnLoadMore -> loadMore()
            TransactionsUiEvent.OnClearFiltersClick -> {
                searchJob?.cancel()
                _uiState.update {
                    it.copy(
                        selectedTypeFilter = TransactionTypeFilter.All,
                        searchQuery = "",
                        selectedWalletId = null,
                        selectedWalletName = null,
                        selectedCategoryId = null,
                        selectedCategoryName = null,
                        selectedDateRange = null,
                        selectedDateLabel = null,
                        selectedSortOption = TransactionSortOption.NewestFirst,
                    )
                }
                loadTransactions(refresh = true)
            }
            TransactionsUiEvent.OnAskAiClick -> sendEffect(TransactionsUiEffect.NavigateToAiChat)
        }
    }

    private fun updatePeriod(period: TransactionPeriod) {
        searchJob?.cancel()
        _uiState.update {
            it.copy(
                selectedPeriod = period,
                selectedDateRange = null,
                selectedDateLabel = null,
            )
        }
        loadTransactions(refresh = true)
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                event is AppDataChangeEvent.TransactionChanged ||
                    event is AppDataChangeEvent.CategoryChanged ||
                    event is AppDataChangeEvent.WalletChanged
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { event ->
                when (event) {
                    is AppDataChangeEvent.CategoryChanged -> loadCategoriesForFilter(force = true)
                    is AppDataChangeEvent.WalletChanged -> loadWalletsForFilter(force = true)
                    else -> Unit
                }
                loadTransactions(refresh = true)
            }
            .launchIn(viewModelScope)
    }

    private fun loadMore() {
        if (!canLoadMore || isPageRequestInFlight || uiState.value.searchQuery.length > MaxSearchLength) {
            return
        }
        loadTransactions(page = currentPage + 1, append = true)
    }

    private fun loadTransactions(
        page: Int = 1,
        append: Boolean = false,
        refresh: Boolean = false,
    ) {
        if (isPageRequestInFlight) {
            if (!append) {
                pendingRefreshAfterInFlight = true
            }
            return
        }
        val state = uiState.value
        val initialLoad = loadedTransactions.isEmpty() && !append
        viewModelScope.launch {
            isPageRequestInFlight = true
            val startDate = state.selectedDateRange?.startIso ?: state.selectedPeriod.startDateIso()
            val endDate = state.selectedDateRange?.endIso ?: state.selectedPeriod.endDateIso()
            _uiState.update {
                it.copy(
                    isLoading = initialLoad && !refresh,
                    isRefreshing = refresh && !initialLoad,
                    isLoadingMore = append,
                    error = if (append) it.error else null,
                )
            }

            when (
                val result = getTransactionsUseCase.page(
                    startDate = startDate,
                    endDate = endDate,
                    type = state.selectedTypeFilter.apiKey(),
                    walletId = state.selectedWalletId,
                    categoryId = state.selectedCategoryId,
                    search = state.searchQuery.cleanOrNull(),
                    sortBy = state.selectedSortOption.sortBy,
                    sortOrder = state.selectedSortOption.sortOrder,
                    page = page,
                    limit = PageLimit,
                )
            ) {
                is AppResult.Success -> {
                    val transactionPage = result.data
                    currentPage = transactionPage.page
                    canLoadMore = transactionPage.hasNextPage
                    loadedTransactions = if (append) {
                        (loadedTransactions + transactionPage.items).distinctBy { it.id }
                    } else {
                        transactionPage.items
                    }
                    rebuildUi(
                        isLoading = false,
                        isRefreshing = false,
                        isLoadingMore = false,
                        canLoadMore = canLoadMore,
                    )
                }
                is AppResult.Error -> {
                    if (!append) {
                        loadedTransactions = emptyList()
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isRefreshing = false,
                            isLoadingMore = false,
                            canLoadMore = append && canLoadMore,
                            error = if (append) it.error else result.error,
                        )
                    }
                    sendEffect(TransactionsUiEffect.ShowError(result.error))
                }
            }
            isPageRequestInFlight = false
            if (pendingRefreshAfterInFlight) {
                pendingRefreshAfterInFlight = false
                loadTransactions(refresh = true)
            }
        }
    }

    private suspend fun rebuildUi(
        isLoading: Boolean = uiState.value.isLoading,
        isRefreshing: Boolean = uiState.value.isRefreshing,
        isLoadingMore: Boolean = uiState.value.isLoadingMore,
        canLoadMore: Boolean = uiState.value.canLoadMore,
    ) {
        val state = uiState.value
        val transactions = loadedTransactions
        val snapshot = withContext(Dispatchers.Default) {
            transactions.toUiSnapshot(state.selectedSortOption)
        }

        _uiState.update {
            it.copy(
                isLoading = isLoading,
                isRefreshing = isRefreshing,
                isLoadingMore = isLoadingMore,
                canLoadMore = canLoadMore,
                error = null,
                incomeTotal = snapshot.incomeTotal,
                expenseTotal = snapshot.expenseTotal,
                netBalance = snapshot.netBalance,
                isNetPositive = snapshot.isNetPositive,
                aiInsight = snapshot.aiInsight,
                groups = snapshot.groups,
                activeFilterCount = activeFilterCount(it),
            )
        }
    }

    private fun List<Transaction>.toUiSnapshot(sortOption: TransactionSortOption): TransactionsUiSnapshot {
        val income = filter { it.type == TransactionType.Income }
            .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
        val expense = filter { it.type == TransactionType.Expense || it.type == TransactionType.Transfer }
            .fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
        val net = income - expense
        val currencyCode = firstOrNull()?.currencyCode ?: "VND"
        return TransactionsUiSnapshot(
            incomeTotal = income.formatMoney(currencyCode, signed = true),
            expenseTotal = "-${expense.formatMoney(currencyCode)}",
            netBalance = net.formatMoney(currencyCode, signed = true),
            isNetPositive = net >= BigDecimal.ZERO,
            aiInsight = topExpenseCategoryInsight(),
            groups = sortedForUi(sortOption).toDateGroups(),
        )
    }

    private fun List<Transaction>.toDateGroups(): List<TransactionDateGroupUiModel> {
        return groupBy { it.dateGroupLabel() }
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
            title = title.ifBlank { categoryName ?: if (isIncome) "Thu nhập" else "Chi tiêu" },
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
        val calendar = occurredAt.toCalendar() ?: return "KHÁC"
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return when {
            calendar.sameDay(today) -> "HÔM NAY"
            calendar.sameDay(yesterday) -> "HÔM QUA"
            else -> SimpleDateFormat("MMM d, yyyy", Locale.US).format(calendar.time).uppercase(Locale.US)
        }
    }

    private fun List<Transaction>.topExpenseCategoryInsight(): String {
        val top = filter { it.type == TransactionType.Expense }
            .groupBy { it.categoryName ?: "Chi tiêu" }
            .maxByOrNull { entry -> entry.value.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() } }
            ?.key
            ?: "Chi tiêu"
        return "$top đang là danh mục chi tiêu nhiều nhất kỳ này."
    }

    private fun loadWalletsForFilter(force: Boolean = false) {
        val state = _uiState.value
        if (!force && (state.walletsForFilter.isNotEmpty() || state.isLoadingWallets)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingWallets = true, walletFilterError = null) }
            when (val result = getWalletsUseCase(page = 1, limit = 100)) {
                is AppResult.Success -> {
                    _uiState.update { current ->
                        val wallets = result.data.map { it.toFilterUiModel() }
                        current.copy(
                            walletsForFilter = wallets,
                            selectedWalletId = current.selectedWalletId?.takeIf { selectedId ->
                                wallets.any { it.id == selectedId }
                            },
                            selectedWalletName = wallets.firstOrNull { it.id == current.selectedWalletId }?.name,
                            isLoadingWallets = false,
                            walletFilterError = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingWallets = false, walletFilterError = result.error)
                    }
                }
            }
        }
    }

    private fun loadCategoriesForFilter(force: Boolean = false) {
        val state = _uiState.value
        if (!force && (state.categoryTreeForFilter.isNotEmpty() || state.isLoadingCategories)) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingCategories = true, categoryFilterError = null) }
            when (val result = getCategoriesUseCase(type = null, includeChildren = true)) {
                is AppResult.Success -> {
                    val categories = result.data.map { it.toPickerUiModel() }
                    _uiState.update { current ->
                        current.copy(
                            categoryTreeForFilter = categories,
                            selectedCategoryId = current.selectedCategoryId?.takeIf { selectedId ->
                                categories.flattenCategories().any { it.id == selectedId && it.isSelectable }
                            },
                            selectedCategoryName = categories.flattenCategories()
                                .firstOrNull { it.id == current.selectedCategoryId && it.isSelectable }
                                ?.name,
                            isLoadingCategories = false,
                            categoryFilterError = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoadingCategories = false, categoryFilterError = result.error)
                    }
                }
            }
        }
    }

    private fun List<Transaction>.sortedForUi(sortOption: TransactionSortOption): List<Transaction> {
        return when (sortOption) {
            TransactionSortOption.NewestFirst -> sortedByDescending { it.occurredAt.orEmpty() }
            TransactionSortOption.OldestFirst -> sortedBy { it.occurredAt.orEmpty() }
            TransactionSortOption.AmountHighToLow -> sortedByDescending { it.amount.abs() }
            TransactionSortOption.AmountLowToHigh -> sortedBy { it.amount.abs() }
        }
    }

    private fun Wallet.toFilterUiModel(): WalletFilterUiModel {
        return WalletFilterUiModel(
            id = id,
            name = name,
            type = type,
            balanceText = balance.formatMoney(currencyCode),
            currencyCode = currencyCode,
            colorKey = color,
            isDefault = isDefault,
        )
    }

    private fun Category.toPickerUiModel(): CategoryPickerUiModel {
        val childModels = children.map { it.toPickerUiModel() }
        val pickerType = when (type) {
            CategoryType.Income -> CategoryPickerType.Income
            CategoryType.Expense -> CategoryPickerType.Expense
        }
        val model = CategoryPickerUiModel(
            id = id,
            name = displayName,
            type = pickerType,
            iconKey = iconKey,
            parentId = parentId,
            color = color,
            isSystem = isSystem,
            children = childModels,
        )
        return if (parentId == null && childModels.isEmpty()) {
            model.copy(children = listOf(model.copy(parentId = id, children = emptyList())))
        } else {
            model
        }
    }

    private fun List<CategoryPickerUiModel>.flattenCategories(): List<CategoryPickerUiModel> {
        return flatMap { category -> listOf(category) + category.children.flattenCategories() }
    }

    private fun TimePeriodDate.toFilterRange(other: TimePeriodDate): TransactionDateRangeFilter {
        val start = minOf(this, other)
        val end = maxOf(this, other)
        return TransactionDateRangeFilter(
            startDate = start,
            endDate = end,
            startIso = start.toIso(endOfDay = false),
            endIso = end.toIso(endOfDay = true),
        )
    }

    private fun TransactionDateRangeFilter.displayLabel(): String {
        return if (startDate == endDate) {
            "%02d/%02d".format(Locale.US, startDate.day, startDate.month)
        } else {
            "%02d/%02d - %02d/%02d".format(
                Locale.US,
                startDate.day,
                startDate.month,
                endDate.day,
                endDate.month,
            )
        }
    }

    private fun TimePeriodDate.toIso(endOfDay: Boolean): String {
        return "%04d-%02d-%02dT%sZ".format(
            Locale.US,
            year,
            month,
            day,
            if (endOfDay) "23:59:59.999" else "00:00:00.000",
        )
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
            state.selectedWalletId != null,
            state.selectedCategoryId != null,
            state.selectedDateRange != null,
            state.selectedSortOption != TransactionSortOption.NewestFirst,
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

    private fun String.cleanOrNull(): String? = trim().takeIf { it.isNotEmpty() }

    private fun sendEffect(effect: TransactionsUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private data class TransactionsUiSnapshot(
        val incomeTotal: String,
        val expenseTotal: String,
        val netBalance: String,
        val isNetPositive: Boolean,
        val aiInsight: String,
        val groups: List<TransactionDateGroupUiModel>,
    )

    private companion object {
        const val PageLimit = 30
        const val SearchDebounceMillis = 300L
        const val DataChangeDebounceMillis = 250L
        const val MaxSearchLength = 120
    }
}
