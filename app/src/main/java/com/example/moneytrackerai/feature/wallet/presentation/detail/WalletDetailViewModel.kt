package com.example.moneytrackerai.feature.wallet.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.navigation.AppRoute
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
class WalletDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getWalletDetailUseCase: GetWalletDetailUseCase,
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
                    val wallet = result.data.toUiModel()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            wallet = wallet,
                            stats = mockStats(wallet.currencyCode),
                            recentTransactions = mockRecentTransactions(wallet.currencyCode),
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

    private fun mockStats(currencyCode: String): List<WalletDetailStatUiModel> {
        val income = BigDecimal("2450")
        val expense = BigDecimal("1280")
        val net = income - expense
        return listOf(
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Income,
                label = "Income",
                value = "+${income.formatMoney(currencyCode)}",
            ),
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Expense,
                label = "Expense",
                value = "-${expense.formatMoney(currencyCode)}",
            ),
            WalletDetailStatUiModel(
                type = WalletDetailStatType.Net,
                label = "Net",
                value = "+${net.formatMoney(currencyCode)}",
            ),
        )
    }

    private fun mockRecentTransactions(currencyCode: String): List<WalletRecentTransactionUiModel> {
        return listOf(
            WalletRecentTransactionUiModel(
                id = "mock-grocery",
                title = "Grocery Store",
                subtitle = "Food & Drinks - Today",
                amount = "-${BigDecimal("124.50").formatMoney(currencyCode)}",
                type = WalletTransactionType.Expense,
                iconKey = "food_and_drinks",
            ),
            WalletRecentTransactionUiModel(
                id = "mock-salary",
                title = "Salary",
                subtitle = "Income - Yesterday",
                amount = "+${BigDecimal("4250").formatMoney(currencyCode)}",
                type = WalletTransactionType.Income,
                iconKey = "salary",
            ),
            WalletRecentTransactionUiModel(
                id = "mock-uber",
                title = "Uber",
                subtitle = "Transport - Nov 10",
                amount = "-${BigDecimal("24").formatMoney(currencyCode)}",
                type = WalletTransactionType.Expense,
                iconKey = "transportation",
            ),
        )
    }

    private fun BigDecimal.formatMoney(currencyCode: String): String {
        val normalizedCode = currencyCode.uppercase(Locale.US)
        val isVND = normalizedCode == "VND"
        val fractionDigits = if (isVND) 0 else 2
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = fractionDigits
            maximumFractionDigits = fractionDigits
        }
        val scaled = setScale(fractionDigits, RoundingMode.HALF_UP)
        return when (normalizedCode) {
            "USD" -> "$${formatter.format(scaled)}"
            "VND" -> "${formatter.format(scaled)} VND"
            else -> "${formatter.format(scaled)} $normalizedCode"
        }
    }

    private fun sendEffect(effect: WalletDetailUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private companion object {
        const val DataChangeDebounceMillis = 250L
    }
}
