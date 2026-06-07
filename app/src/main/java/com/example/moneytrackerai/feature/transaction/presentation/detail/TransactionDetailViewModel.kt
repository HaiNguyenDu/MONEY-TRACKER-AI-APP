package com.example.moneytrackerai.feature.transaction.presentation.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.event.AppDataChangeBus
import com.example.moneytrackerai.core.event.AppDataChangeEvent
import com.example.moneytrackerai.core.navigation.AppRoute
import com.example.moneytrackerai.feature.transaction.domain.model.Transaction
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionItem
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.transaction.domain.usecase.DeleteTransactionUseCase
import com.example.moneytrackerai.feature.transaction.domain.usecase.GetTransactionDetailUseCase
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone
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
class TransactionDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getTransactionDetailUseCase: GetTransactionDetailUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val appDataChangeBus: AppDataChangeBus,
) : ViewModel() {

    private val transactionId: String = savedStateHandle
        .get<String>(AppRoute.TransactionDetail.TransactionIdArg)
        .orEmpty()

    private val _uiState = MutableStateFlow(TransactionDetailUiState(transactionId = transactionId))
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<TransactionDetailUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    init {
        observeDataChanges()
        loadTransaction()
    }

    fun onEvent(event: TransactionDetailUiEvent) {
        when (event) {
            TransactionDetailUiEvent.OnBackClick -> sendEffect(TransactionDetailUiEffect.NavigateBack)
            TransactionDetailUiEvent.OnEditClick -> {
                sendEffect(TransactionDetailUiEffect.NavigateToEditTransaction(transactionId))
            }
            TransactionDetailUiEvent.OnRetryClick -> loadTransaction()
            TransactionDetailUiEvent.OnDeleteClick -> {
                _uiState.update { it.copy(showDeleteConfirmation = true) }
            }
            TransactionDetailUiEvent.OnConfirmDeleteClick -> deleteTransaction()
            TransactionDetailUiEvent.OnDismissDeleteDialog -> {
                _uiState.update { it.copy(showDeleteConfirmation = false) }
            }
            TransactionDetailUiEvent.OnViewBillClick -> {
                val url = _uiState.value.transaction?.imageUrls?.firstOrNull()
                if (url.isNullOrBlank()) {
                    sendEffect(TransactionDetailUiEffect.ShowErrorMessage(UiMessage.TransactionNoBillImage))
                } else {
                    sendEffect(TransactionDetailUiEffect.OpenImage(url))
                }
            }
            TransactionDetailUiEvent.OnAskAiClick -> {
                sendEffect(TransactionDetailUiEffect.NavigateToAiChat(transactionId))
            }
        }
    }

    private fun loadTransaction() {
        if (transactionId.isBlank()) {
            _uiState.update {
                it.copy(isLoading = false, error = AppError.NotFound(), transaction = null)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            when (val result = getTransactionDetailUseCase(transactionId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = null,
                            transaction = result.data.toUiModel(),
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isLoading = false, error = result.error, transaction = null)
                    }
                }
            }
        }
    }

    @OptIn(FlowPreview::class)
    private fun observeDataChanges() {
        appDataChangeBus.events
            .filter { event ->
                event is AppDataChangeEvent.TransactionChanged &&
                    !uiState.value.isDeleting &&
                    (event.transactionId == null || event.transactionId == transactionId)
            }
            .debounce(DataChangeDebounceMillis)
            .onEach { loadTransaction() }
            .launchIn(viewModelScope)
    }

    private fun deleteTransaction() {
        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val result = deleteTransactionUseCase(transactionId)) {
                is AppResult.Success -> {
                    _uiState.update {
                        it.copy(isDeleting = false, showDeleteConfirmation = false)
                    }
                    sendEffect(TransactionDetailUiEffect.TransactionDeleted)
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(isDeleting = false, showDeleteConfirmation = false)
                    }
                    sendEffect(TransactionDetailUiEffect.ShowErrorMessage(UiMessage.TransactionDeleteFailed))
                }
            }
        }
    }

    private fun sendEffect(effect: TransactionDetailUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private companion object {
        const val DataChangeDebounceMillis = 250L
    }
}

private fun Transaction.toUiModel(): TransactionDetailUiModel {
    val currency = currencyCode.ifBlank { "VND" }
    val absoluteAmount = amount.abs()
    val itemsTotal = items.fold(BigDecimal.ZERO) { acc, item -> acc + item.amount.abs() }
    val dateParts = occurredAt.toDateParts()
    val createdParts = createdAt.toDateParts()
    val updatedParts = updatedAt.toDateParts()
    val isExpense = type == TransactionType.Expense
    val sign = if (isExpense) "-" else "+"

    return TransactionDetailUiModel(
        id = id,
        title = title.ifBlank { categoryName ?: "Transaction" },
        description = description,
        type = type,
        amountText = absoluteAmount.formatMoney(currency),
        signedAmountText = "$sign ${absoluteAmount.formatMoney(currency)}",
        currencyCode = currency,
        dateText = dateParts.dateText,
        timeText = dateParts.timeText,
        dateTimeText = dateParts.dateTimeText,
        walletName = walletName ?: "Unknown wallet",
        walletTypeKey = walletType ?: WalletType.Cash.key,
        categoryName = categoryName ?: "Uncategorized",
        categoryIconKey = categoryIcon,
        note = note ?: description,
        imageUrls = imageUrls,
        isAiDetection = isAiDetection,
        isExcludedFromReport = isExcludedFromReport,
        items = items.map { it.toUiModel(currency) },
        itemsTotalText = itemsTotal.formatMoney(currency),
        isItemsTotalMismatch = items.isNotEmpty() && itemsTotal.compareTo(absoluteAmount) != 0,
        location = location?.let {
            TransactionDetailLocationUiModel(
                id = locationId ?: it.id,
                placeId = placeId,
                name = it.name,
                address = it.address,
                latitude = it.latitude,
                longitude = it.longitude,
            )
        },
        createdAtText = createdParts.dateTimeText,
        updatedAtText = updatedParts.dateTimeText.takeIf { updatedAt != null },
    )
}

private fun TransactionItem.toUiModel(defaultCurrencyCode: String): TransactionItemDetailUiModel {
    val currency = currencyCode.ifBlank { defaultCurrencyCode }
    return TransactionItemDetailUiModel(
        id = id.ifBlank { name },
        name = name.ifBlank { "Item" },
        quantityText = quantity.normalizedText(),
        unitPriceText = unitPrice.takeIf { it > BigDecimal.ZERO }?.formatMoney(currency),
        amountText = amount.abs().formatMoney(currency),
        categoryName = categoryName,
        isAiDetection = isAiDetection,
        isAutoGenerated = isAutoGenerated,
    )
}

private fun BigDecimal.formatMoney(currencyCode: String): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
        maximumFractionDigits = if (stripTrailingZeros().scale() > 0) 2 else 0
        minimumFractionDigits = 0
    }
    return "${formatter.format(this)} $currencyCode"
}

private fun BigDecimal.normalizedText(): String {
    return stripTrailingZeros().toPlainString()
}

private data class DateParts(
    val dateText: String,
    val timeText: String,
    val dateTimeText: String,
)

private fun String?.toDateParts(): DateParts {
    val date = parseBackendDate(this)
    if (date == null) {
        return DateParts(
            dateText = "--",
            timeText = "--",
            dateTimeText = "--",
        )
    }
    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.US)
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    return DateParts(
        dateText = dateFormat.format(date),
        timeText = timeFormat.format(date),
        dateTimeText = "${dateFormat.format(date)}, ${timeFormat.format(date)}",
    )
}

private fun parseBackendDate(value: String?): java.util.Date? {
    val cleaned = value?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd",
    )
    return patterns.firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(cleaned)
        }.getOrNull()
    }
}
