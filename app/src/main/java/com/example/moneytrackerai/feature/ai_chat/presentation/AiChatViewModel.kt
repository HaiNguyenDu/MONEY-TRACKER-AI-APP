package com.example.moneytrackerai.feature.ai_chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.ConfirmAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.ConfirmAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetLocalAiDraftStatesUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetLatestAiConversationUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.GetOlderAiConversationMessagesUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.RejectAiBudgetDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.RejectAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.SaveLocalAiDraftStateUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.SendAiChatUploadUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.SendAiChatMessageUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.ScanBillWithAiUseCase
import com.example.moneytrackerai.feature.ai_chat.domain.usecase.UpdateAiTransactionDraftUseCase
import com.example.moneytrackerai.feature.category.domain.usecase.GetCategoriesUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportByCategoryUseCase
import com.example.moneytrackerai.feature.report.domain.usecase.GetReportOverviewUseCase
import com.example.moneytrackerai.feature.upload.domain.usecase.UploadBillImageUseCase
import com.example.moneytrackerai.shared.component.UiMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import java.math.BigDecimal
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class AiChatViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val getLatestAiConversationUseCase: GetLatestAiConversationUseCase,
    private val getOlderAiConversationMessagesUseCase: GetOlderAiConversationMessagesUseCase,
    private val getLocalAiDraftStatesUseCase: GetLocalAiDraftStatesUseCase,
    private val saveLocalAiDraftStateUseCase: SaveLocalAiDraftStateUseCase,
    private val sendAiChatMessageUseCase: SendAiChatMessageUseCase,
    private val sendAiChatUploadUseCase: SendAiChatUploadUseCase,
    private val uploadBillImageUseCase: UploadBillImageUseCase,
    private val updateAiTransactionDraftUseCase: UpdateAiTransactionDraftUseCase,
    private val scanBillWithAiUseCase: ScanBillWithAiUseCase,
    private val confirmAiTransactionDraftUseCase: ConfirmAiTransactionDraftUseCase,
    private val rejectAiTransactionDraftUseCase: RejectAiTransactionDraftUseCase,
    private val confirmAiBudgetDraftUseCase: ConfirmAiBudgetDraftUseCase,
    private val rejectAiBudgetDraftUseCase: RejectAiBudgetDraftUseCase,
    private val getReportOverviewUseCase: GetReportOverviewUseCase,
    private val getReportByCategoryUseCase: GetReportByCategoryUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val appPreferencesDataStore: AppPreferencesDataStore,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState = _uiState.asStateFlow()

    private val _effect = Channel<AiChatUiEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()
    private val messageEnricher = AiChatMessageEnricher(
        getCategoriesUseCase = getCategoriesUseCase,
        getReportOverviewUseCase = getReportOverviewUseCase,
        getReportByCategoryUseCase = getReportByCategoryUseCase,
        appPreferencesDataStore = appPreferencesDataStore,
    )
    private var activeBillScanUri: String? = null

    init {
        restoreLatestConversation()
    }

    fun onEvent(event: AiChatUiEvent) {
        when (event) {
            AiChatUiEvent.OnBackClick -> sendEffect(AiChatUiEffect.NavigateBack)
            AiChatUiEvent.OnMenuClick -> {
                sendEffect(AiChatUiEffect.ShowMessage(UiMessage.AiChatHistoryComingSoon))
            }
            is AiChatUiEvent.OnInputChanged -> {
                _uiState.update { it.copy(inputText = event.value, errorMessage = null) }
            }
            AiChatUiEvent.OnSendClick -> sendMessage(_uiState.value.inputText)
            is AiChatUiEvent.OnSuggestionClick -> {
                if (event.value.isBillScanRequest()) {
                    sendEffect(AiChatUiEffect.OpenImagePicker)
                } else {
                    sendMessage(event.value)
                }
            }
            is AiChatUiEvent.OnSuggestedOptionClick -> sendMessage(event.option.name)
            AiChatUiEvent.OnAttachBillClick -> sendEffect(AiChatUiEffect.OpenImagePicker)
            AiChatUiEvent.OnAttachImageClick -> sendEffect(AiChatUiEffect.OpenImagePicker)
            is AiChatUiEvent.OnImagePicked -> {
                handlePendingBillImage(event.uri.toString())
            }
            is AiChatUiEvent.OnBillImagePicked -> {
                handlePendingBillImage(event.uri.toString())
            }
            is AiChatUiEvent.PendingBillImageReceived -> handlePendingBillImage(event.uriString)
            is AiChatUiEvent.OnConfirmDraftClick -> confirmDraft(event.draftId)
            is AiChatUiEvent.OnRejectDraftClick -> rejectDraft(event.draftId)
            is AiChatUiEvent.OnEditDraftClick -> {
                _uiState.update {
                    it.copy(
                        reviewingTransactionDraftId = event.draftId,
                        transactionDraftReviewError = null,
                    )
                }
            }
            is AiChatUiEvent.OnViewTransactionClick -> {
                if (event.transactionId.isNotBlank()) {
                    sendEffect(AiChatUiEffect.NavigateToTransactionDetail(event.transactionId))
                }
            }
            is AiChatUiEvent.OnTransactionDraftReviewSave -> updateTransactionDraft(event)
            AiChatUiEvent.OnDismissTransactionDraftReview -> {
                _uiState.update {
                    it.copy(
                        reviewingTransactionDraftId = null,
                        transactionDraftReviewError = null,
                    )
                }
            }
            is AiChatUiEvent.OnConfirmBudgetDraftClick -> confirmBudgetDraft(event.draftId)
            is AiChatUiEvent.OnRejectBudgetDraftClick -> rejectBudgetDraft(event.draftId)
            is AiChatUiEvent.OnEditBudgetDraftClick -> {
                _uiState.update { it.copy(reviewingBudgetDraftId = event.draftId) }
                sendEffect(AiChatUiEffect.OpenBudgetDraftReview(event.draftId))
            }
            is AiChatUiEvent.OnViewBudgetClick -> {
                if (event.budgetId.isNotBlank()) {
                    sendEffect(AiChatUiEffect.NavigateToBudgetDetail(event.budgetId))
                }
            }
            is AiChatUiEvent.OnBudgetDraftReviewSave -> {
                _uiState.update { it.copy(reviewingBudgetDraftId = null) }
                confirmBudgetDraft(
                    draftId = event.draftId,
                    override = ConfirmAiBudgetDraftOverride(
                        categoryId = event.categoryId,
                        amount = event.amount.trim().takeIf { it.isNotEmpty() },
                        startDate = event.startDate,
                        endDate = event.endDate,
                        name = event.name.trim().takeIf { it.isNotEmpty() },
                        periodType = event.periodType,
                        currencyCode = event.currencyCode,
                    ),
                )
            }
            AiChatUiEvent.OnDismissBudgetDraftReview -> {
                _uiState.update { it.copy(reviewingBudgetDraftId = null) }
            }
            AiChatUiEvent.OnNewChatClick -> {
                _uiState.update {
                    it.copy(
                        conversationId = null,
                        inputText = "",
                        isRestoringHistory = false,
                        isSending = false,
                        isUploadingBill = false,
                        isLoadingOlderMessages = false,
                        hasMoreBefore = false,
                        oldestCursorCreatedAt = null,
                        oldestCursorId = null,
                        lastPrependedCount = 0,
                        messages = emptyList(),
                        errorMessage = null,
                        pendingConfirmDraftId = null,
                        confirmingDraftIds = emptySet(),
                        rejectingDraftIds = emptySet(),
                        rejectedDraftIds = emptySet(),
                        confirmedDraftIds = emptySet(),
                        confirmingBudgetDraftIds = emptySet(),
                        rejectingBudgetDraftIds = emptySet(),
                        rejectedBudgetDraftIds = emptySet(),
                        confirmedBudgetDraftIds = emptySet(),
                        reviewingBudgetDraftId = null,
                        savingTransactionDraftIds = emptySet(),
                        reviewingTransactionDraftId = null,
                        transactionDraftReviewError = null,
                    )
                }
            }
            AiChatUiEvent.OnHistoryClick -> {
                sendEffect(AiChatUiEffect.ShowMessage(UiMessage.AiChatHistoryComingSoon))
            }
            AiChatUiEvent.OnRetryRestoreHistory -> restoreLatestConversation()
            AiChatUiEvent.OnLoadOlderMessages -> loadOlderMessages()
            AiChatUiEvent.OnOlderMessagesScrollHandled -> {
                _uiState.update { it.copy(lastPrependedCount = 0) }
            }
            AiChatUiEvent.OnRetryClick -> {
                val lastUserMessage = _uiState.value.messages
                    .lastOrNull { it.role == AiChatMessageUiRole.User }
                    ?.text
                if (!lastUserMessage.isNullOrBlank()) {
                    sendMessage(lastUserMessage)
                }
            }
            is AiChatUiEvent.OnRetryMessage -> {
                retryMessage(event.messageId)
            }
            AiChatUiEvent.OnDismissError -> {
                _uiState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun restoreLatestConversation() {
        _uiState.update {
            it.copy(
                isRestoringHistory = true,
                isLoadingOlderMessages = false,
                lastPrependedCount = 0,
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (val result = getLatestAiConversationUseCase(limit = HistoryPageSize)) {
                is AppResult.Success -> {
                    val localDraftStates = getLocalAiDraftStatesUseCase()
                    val restoredMessages = result.data.messages
                        .map { it.toUiModel() }
                        .resolveUserImageUrlsFromDrafts()
                        .applyLocalDraftStates(localDraftStates)
                        .let { messageEnricher.localizeCategoryLabels(it) }
                        .let { messageEnricher.enrichBudgetDraftSpending(it) }
                    val confirmedDraftIds = restoredMessages.draftIdsWithStatus(AiDraftStatusUiModel.Confirmed)
                    val rejectedDraftIds = restoredMessages.draftIdsWithStatus(AiDraftStatusUiModel.Rejected)
                    val confirmedBudgetDraftIds = restoredMessages.budgetDraftIdsWithStatus(AiDraftStatusUiModel.Confirmed)
                    val rejectedBudgetDraftIds = restoredMessages.budgetDraftIdsWithStatus(AiDraftStatusUiModel.Rejected)
                    _uiState.update { current ->
                        if (current.messages.isNotEmpty() || current.isSending) {
                            current.copy(isRestoringHistory = false)
                        } else {
                            current.copy(
                                conversationId = result.data.conversation?.id,
                                messages = restoredMessages,
                                isRestoringHistory = false,
                                isLoadingOlderMessages = false,
                                hasMoreBefore = result.data.hasMoreBefore,
                                oldestCursorCreatedAt = result.data.oldestCursor?.createdAt,
                                oldestCursorId = result.data.oldestCursor?.id,
                                lastPrependedCount = 0,
                                scrollToBottomRequest = current.scrollToBottomRequest + 1,
                                errorMessage = null,
                                confirmingDraftIds = emptySet(),
                                rejectingDraftIds = emptySet(),
                                confirmedDraftIds = confirmedDraftIds,
                                rejectedDraftIds = rejectedDraftIds,
                                confirmingBudgetDraftIds = emptySet(),
                                rejectingBudgetDraftIds = emptySet(),
                                confirmedBudgetDraftIds = confirmedBudgetDraftIds,
                                rejectedBudgetDraftIds = rejectedBudgetDraftIds,
                            )
                        }
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isRestoringHistory = false,
                            isLoadingOlderMessages = false,
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatNetworkRetry,
                            type = AppNotificationType.Warning,
                        )
                    )
                }
            }
        }
    }

    private fun sendMessage(rawMessage: String) {
        val message = rawMessage.trim()
        if (message.isBlank() || _uiState.value.isSending) return

        val userMessage = AiChatMessageUiModel(
            id = UUID.randomUUID().toString(),
            role = AiChatMessageUiRole.User,
            text = message,
            createdAtText = "",
            type = AiChatMessageUiType.Text,
        )
        val loadingMessage = AiChatMessageUiModel(
            id = LoadingMessageId,
            role = AiChatMessageUiRole.Assistant,
            text = "",
            createdAtText = "",
            type = AiChatMessageUiType.Loading,
        )

        val conversationId = _uiState.value.conversationId
        _uiState.update { current ->
            current.copy(
                inputText = "",
                isSending = true,
                errorMessage = null,
                lastPrependedCount = 0,
                scrollToBottomRequest = current.scrollToBottomRequest + 1,
                messages = current.messages + userMessage + loadingMessage,
            )
        }

        viewModelScope.launch {
            when (
                val result = sendAiChatMessageUseCase(
                    message = message,
                    conversationId = conversationId,
                    timezone = TimeZone.getDefault().id.ifBlank { DefaultTimezone },
                    locale = messageEnricher.currentBackendLocale(),
                )
            ) {
                is AppResult.Success -> {
                    val reply = messageEnricher.enrichBudgetDraftSpending(
                        messageEnricher.localizeCategoryLabels(result.data.toUiModel()),
                    )
                    _uiState.update { current ->
                        current.copy(
                            conversationId = result.data.conversationId ?: current.conversationId,
                            isSending = false,
                            scrollToBottomRequest = current.scrollToBottomRequest + 1,
                            messages = current.messages
                                .filterNot { it.id == LoadingMessageId } + reply,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { current ->
                        current.copy(
                            isSending = false,
                            scrollToBottomRequest = current.scrollToBottomRequest + 1,
                            messages = current.messages
                                .filterNot { it.id == LoadingMessageId } + errorMessageUiModel(),
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatSendFailed,
                            type = AppNotificationType.Error,
                        )
                    )
                }
            }
        }
    }

    private fun loadOlderMessages() {
        val currentState = _uiState.value
        val conversationId = currentState.conversationId?.takeIf { it.isNotBlank() } ?: return
        val beforeCreatedAt = currentState.oldestCursorCreatedAt?.takeIf { it.isNotBlank() } ?: return
        val beforeId = currentState.oldestCursorId?.takeIf { it.isNotBlank() } ?: return
        if (
            !currentState.hasMoreBefore ||
            currentState.isLoadingOlderMessages ||
            currentState.isRestoringHistory
        ) {
            return
        }

        _uiState.update {
            it.copy(
                isLoadingOlderMessages = true,
                errorMessage = null,
            )
        }

        viewModelScope.launch {
            when (
                val result = getOlderAiConversationMessagesUseCase(
                    conversationId = conversationId,
                    limit = HistoryPageSize,
                    beforeCreatedAt = beforeCreatedAt,
                    beforeId = beforeId,
                )
            ) {
                is AppResult.Success -> {
                    val localDraftStates = getLocalAiDraftStatesUseCase()
                    val olderMessages = result.data.messages
                        .map { it.toUiModel() }
                        .applyLocalDraftStates(localDraftStates)
                        .let { messageEnricher.localizeCategoryLabels(it) }
                        .let { messageEnricher.enrichBudgetDraftSpending(it) }
                    _uiState.update { current ->
                        val existingIds = current.messages.map { it.id }.toSet()
                        val newOlderMessages = olderMessages.filterNot { it.id in existingIds }
                        val mergedMessages = (newOlderMessages + current.messages)
                            .resolveUserImageUrlsFromDrafts()
                        current.copy(
                            messages = mergedMessages,
                            isLoadingOlderMessages = false,
                            hasMoreBefore = result.data.hasMoreBefore,
                            oldestCursorCreatedAt = result.data.oldestCursor?.createdAt,
                            oldestCursorId = result.data.oldestCursor?.id,
                            lastPrependedCount = newOlderMessages.size,
                            confirmedDraftIds = mergedMessages.draftIdsWithStatus(AiDraftStatusUiModel.Confirmed),
                            rejectedDraftIds = mergedMessages.draftIdsWithStatus(AiDraftStatusUiModel.Rejected),
                            confirmedBudgetDraftIds = mergedMessages.budgetDraftIdsWithStatus(AiDraftStatusUiModel.Confirmed),
                            rejectedBudgetDraftIds = mergedMessages.budgetDraftIdsWithStatus(AiDraftStatusUiModel.Rejected),
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingOlderMessages = false,
                            lastPrependedCount = 0,
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatNetworkRetry,
                            type = AppNotificationType.Warning,
                        )
                    )
                }
            }
        }
    }

    private fun confirmDraft(draftId: String) {
        val currentState = _uiState.value
        if (draftId.isBlank()) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftIdMissing,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }
        if (
            currentState.confirmingDraftIds.contains(draftId) ||
            currentState.confirmedDraftIds.contains(draftId) ||
            currentState.rejectedDraftIds.contains(draftId)
        ) {
            return
        }
        val draftState = currentState.messages.firstDraftState(draftId)
        if (draftState?.status != AiDraftStatusUiModel.Pending || !draftState.canConfirm) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftAlreadyHandled,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }

        _uiState.update { current ->
            current.copy(
                pendingConfirmDraftId = draftId,
                confirmingDraftIds = current.confirmingDraftIds + draftId,
            )
        }

        viewModelScope.launch {
            when (val result = confirmAiTransactionDraftUseCase(draftId)) {
                is AppResult.Success -> {
                    val timestamp = currentIsoTimestamp()
                    val confirmedState = AiDraftStateUiModel(
                        draftId = draftId,
                        status = AiDraftStatusUiModel.Confirmed,
                        transactionId = result.data.transactionId,
                        budgetId = null,
                        confirmedAt = timestamp,
                        rejectedAt = null,
                        updatedAt = timestamp,
                        canConfirm = false,
                        canReject = false,
                    )
                    saveLocalAiDraftStateUseCase(confirmedState.toDomain())
                    _uiState.update { current ->
                        current.copy(
                            pendingConfirmDraftId = null,
                            confirmingDraftIds = current.confirmingDraftIds - draftId,
                            confirmedDraftIds = current.confirmedDraftIds + draftId,
                            rejectedDraftIds = current.rejectedDraftIds - draftId,
                            messages = current.messages.updateDraftState(
                                draftId = draftId,
                                newState = confirmedState,
                            ),
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatDraftConfirmed,
                            type = AppNotificationType.Success,
                        )
                    )
                    result.data.transactionId?.takeIf { it.isNotBlank() }?.let { transactionId ->
                        sendEffect(AiChatUiEffect.NavigateToTransactionDetail(transactionId))
                    }
                }
                is AppResult.Error -> {
                    val feedback = result.error.toConfirmDraftFeedback()
                    if (feedback.message == UiMessage.AiChatDraftAlreadyHandled) {
                        markDraftStatusUnavailable(draftId)
                    }
                    _uiState.update { current ->
                        current.copy(
                            pendingConfirmDraftId = null,
                            confirmingDraftIds = current.confirmingDraftIds - draftId,
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = feedback.message,
                            type = feedback.type,
                        )
                    )
                }
            }
        }
    }

    private fun rejectDraft(draftId: String) {
        val currentState = _uiState.value
        if (
            draftId.isBlank() ||
            currentState.rejectingDraftIds.contains(draftId) ||
            currentState.confirmedDraftIds.contains(draftId) ||
            currentState.rejectedDraftIds.contains(draftId)
        ) {
            return
        }
        val draftState = currentState.messages.firstDraftState(draftId)
        if (draftState?.status != AiDraftStatusUiModel.Pending || !draftState.canReject) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftCannotReject,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }
        _uiState.update { current ->
            current.copy(rejectingDraftIds = current.rejectingDraftIds + draftId)
        }

        viewModelScope.launch {
            when (rejectAiTransactionDraftUseCase(draftId)) {
                is AppResult.Success -> {
                    val timestamp = currentIsoTimestamp()
                    val rejectedState = AiDraftStateUiModel(
                        draftId = draftId,
                        status = AiDraftStatusUiModel.Rejected,
                        transactionId = null,
                        budgetId = null,
                        confirmedAt = null,
                        rejectedAt = timestamp,
                        updatedAt = timestamp,
                        canConfirm = false,
                        canReject = false,
                    )
                    saveLocalAiDraftStateUseCase(rejectedState.toDomain())
                    _uiState.update { current ->
                        current.copy(
                            rejectingDraftIds = current.rejectingDraftIds - draftId,
                            rejectedDraftIds = current.rejectedDraftIds + draftId,
                            confirmedDraftIds = current.confirmedDraftIds - draftId,
                            messages = current.messages.updateDraftState(
                                draftId = draftId,
                                newState = rejectedState,
                            ),
                        )
                    }
                    sendEffect(AiChatUiEffect.ShowMessage(UiMessage.AiChatDraftRejected))
                }
                is AppResult.Error -> {
                    markDraftStatusUnavailable(draftId)
                    _uiState.update { current ->
                        current.copy(rejectingDraftIds = current.rejectingDraftIds - draftId)
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatDraftRejectFailed,
                            type = AppNotificationType.Error,
                        )
                    )
                }
            }
        }
    }

    private fun updateTransactionDraft(event: AiChatUiEvent.OnTransactionDraftReviewSave) {
        val draftId = event.draftId.trim()
        if (draftId.isBlank()) return
        if (_uiState.value.savingTransactionDraftIds.contains(draftId)) return
        if (event.title.isBlank()) {
            _uiState.update { it.copy(transactionDraftReviewError = "Title is required.") }
            return
        }
        if ((event.amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO) <= BigDecimal.ZERO) {
            _uiState.update { it.copy(transactionDraftReviewError = "Amount must be greater than 0.") }
            return
        }
        _uiState.update { current ->
            current.copy(
                savingTransactionDraftIds = current.savingTransactionDraftIds + draftId,
                transactionDraftReviewError = null,
            )
        }
        viewModelScope.launch {
            when (
                val result = updateAiTransactionDraftUseCase(
                    draftId = draftId,
                    override = UpdateAiTransactionDraftOverride(
                        walletId = event.walletId,
                        categoryId = event.categoryId,
                        title = event.title,
                        merchantName = event.title,
                        amount = event.amount,
                        currencyCode = event.currencyCode,
                        transactionDate = event.transactionDate,
                        note = event.note,
                        location = null,
                    ),
                )
            ) {
                is AppResult.Success -> {
                    val updated = messageEnricher.localizeCategoryLabels(result.data.toUiModel())
                    _uiState.update { current ->
                        current.copy(
                            savingTransactionDraftIds = current.savingTransactionDraftIds - draftId,
                            reviewingTransactionDraftId = null,
                            transactionDraftReviewError = null,
                            messages = current.messages.map { message ->
                                if (message.draftId == draftId || message.draftState?.draftId == draftId) {
                                    message.copy(
                                        text = updated.text.ifBlank { message.text },
                                        draftTransaction = updated.draftTransaction ?: message.draftTransaction,
                                        draftId = updated.draftId ?: message.draftId,
                                        draftState = updated.draftState ?: message.draftState,
                                        status = updated.status,
                                        warnings = updated.warnings,
                                    )
                                } else {
                                    message
                                }
                            },
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatDraftUpdated,
                            type = AppNotificationType.Success,
                        )
                    )
                }
                is AppResult.Error -> {
                    _uiState.update { current ->
                        current.copy(
                            savingTransactionDraftIds = current.savingTransactionDraftIds - draftId,
                            transactionDraftReviewError = result.error.toPlainMessage(
                                fallback = "Unable to update this draft."
                            ),
                        )
                    }
                }
            }
        }
    }

    private fun confirmBudgetDraft(
        draftId: String,
        override: ConfirmAiBudgetDraftOverride = ConfirmAiBudgetDraftOverride(),
    ) {
        val currentState = _uiState.value
        if (draftId.isBlank()) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftIdMissing,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }
        if (
            currentState.confirmingBudgetDraftIds.contains(draftId) ||
            currentState.confirmedBudgetDraftIds.contains(draftId) ||
            currentState.rejectedBudgetDraftIds.contains(draftId)
        ) {
            return
        }
        val draftState = currentState.messages.firstBudgetDraftState(draftId)
        if (draftState?.status != AiDraftStatusUiModel.Pending || !draftState.canConfirm) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftAlreadyHandled,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }

        _uiState.update { current ->
            current.copy(confirmingBudgetDraftIds = current.confirmingBudgetDraftIds + draftId)
        }

        viewModelScope.launch {
            when (val result = confirmAiBudgetDraftUseCase(draftId, override)) {
                is AppResult.Success -> {
                    val timestamp = currentIsoTimestamp()
                    val confirmedState = AiDraftStateUiModel(
                        draftId = draftId,
                        status = AiDraftStatusUiModel.Confirmed,
                        transactionId = null,
                        budgetId = result.data.budgetId,
                        confirmedAt = timestamp,
                        rejectedAt = null,
                        updatedAt = timestamp,
                        canConfirm = false,
                        canReject = false,
                    )
                    saveLocalAiDraftStateUseCase(confirmedState.toDomain().asBudgetLocalState())
                    _uiState.update { current ->
                        current.copy(
                            confirmingBudgetDraftIds = current.confirmingBudgetDraftIds - draftId,
                            confirmedBudgetDraftIds = current.confirmedBudgetDraftIds + draftId,
                            rejectedBudgetDraftIds = current.rejectedBudgetDraftIds - draftId,
                            messages = current.messages.updateDraftState(
                                draftId = draftId,
                                newState = confirmedState,
                            ),
                        )
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatBudgetDraftConfirmed,
                            type = AppNotificationType.Success,
                        )
                    )
                    result.data.budgetId?.takeIf { it.isNotBlank() }?.let { budgetId ->
                        sendEffect(AiChatUiEffect.NavigateToBudgetDetail(budgetId))
                    }
                }
                is AppResult.Error -> {
                    val feedback = result.error.toConfirmBudgetDraftFeedback()
                    if (feedback.message == UiMessage.AiChatDraftAlreadyHandled) {
                        markDraftStatusUnavailable(draftId)
                    }
                    _uiState.update { current ->
                        current.copy(confirmingBudgetDraftIds = current.confirmingBudgetDraftIds - draftId)
                    }
                    sendEffect(AiChatUiEffect.ShowMessage(message = feedback.message, type = feedback.type))
                }
            }
        }
    }

    private fun rejectBudgetDraft(draftId: String) {
        val currentState = _uiState.value
        if (
            draftId.isBlank() ||
            currentState.rejectingBudgetDraftIds.contains(draftId) ||
            currentState.confirmedBudgetDraftIds.contains(draftId) ||
            currentState.rejectedBudgetDraftIds.contains(draftId)
        ) {
            return
        }
        val draftState = currentState.messages.firstBudgetDraftState(draftId)
        if (draftState?.status != AiDraftStatusUiModel.Pending || !draftState.canReject) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatDraftCannotReject,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }
        _uiState.update { current ->
            current.copy(rejectingBudgetDraftIds = current.rejectingBudgetDraftIds + draftId)
        }

        viewModelScope.launch {
            when (rejectAiBudgetDraftUseCase(draftId)) {
                is AppResult.Success -> {
                    val timestamp = currentIsoTimestamp()
                    val rejectedState = AiDraftStateUiModel(
                        draftId = draftId,
                        status = AiDraftStatusUiModel.Rejected,
                        transactionId = null,
                        budgetId = null,
                        confirmedAt = null,
                        rejectedAt = timestamp,
                        updatedAt = timestamp,
                        canConfirm = false,
                        canReject = false,
                    )
                    saveLocalAiDraftStateUseCase(rejectedState.toDomain().asBudgetLocalState())
                    _uiState.update { current ->
                        current.copy(
                            rejectingBudgetDraftIds = current.rejectingBudgetDraftIds - draftId,
                            rejectedBudgetDraftIds = current.rejectedBudgetDraftIds + draftId,
                            confirmedBudgetDraftIds = current.confirmedBudgetDraftIds - draftId,
                            messages = current.messages.updateDraftState(
                                draftId = draftId,
                                newState = rejectedState,
                            ),
                        )
                    }
                    sendEffect(AiChatUiEffect.ShowMessage(UiMessage.AiChatBudgetDraftRejected))
                }
                is AppResult.Error -> {
                    markDraftStatusUnavailable(draftId)
                    _uiState.update { current ->
                        current.copy(rejectingBudgetDraftIds = current.rejectingBudgetDraftIds - draftId)
                    }
                    sendEffect(
                        AiChatUiEffect.ShowMessage(
                            message = UiMessage.AiChatDraftRejectFailed,
                            type = AppNotificationType.Error,
                        )
                    )
                }
            }
        }
    }

    @Suppress("unused")
    private fun scanBill(uploadId: String, walletId: String?) {
        if (uploadId.isBlank() || _uiState.value.isUploadingBill) return
        val loadingMessage = AiChatMessageUiModel(
            id = LoadingMessageId,
            role = AiChatMessageUiRole.Assistant,
            text = "",
            createdAtText = "",
            type = AiChatMessageUiType.Loading,
        )
        _uiState.update { current ->
            current.copy(
                isUploadingBill = true,
                scrollToBottomRequest = current.scrollToBottomRequest + 1,
                messages = current.messages + loadingMessage,
            )
        }
        viewModelScope.launch {
            when (
                val result = scanBillWithAiUseCase(
                    uploadId = uploadId,
                    walletId = walletId,
                    forceRescan = false,
                    timezone = TimeZone.getDefault().id.ifBlank { DefaultTimezone },
                    locale = messageEnricher.currentBackendLocale(),
                )
            ) {
                is AppResult.Success -> {
                    val reply = messageEnricher.localizeCategoryLabels(result.data.toUiModel())
                    _uiState.update { current ->
                        current.copy(
                            isUploadingBill = false,
                            scrollToBottomRequest = current.scrollToBottomRequest + 1,
                            messages = current.messages.filterNot { it.id == LoadingMessageId } +
                                reply,
                        )
                    }
                }
                is AppResult.Error -> {
                    _uiState.update { current ->
                        current.copy(
                            isUploadingBill = false,
                            messages = current.messages.filterNot { it.id == LoadingMessageId },
                        )
                    }
                    sendEffect(AiChatUiEffect.ShowMessage(UiMessage.AiChatBillScanComingSoon))
                }
            }
        }
    }

    private fun sendEffect(effect: AiChatUiEffect) {
        viewModelScope.launch {
            _effect.send(effect)
        }
    }

    private fun hasHandledPendingImage(uriString: String): Boolean {
        return savedStateHandle.get<ArrayList<String>>(HandledPendingImageUrisKey)
            .orEmpty()
            .contains(uriString)
    }

    private fun markPendingImageHandled(uriString: String) {
        val current = savedStateHandle.get<ArrayList<String>>(HandledPendingImageUrisKey)
            .orEmpty()
        val next = (current + uriString).distinct().takeLast(MaxHandledPendingImageUris)
        savedStateHandle[HandledPendingImageUrisKey] = ArrayList(next)
    }

    private fun handlePendingBillImage(
        uriString: String,
        forceRetry: Boolean = false,
        replaceErrorMessageId: String? = null,
    ) {
        val normalizedUri = uriString.trim()
        if (normalizedUri.isBlank()) return
        if (!forceRetry && hasHandledPendingImage(normalizedUri)) return
        if (activeBillScanUri != null && activeBillScanUri != normalizedUri) {
            sendEffect(
                AiChatUiEffect.ShowMessage(
                    message = UiMessage.AiChatBillScanAlreadyProcessing,
                    type = AppNotificationType.Warning,
                )
            )
            return
        }
        if (!forceRetry) markPendingImageHandled(normalizedUri)
        activeBillScanUri = normalizedUri

        val requestKey = normalizedUri.hashCode().toUInt().toString(16)
        val existingUserImageId = if (forceRetry) {
            _uiState.value.messages
                .lastOrNull { message ->
                    message.type == AiChatMessageUiType.UserImage &&
                        message.localImageUri == normalizedUri
                }
                ?.id
        } else {
            null
        }
        val userImageId = existingUserImageId ?: "local-image-$requestKey-${System.currentTimeMillis()}"
        val progressMessageId = "local-progress-$requestKey-${System.currentTimeMillis()}"
        val userImage = AiChatMessageUiModel(
            id = userImageId,
            role = AiChatMessageUiRole.User,
            text = "",
            createdAtText = "",
            type = AiChatMessageUiType.UserImage,
            localImageUri = normalizedUri,
            uploadStatus = UploadStatusUiModel.Uploading,
        )
        val progress = progressMessageUiModel(
            id = progressMessageId,
            step = AiChatProgressStepUiModel.UploadingImage,
        )
        _uiState.update { current ->
            val messagesWithoutRetryError = if (replaceErrorMessageId != null) {
                current.messages.filterNot { it.id == replaceErrorMessageId }
            } else {
                current.messages
            }
            val messagesWithUserImage = if (existingUserImageId != null) {
                messagesWithoutRetryError.map { message ->
                    if (message.id == existingUserImageId) userImage else message
                }
            } else {
                messagesWithoutRetryError + userImage
            }
            current.copy(
                isUploadingBill = true,
                errorMessage = null,
                lastPrependedCount = 0,
                scrollToBottomRequest = current.scrollToBottomRequest + 1,
                messages = messagesWithUserImage + progress,
            )
        }

        viewModelScope.launch {
            when (val uploadResult = uploadBillImageUseCase(normalizedUri)) {
                is AppResult.Success -> {
                    val uploadId = uploadResult.data.id
                    _uiState.update { current ->
                        current.copy(
                            messages = current.messages.map { message ->
                                when (message.id) {
                                    userImageId -> message.copy(
                                        uploadId = uploadId,
                                        remoteImageUrl = uploadResult.data.url,
                                        uploadStatus = UploadStatusUiModel.Uploaded,
                                    )
                                    progressMessageId -> progressMessageUiModel(
                                        id = progressMessageId,
                                        step = AiChatProgressStepUiModel.ReadingReceipt,
                                    )
                                    else -> message
                                }
                            },
                        )
                    }
                    sendUploadedBillToAiChat(
                        uploadId = uploadId,
                        progressMessageId = progressMessageId,
                        localUri = normalizedUri,
                    )
                }
                is AppResult.Error -> {
                    activeBillScanUri = null
                    _uiState.update { current ->
                        current.copy(
                            isUploadingBill = false,
                            scrollToBottomRequest = current.scrollToBottomRequest + 1,
                            messages = current.messages.mapNotNull { message ->
                                when (message.id) {
                                    userImageId -> message.copy(uploadStatus = UploadStatusUiModel.Failed)
                                    progressMessageId -> errorMessageUiModel(
                                        title = "Upload failed",
                                        message = uploadResult.error.toPlainMessage(
                                            fallback = "Unable to upload this bill image."
                                        ),
                                        retryAction = AiRetryActionUiModel(
                                            type = AiRetryActionTypeUiModel.UploadBillImage,
                                            uriString = normalizedUri,
                                        ),
                                    )
                                    else -> message
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    private suspend fun sendUploadedBillToAiChat(
        uploadId: String,
        progressMessageId: String,
        localUri: String?,
    ) {
        _uiState.update { current ->
            current.copy(
                messages = current.messages.map { message ->
                    if (message.id == progressMessageId) {
                        progressMessageUiModel(
                            id = progressMessageId,
                            step = AiChatProgressStepUiModel.ExtractingItems,
                        )
                    } else {
                        message
                    }
                },
            )
        }
        when (
            val result = sendAiChatUploadUseCase(
                uploadId = uploadId,
                conversationId = _uiState.value.conversationId,
                timezone = TimeZone.getDefault().id.ifBlank { DefaultTimezone },
                locale = messageEnricher.currentBackendLocale(),
            )
        ) {
            is AppResult.Success -> {
                val reply = messageEnricher.enrichBudgetDraftSpending(
                    messageEnricher.localizeCategoryLabels(result.data.toUiModel()),
                )
                activeBillScanUri = null
                _uiState.update { current ->
                    current.copy(
                        conversationId = result.data.conversationId ?: current.conversationId,
                        isUploadingBill = false,
                        scrollToBottomRequest = current.scrollToBottomRequest + 1,
                        messages = current.messages.mapNotNull { message ->
                            if (message.id == progressMessageId) reply else message
                        },
                    )
                }
            }
            is AppResult.Error -> {
                activeBillScanUri = null
                _uiState.update { current ->
                    current.copy(
                        isUploadingBill = false,
                        scrollToBottomRequest = current.scrollToBottomRequest + 1,
                        messages = current.messages.map { message ->
                            if (message.id == progressMessageId) {
                                errorMessageUiModel(
                                    title = result.error.toBillScanFailureTitle(),
                                    message = result.error.toPlainMessage(
                                        fallback = "Unable to read this bill. Please try again."
                                    ),
                                    retryAction = AiRetryActionUiModel(
                                        type = AiRetryActionTypeUiModel.ScanUploadedBill,
                                        uriString = localUri,
                                        uploadId = uploadId,
                                    ),
                                )
                            } else {
                                message
                            }
                        },
                    )
                }
            }
        }
    }

    private fun retryMessage(messageId: String) {
        val message = _uiState.value.messages.firstOrNull { it.id == messageId } ?: return
        val retryAction = message.retryAction
        if (retryAction == null) {
            val retryText = _uiState.value.messages
                .lastOrNull { it.role == AiChatMessageUiRole.User && it.type == AiChatMessageUiType.Text }
                ?.text
            if (!retryText.isNullOrBlank()) sendMessage(retryText)
            return
        }
        when (retryAction.type) {
            AiRetryActionTypeUiModel.UploadBillImage -> {
                retryAction.uriString?.let {
                    handlePendingBillImage(
                        uriString = it,
                        forceRetry = true,
                        replaceErrorMessageId = messageId,
                    )
                }
            }
            AiRetryActionTypeUiModel.ScanUploadedBill -> {
                val uploadId = retryAction.uploadId?.takeIf { it.isNotBlank() } ?: return
                val progressMessageId = "local-progress-retry-${System.currentTimeMillis()}"
                _uiState.update { current ->
                    current.copy(
                        isUploadingBill = true,
                        scrollToBottomRequest = current.scrollToBottomRequest + 1,
                        messages = current.messages.map { existing ->
                            if (existing.id == messageId) {
                                progressMessageUiModel(
                                    id = progressMessageId,
                                    step = AiChatProgressStepUiModel.ReadingReceipt,
                                )
                            } else {
                                existing
                            }
                        },
                    )
                }
                viewModelScope.launch {
                    sendUploadedBillToAiChat(
                        uploadId = uploadId,
                        progressMessageId = progressMessageId,
                        localUri = retryAction.uriString,
                    )
                }
            }
        }
    }

    private suspend fun markDraftStatusUnavailable(draftId: String) {
        val timestamp = currentIsoTimestamp()
        val unavailableState = AiDraftStateUiModel(
            draftId = draftId,
            status = AiDraftStatusUiModel.Unknown,
            transactionId = null,
            budgetId = null,
            confirmedAt = null,
            rejectedAt = null,
            updatedAt = timestamp,
            canConfirm = false,
            canReject = false,
        )
        saveLocalAiDraftStateUseCase(unavailableState.toDomain())
        _uiState.update { current ->
            current.copy(
                messages = current.messages.updateDraftState(
                    draftId = draftId,
                    newState = unavailableState,
                ),
            )
        }
    }
}


private const val LoadingMessageId = "ai-loading-message"
private const val HandledPendingImageUrisKey = "ai_chat_handled_pending_image_uris"
private const val MaxHandledPendingImageUris = 20
private const val HistoryPageSize = 10
private const val DefaultTimezone = "Asia/Ho_Chi_Minh"
