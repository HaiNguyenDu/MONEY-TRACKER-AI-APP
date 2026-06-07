package com.example.moneytrackerai.feature.wallet.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.report.domain.model.ReportOverview
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportOverviewUseCase
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionsUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.Wallet
import com.example.moneytrackerai.feature.wallet.domain.usecase.DeleteWalletUseCase
import com.example.moneytrackerai.feature.wallet.domain.usecase.GetWalletDetailUseCase
import com.example.moneytrackerai.feature.wallet.presentation.WalletUiModel
import com.example.moneytrackerai.feature.wallet.presentation.component.drawableRes
import com.example.moneytrackerai.shared.component.UiMessage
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
import kotlinx.coroutines.async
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
class WalletDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWalletDetailUseCase: GetWalletDetailUseCase,
    private val getTransactionsUseCase: GetTransactionsUseCase,
    private val getReportOverviewUseCase: GetReportOverviewUseCase,
    private val deleteWalletUseCase: DeleteWalletUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {

    private val walletId: String = savedStateHandle
        .get<String>(AppRoute.WalletDetail.WalletIdArg)
        .orEmpty()

    private val _uiState = MutableStateFlow(WalletDetailUiState(walletId = walletId))
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<WalletDetailUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeDataChanges()
        loadWallet()
    }

    fun onEvent(event: WalletDetailUiEvent) {
        when (event) {
            WalletDetailUiEvent.OnBackClick -> sendEffect(WalletDetailUiEffect.NavigateBack)
            WalletDetailUiEvent.OnEditClick -> sendEffect(WalletDetailUiEffect.NavigateToEditWallet(walletId))
            WalletDetailUiEvent.OnRetryClick -> loadWallet()
            WalletDetailUiEvent.OnAddIncomeClick -> sendEffect(WalletDetailUiEffect.NavigateToAddIncome(walletId))
            WalletDetailUiEvent.OnAddExpenseClick -> sendEffect(WalletDetailUiEffect.NavigateToAddExpense(walletId))
            WalletDetailUiEvent.OnTransferClick -> sendEffect(WalletDetailUiEffect.NavigateToTransfer(walletId))
            WalletDetailUiEvent.OnReportClick,
            WalletDetailUiEvent.OnInsightClick,
            -> sendEffect(WalletDetailUiEffect.NavigateToWalletReport(walletId))
            WalletDetailUiEvent.OnAskAiClick -> sendEffect(WalletDetailUiEffect.NavigateToAiChat)
            WalletDetailUiEvent.OnSeeAllTransactionsClick -> {
                sendEffect(WalletDetailUiEffect.NavigateToAllWalletTransactions(walletId))
            }
            is WalletDetailUiEvent.OnTransactionClick -> {
                sendEffect(WalletDetailUiEffect.NavigateToTransactionDetail(event.transactionId))
            }
            WalletDetailUiEvent.OnDeleteWalletClick -> {
                _uiState.update { it.copy(showDeleteConfirmation = true, inlineMessage = null) }
            }
            WalletDetailUiEvent.OnDismissDeleteDialog -> {
                _uiState.update { it.copy(showDeleteConfirmation = false) }
            }
            WalletDetailUiEvent.OnConfirmDeleteWallet -> deleteWallet()
            WalletDetailUiEvent.OnDismissInlineMessage -> {
                _uiState.update { it.copy(inlineMessage = null) }
            }
        }
    }

    private fun loadWallet() {
        if (walletId.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    error = AppError.NotFound(),
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, inlineMessage = null) }
            when (val result = getWalletDetailUseCase(walletId)) {
                is AppResult.Success -> {
                    val domainWallet = result.data
                    val wallet = domainWallet.toUiModel()
                    val monthRange = currentMonthRange()
                    val recentRange = recentTransactionRange()
                    val overviewDeferred = async {
                        getReportOverviewUseCase(
                            startDate = monthRange.startDate,
                            endDate = monthRange.endDate,
                            walletId = walletId,
                            currencyCode = domainWallet.currencyCode,
                            includeExcludedFromReport = domainWallet.isExcludedFromReport,
                        )
                    }
                    val transactionsDeferred = async {
                        getTransactionsUseCase(
                            startDate = recentRange.startDate,
                            endDate = recentRange.endDate,
                            walletId = walletId,
                            sortBy = "date",
                            sortOrder = "desc",
                            page = 1,
                            limit = RecentTransactionLimit,
                        )
                    }
                    val overviewResult = overviewDeferred.await()
                    val transactions = (transactionsDeferred.await() as? AppResult.Success)
                        ?.data
                        .orEmpty()
                    val stats = when (overviewResult) {
                        is AppResult.Success -> overviewResult.data.toStats(domainWallet.currencyCode)
                        is AppResult.Error -> transactions.toStats(domainWallet.currencyCode)
                    }
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            wallet = wallet,
                            stats = stats,
                            recentTransactions = transactions.map { transaction ->
                                transaction.toRecentTransactionUiModel()
                            },
                            error = null,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error)
                    }
                }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                if (uiState.value.isDeleting) return@filter false
                when (event) {
                    is AppDataChangeEvent.WalletChanged -> event.walletId == null || event.walletId == walletId
                    is AppDataChangeEvent.TransactionChanged -> true
                    else -> false
                }
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadWallet() }
            .launchIn(viewModelScope)
    }

    private fun deleteWallet() {
        val wallet = _uiState.value.wallet ?: return
        if (wallet.isDefault) {
            _uiState.update {
                it.copy(
                    showDeleteConfirmation = false,
                    inlineMessage = UiMessage.WalletDeleteDefaultBlocked,
                )
            }
            sendEffect(WalletDetailUiEffect.ShowError(UiMessage.WalletDeleteDefaultBlocked))
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true, inlineMessage = null) }
            when (val result = deleteWalletUseCase(walletId)) {
                is AppResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false, showDeleteConfirmation = false) }
                    _effect.send(WalletDetailUiEffect.ShowSuccess(UiMessage.WalletDeleted))
                    _effect.send(WalletDetailUiEffect.NavigateBack)
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isDeleting = false,
                            showDeleteConfirmation = false,
                            error = result.error,
                        )
                    }
                }
            }
        }
    }

    private fun Wallet.toUiModel(): WalletUiModel {
        return WalletUiModel(
            id = id,
            name = name,
            balance = balance.formatMoney(currencyCode),
            currencyCode = currencyCode,
            type = type,
            description = description?.trim()?.takeIf { it.isNotEmpty() },
            colorKey = color,
            isDefault = isDefault,
            isExcluded = isExcludedFromReport,
            iconKey = icon,
            iconRes = type.drawableRes(),
        )
    }

    private fun ReportOverview.toStats(fallbackCurrencyCode: String): List<WalletDetailStatUiModel> {
        return buildStats(
            income = totalIncome,
            expense = totalExpense,
            currencyCode = currencyCode.ifBlank { fallbackCurrencyCode },
        )
    }

    private fun List<Transaction>.toStats(currencyCode: String): List<WalletDetailStatUiModel> {
        val income = filter { it.type == TransactionType.Income }
            .fold(BigDecimal.ZERO) { acc, transaction -> acc + transaction.amount.abs() }
        val expense = filter { it.type == TransactionType.Expense || it.type == TransactionType.Transfer }
            .fold(BigDecimal.ZERO) { acc, transaction -> acc + transaction.amount.abs() }
        return buildStats(
            income = income,
            expense = expense,
            currencyCode = firstOrNull()?.currencyCode ?: currencyCode,
        )
    }

    private fun buildStats(
        income: BigDecimal,
        expense: BigDecimal,
        currencyCode: String,
    ): List<WalletDetailStatUiModel> {
        val net = income - expense
        return listOf(
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Income,
                label = WalletDetailStatType.Income.name,
                value = "+${income.formatMoney(currencyCode)}",
            ),
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Expense,
                label = WalletDetailStatType.Expense.name,
                value = "-${expense.formatMoney(currencyCode)}",
            ),
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Net,
                label = WalletDetailStatType.Net.name,
                value = net.formatMoney(currencyCode, signed = true),
            ),
        )
    }

    private fun Transaction.toRecentTransactionUiModel(): WalletRecentTransactionUiModel {
        val isIncome = type == TransactionType.Income
        val displayAmount = amount.abs().formatMoney(currencyCode, signed = isIncome)
            .let { if (isIncome) it else "-$it" }
        return WalletRecentTransactionUiModel(
            id = id,
            title = title.ifBlank { categoryName ?: if (isIncome) "Income" else "Expense" },
            subtitle = listOfNotNull(categoryName, occurredAt.toDisplayDate()).joinToString(" - "),
            amount = displayAmount,
            type = if (isIncome) WalletTransactionType.Income else WalletTransactionType.Expense,
            iconKey = categoryIcon ?: if (isIncome) "salary" else "other_expense",
        )
    }

    private fun BigDecimal.formatMoney(currencyCode: String, signed: Boolean = false): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val isVND = normalizedCode == "VND"
        val fractionDigits = if (isVND) 0 else 2
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        val scaled = setScale(fractionDigits, RoundingMode.HALF_UP)
        val prefix = if (signed && this >= BigDecimal.ZERO) "+" else ""
        return when (normalizedCode) {
            "USD" -> "$prefix$${formatter.format(scaled)}"
            "VND" -> "$prefix${formatter.format(scaled)} VND"
            else -> "$prefix${formatter.format(scaled)} $normalizedCode"
        }
    }

    private fun currentMonthRange(): WalletDetailDateRange {
        val start = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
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
        return WalletDetailDateRange(startDate = start.toIsoString(), endDate = end.toIsoString())
    }

    private fun recentTransactionRange(): WalletDetailDateRange {
        val end = Calendar.getInstance(UtcTimeZone, Locale.US).apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val start = (end.clone() as Calendar).apply {
            add(Calendar.MONTH, -RecentTransactionLookbackMonths)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return WalletDetailDateRange(startDate = start.toIsoString(), endDate = end.toIsoString())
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

    private fun String?.toDisplayDate(): String? {
        val value = this ?: return null
        val parsed = TransactionDatePatterns.firstNotNullOfOrNull { pattern ->
            runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = UtcTimeZone
                }.parse(value)
            }.getOrNull()
        } ?: return null
        return SimpleDateFormat("MMM d, hh:mm a", Locale.US).format(parsed)
    }

    private fun sendEffect(effect: WalletDetailUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private data class WalletDetailDateRange(
        val startDate: String,
        val endDate: String,
    )

    private companion object {
        val UtcTimeZone: TimeZone = TimeZone.getTimeZone("UTC")
        val TransactionDatePatterns = listOf(
            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
            "yyyy-MM-dd'T'HH:mm:ssXXX",
            "yyyy-MM-dd HH:mm:ss",
        )
        const val DataChangeDebounceMillis = 250L
        const val RecentTransactionLimit = 5
        const val RecentTransactionLookbackMonths = 12
    }
}
