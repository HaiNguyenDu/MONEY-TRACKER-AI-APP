package com.example.moneytrackerai.feature.ai_chat.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.moneytrackerai.core.common.notification.AppNotificationType
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.common.result.AppResult
import com.example.moneytrackerai.core.datastore.AppPreferencesDataStore
import com.example.moneytrackerai.core.locale.BackendLocale
import com.example.moneytrackerai.core.model.Category
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiChatResponse
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessage
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiConversationMessageRole
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiBudgetDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftState
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiDraftStatus
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiIntent
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiReportCard
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiSuggestedOption
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraft
import com.example.moneytrackerai.feature.ai_chat.domain.model.AiTransactionDraftItem
import com.example.moneytrackerai.feature.ai_chat.domain.model.UpdateAiTransactionDraftOverride
import com.example.moneytrackerai.feature.ai_chat.domain.model.ConfirmAiBudgetDraftOverride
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
import java.math.RoundingMode
import java.text.DateFormat
import java.text.DecimalFormat
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.text.NumberFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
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
    private var localizedCategoryNamesById: Map<String, String>? = null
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
                        .let { localizeCategoryLabels(it) }
                        .let { enrichBudgetDraftSpending(it) }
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
                    locale = currentBackendLocale(),
                )
            ) {
                is AppResult.Success -> {
                    val reply = enrichBudgetDraftSpending(
                        localizeCategoryLabels(result.data.toUiModel()),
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
                        .let { localizeCategoryLabels(it) }
                        .let { enrichBudgetDraftSpending(it) }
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
                    val updated = localizeCategoryLabels(result.data.toUiModel())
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
                    locale = currentBackendLocale(),
                )
            ) {
                is AppResult.Success -> {
                    val reply = localizeCategoryLabels(result.data.toUiModel())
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
                locale = currentBackendLocale(),
            )
        ) {
            is AppResult.Success -> {
                val reply = enrichBudgetDraftSpending(
                    localizeCategoryLabels(result.data.toUiModel()),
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

    private suspend fun localizeCategoryLabels(
        messages: List<AiChatMessageUiModel>,
    ): List<AiChatMessageUiModel> {
        if (messages.none { it.draftTransaction?.categoryId != null || it.draftBudget?.categoryId != null }) {
            return messages
        }
        val localizedCategoryNames = localizedCategoryNamesById()
        if (localizedCategoryNames.isEmpty()) return messages
        return messages.map { it.withLocalizedCategoryLabels(localizedCategoryNames) }
    }

    private suspend fun localizeCategoryLabels(
        message: AiChatMessageUiModel,
    ): AiChatMessageUiModel {
        if (message.draftTransaction?.categoryId == null && message.draftBudget?.categoryId == null) {
            return message
        }
        val localizedCategoryNames = localizedCategoryNamesById()
        if (localizedCategoryNames.isEmpty()) return message
        return message.withLocalizedCategoryLabels(localizedCategoryNames)
    }

    private suspend fun localizedCategoryNamesById(): Map<String, String> {
        localizedCategoryNamesById?.let { return it }
        val names = when (val result = getCategoriesUseCase(includeChildren = true)) {
            is AppResult.Success -> result.data.flattenCategories()
                .associate { category -> category.id to category.displayName }
            is AppResult.Error -> emptyMap()
        }
        localizedCategoryNamesById = names
        return names
    }

    private suspend fun currentBackendLocale(): String {
        val languageCode = appPreferencesDataStore.observePreferences()
            .first()
            .selectedLanguageCode
        return BackendLocale.fromLanguageCode(languageCode)
    }

    private suspend fun enrichBudgetDraftSpending(
        messages: List<AiChatMessageUiModel>,
    ): List<AiChatMessageUiModel> {
        if (messages.none { it.draftBudget != null }) return messages
        val cache = mutableMapOf<String, BudgetDraftSpendingPreview?>()
        return messages.map { message ->
            val draft = message.draftBudget ?: return@map message
            val key = draft.spendingLookupKey() ?: return@map message
            val preview = cache.getOrPut(key) { loadBudgetDraftSpending(draft) } ?: return@map message
            message.copy(draftBudget = draft.withSpending(preview))
        }
    }

    private suspend fun enrichBudgetDraftSpending(
        message: AiChatMessageUiModel,
    ): AiChatMessageUiModel {
        val draft = message.draftBudget ?: return message
        val preview = loadBudgetDraftSpending(draft) ?: return message
        return message.copy(draftBudget = draft.withSpending(preview))
    }

    private suspend fun loadBudgetDraftSpending(
        draft: AiBudgetDraftUiModel,
    ): BudgetDraftSpendingPreview? {
        val startDate = draft.startDate?.takeIf { it.isNotBlank() } ?: return null
        val endDate = draft.endDate?.takeIf { it.isNotBlank() } ?: return null
        val period = draft.periodType?.takeIf { it.isNotBlank() }
        val currencyCode = draft.currencyCode.takeIf { it.isNotBlank() }

        val categoryId = draft.categoryId?.takeIf { it.isNotBlank() }
        val categoryLookupName = draft.categoryDisplayName?.takeIf { it.isNotBlank() }
            ?: draft.categoryName
        if (categoryId != null || categoryLookupName.isNullOrBlank()) {
            return when (
                val result = getReportOverviewUseCase(
                    startDate = startDate,
                    endDate = endDate,
                    period = period,
                    categoryId = categoryId,
                    currencyCode = currencyCode,
                    includeExcludedFromReport = false,
                )
            ) {
                is AppResult.Success -> BudgetDraftSpendingPreview(
                    spentAmount = result.data.totalExpense,
                    currencyCode = result.data.currencyCode.ifBlank { draft.currencyCode },
                )
                is AppResult.Error -> null
            }
        }

        return when (
            val result = getReportByCategoryUseCase(
                startDate = startDate,
                endDate = endDate,
                type = "expense",
                limit = BudgetDraftCategoryLookupLimit,
                period = period,
                currencyCode = currencyCode,
                includeExcludedFromReport = false,
            )
        ) {
            is AppResult.Success -> {
                val targetName = categoryLookupName.normalizedCategoryName()
                val category = result.data.firstOrNull { category ->
                    category.id == draft.categoryId || category.name.normalizedCategoryName() == targetName
                } ?: return null
                BudgetDraftSpendingPreview(
                    spentAmount = category.amount,
                    currencyCode = category.currencyCode.ifBlank { draft.currencyCode },
                )
            }
            is AppResult.Error -> null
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

private fun AiChatMessageUiModel.withLocalizedCategoryLabels(
    localizedCategoryNames: Map<String, String>,
): AiChatMessageUiModel {
    return copy(
        draftTransaction = draftTransaction?.let { draft ->
            draft.copy(
                categoryDisplayName = draft.categoryId?.let(localizedCategoryNames::get)
                    ?: draft.categoryDisplayName,
            )
        },
        draftBudget = draftBudget?.let { draft ->
            draft.copy(
                categoryDisplayName = draft.categoryId?.let(localizedCategoryNames::get)
                    ?: draft.categoryDisplayName,
            )
        },
    )
}

private fun List<Category>.flattenCategories(): List<Category> {
    return flatMap { category -> listOf(category) + category.children.flattenCategories() }
}

private fun AiChatResponse.toUiModel(): AiChatMessageUiModel {
    val draftDomain = draftTransaction
    val draft = draftDomain?.toUiModel(source = source ?: draftDomain.source)
    val budgetDraft = draftBudget?.toUiModel()
    val type = when {
        intent == AiIntent.Clarification -> AiChatMessageUiType.Clarification
        intent == AiIntent.CreateBudgetFromText && budgetDraft != null -> AiChatMessageUiType.BudgetDraft
        intent == AiIntent.ScanBill && draft != null -> AiChatMessageUiType.BillScanDraft
        draft?.hasLocation == true -> AiChatMessageUiType.TransactionDraftLocation
        draft != null -> AiChatMessageUiType.TransactionDraft
        intent == AiIntent.FinancialReportQuestion -> AiChatMessageUiType.ReportSummary
        else -> AiChatMessageUiType.Text
    }
    return AiChatMessageUiModel(
        id = messageId?.takeIf { it.isNotBlank() } ?: UUID.randomUUID().toString(),
        role = AiChatMessageUiRole.Assistant,
        text = message.ifBlank { defaultMessageFor(type) },
        createdAtText = "",
        type = type,
        draftId = draftId ?: draftBudgetId ?: budgetDraft?.id,
        draftTransaction = draft,
        draftBudget = budgetDraft,
        suggestedOptions = suggestedOptions.map { it.toUiModel() },
        reportCards = reportCards.map { it.toUiModel() },
        requiresConfirmation = requiresConfirmation,
        status = status.toUiModel(),
        draftState = draftState?.toUiModel(),
        warnings = warnings + draftDomain?.warnings.orEmpty() + draftDomain?.let {
            if (it.needsReview) listOf("Needs review") else emptyList()
        }.orEmpty() + budgetDraft?.warnings.orEmpty() + budgetDraft?.let {
            if (it.needsReview) listOf("Needs review") else emptyList()
        }.orEmpty(),
    )
}

private fun AiConversationMessage.toUiModel(): AiChatMessageUiModel {
    if (role == AiConversationMessageRole.User) {
        val restoredImageUrl = imageUrls.firstOrNull { it.isNotBlank() }
        val hasRestoredImage = !restoredImageUrl.isNullOrBlank() || !uploadId.isNullOrBlank()
        return AiChatMessageUiModel(
            id = id,
            role = AiChatMessageUiRole.User,
            text = content,
            createdAtText = createdAt.orEmpty(),
            type = if (hasRestoredImage) AiChatMessageUiType.UserImage else AiChatMessageUiType.Text,
            remoteImageUrl = restoredImageUrl,
            uploadId = uploadId,
            uploadStatus = if (hasRestoredImage) UploadStatusUiModel.Uploaded else null,
        )
    }

    val draftDomain = draftTransaction
    val draft = draftDomain?.toUiModel(source = source ?: draftDomain.source)
    val budgetDraft = draftBudget?.toUiModel()
    val type = when {
        intent == AiIntent.Clarification -> AiChatMessageUiType.Clarification
        intent == AiIntent.CreateBudgetFromText && (budgetDraft != null || !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.BudgetDraft
        }
        intent == AiIntent.ScanBill && (draft != null || !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.BillScanDraft
        }
        draft?.hasLocation == true -> AiChatMessageUiType.TransactionDraftLocation
        draft != null || (intent == AiIntent.CreateTransactionFromText && !draftId.isNullOrBlank()) -> {
            AiChatMessageUiType.TransactionDraft
        }
        intent == AiIntent.FinancialReportQuestion -> AiChatMessageUiType.ReportSummary
        else -> AiChatMessageUiType.Text
    }
    return AiChatMessageUiModel(
        id = id,
        role = AiChatMessageUiRole.Assistant,
        text = content.ifBlank { defaultMessageFor(type) },
        createdAtText = createdAt.orEmpty(),
        type = type,
        draftId = draftId,
        draftTransaction = draft,
        draftBudget = budgetDraft,
        suggestedOptions = suggestedOptions.map { it.toUiModel() },
        reportCards = reportCards.map { it.toUiModel() },
        requiresConfirmation = requiresConfirmation,
        status = status.toUiModel(),
        draftState = draftState?.toUiModel(),
        warnings = warnings + draftDomain?.warnings.orEmpty() + draftDomain?.let {
            if (it.needsReview) listOf("Needs review") else emptyList()
        }.orEmpty() + budgetDraft?.warnings.orEmpty() + budgetDraft?.let {
            if (it.needsReview) listOf("Needs review") else emptyList()
        }.orEmpty(),
    )
}

private fun List<AiChatMessageUiModel>.resolveUserImageUrlsFromDrafts(): List<AiChatMessageUiModel> {
    val imageUrlByUploadId = mapNotNull { message ->
        val draft = message.draftTransaction ?: return@mapNotNull null
        val uploadId = draft.uploadId?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
        val imageUrl = draft.imageUrl?.takeIf { it.isNotBlank() }
            ?: draft.imageUrls.firstOrNull { it.isNotBlank() }
            ?: return@mapNotNull null
        uploadId to imageUrl
    }.toMap()

    if (imageUrlByUploadId.isEmpty()) return this

    return map { message ->
        val uploadId = message.uploadId?.takeIf { it.isNotBlank() }
        if (
            message.type == AiChatMessageUiType.UserImage &&
            message.remoteImageUrl.isNullOrBlank() &&
            uploadId != null
        ) {
            message.copy(remoteImageUrl = imageUrlByUploadId[uploadId])
        } else {
            message
        }
    }
}

private fun AiTransactionDraft.toUiModel(source: String?): AiTransactionDraftUiModel {
    val itemsTotal = items.mapNotNull { it.amount.toBigDecimalOrNullSafe() }
        .fold(BigDecimal.ZERO, BigDecimal::add)
        .takeIf { it > BigDecimal.ZERO }
        ?.let { formatMoney(it, currencyCode, type) }
    return AiTransactionDraftUiModel(
        id = id,
        title = title?.takeIf { it.isNotBlank() } ?: "AI transaction draft",
        merchantName = merchantName,
        type = type,
        amount = amount,
        amountText = formatMoney(
            amount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = type,
        ),
        currencyCode = currencyCode,
        dateText = date.toDraftDisplayDate(),
        walletId = walletId,
        walletName = walletName,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName,
        note = note,
        imageUrls = imageUrls,
        itemCount = items.size,
        itemsTotalText = itemsTotal,
        items = items.map { it.toUiModel(currencyCode = currencyCode) },
        needsReview = needsReview,
        confidence = confidence,
        placeName = placeName,
        address = address,
        source = source,
        uploadId = uploadId,
        imageUrl = imageUrl,
        location = location?.let {
            AiTransactionDraftLocationUiModel(
                placeName = it.placeName,
                address = it.address,
                latitude = it.latitude,
                longitude = it.longitude,
            )
        },
    )
}

private fun AiTransactionDraftItem.toUiModel(currencyCode: String): AiTransactionDraftItemUiModel {
    return AiTransactionDraftItemUiModel(
        name = name?.takeIf { it.isNotBlank() } ?: "Item",
        amountText = amount
            ?.toBigDecimalOrNullSafe()
            ?.let { formatMoney(amount = it, currencyCode = currencyCode, type = "item") },
    )
}

private fun AiBudgetDraft.toUiModel(): AiBudgetDraftUiModel {
    val normalizedProgress = progressPercent.coerceAtLeast(0.0)
    return AiBudgetDraftUiModel(
        id = id,
        name = name,
        amount = amount,
        spentAmount = spentAmount,
        remainingAmount = remainingAmount,
        amountText = formatMoney(
            amount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = "budget",
        ),
        spentAmountText = formatMoney(
            amount = spentAmount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO,
            currencyCode = currencyCode,
            type = "budget",
        ),
        remainingAmountText = remainingAmount
            ?.toBigDecimalOrNullSafe()
            ?.let { formatMoney(amount = it, currencyCode = currencyCode, type = "budget") },
        progressPercent = normalizedProgress,
        progressText = "${DecimalFormat("#,##0.#").format(normalizedProgress)}%",
        currencyCode = currencyCode,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryDisplayName = categoryDisplayName,
        periodType = periodType,
        startDate = startDate,
        endDate = endDate,
        displayPeriod = displayPeriod,
        confidence = confidence,
        needsReview = needsReview,
        warnings = warnings,
        budgetId = budgetId,
    )
}

private fun AiDraftStatus.toUiModel(): AiDraftStatusUiModel {
    return when (this) {
        AiDraftStatus.Pending -> AiDraftStatusUiModel.Pending
        AiDraftStatus.Confirmed -> AiDraftStatusUiModel.Confirmed
        AiDraftStatus.Rejected -> AiDraftStatusUiModel.Rejected
        AiDraftStatus.Expired -> AiDraftStatusUiModel.Expired
        AiDraftStatus.Failed -> AiDraftStatusUiModel.Failed
        AiDraftStatus.Unknown -> AiDraftStatusUiModel.Unknown
    }
}

private fun AiDraftState.toUiModel(): AiDraftStateUiModel {
    return AiDraftStateUiModel(
        draftId = draftId,
        status = status.toUiModel(),
        transactionId = transactionId,
        budgetId = budgetId,
        confirmedAt = confirmedAt,
        rejectedAt = rejectedAt,
        updatedAt = updatedAt,
        canConfirm = canConfirm,
        canReject = canReject,
    )
}

private fun AiDraftStateUiModel.toDomain(): AiDraftState {
    return AiDraftState(
        draftId = draftId,
        status = status.toDomain(),
        transactionId = transactionId,
        budgetId = budgetId,
        confirmedAt = confirmedAt,
        rejectedAt = rejectedAt,
        updatedAt = updatedAt,
        canConfirm = canConfirm,
        canReject = canReject,
    )
}

private fun AiDraftStatusUiModel.toDomain(): AiDraftStatus {
    return when (this) {
        AiDraftStatusUiModel.Pending -> AiDraftStatus.Pending
        AiDraftStatusUiModel.Confirmed -> AiDraftStatus.Confirmed
        AiDraftStatusUiModel.Rejected -> AiDraftStatus.Rejected
        AiDraftStatusUiModel.Expired -> AiDraftStatus.Expired
        AiDraftStatusUiModel.Failed -> AiDraftStatus.Failed
        AiDraftStatusUiModel.Unknown -> AiDraftStatus.Unknown
    }
}

private data class BudgetDraftSpendingPreview(
    val spentAmount: BigDecimal,
    val currencyCode: String,
)

private fun AiBudgetDraftUiModel.withSpending(
    preview: BudgetDraftSpendingPreview,
): AiBudgetDraftUiModel {
    val budgetAmount = amount.toBigDecimalOrNullSafe() ?: BigDecimal.ZERO
    val safeSpent = preview.spentAmount.max(BigDecimal.ZERO)
    val remaining = budgetAmount.subtract(safeSpent).max(BigDecimal.ZERO)
    val progressPercent = if (budgetAmount > BigDecimal.ZERO) {
        safeSpent
            .multiply(BigDecimal("100"))
            .divide(budgetAmount, 4, RoundingMode.HALF_UP)
            .toDouble()
    } else {
        0.0
    }
    val displayCurrency = preview.currencyCode.ifBlank { currencyCode }
    return copy(
        spentAmount = safeSpent.toPlainString(),
        remainingAmount = remaining.toPlainString(),
        spentAmountText = formatMoney(
            amount = safeSpent,
            currencyCode = displayCurrency,
            type = "budget",
        ),
        remainingAmountText = formatMoney(
            amount = remaining,
            currencyCode = displayCurrency,
            type = "budget",
        ),
        progressPercent = progressPercent.coerceAtLeast(0.0),
        progressText = "${DecimalFormat("#,##0.#").format(progressPercent.coerceAtLeast(0.0))}%",
        currencyCode = displayCurrency,
    )
}

private fun AiBudgetDraftUiModel.spendingLookupKey(): String? {
    val start = startDate?.takeIf { it.isNotBlank() } ?: return null
    val end = endDate?.takeIf { it.isNotBlank() } ?: return null
    return listOf(
        categoryId.orEmpty(),
        (categoryDisplayName?.takeIf { it.isNotBlank() } ?: categoryName).orEmpty().normalizedCategoryName(),
        start,
        end,
        currencyCode,
    ).joinToString("|")
}

private fun List<AiChatMessageUiModel>.applyLocalDraftStates(
    localDraftStates: Map<String, AiDraftState>,
): List<AiChatMessageUiModel> {
    if (localDraftStates.isEmpty()) return this
    return map { message ->
        val draftId = message.draftId ?: message.draftState?.draftId
        val localState = draftId?.let {
            localDraftStates[message.localDraftStateKey(it)] ?: localDraftStates[it]
        } ?: return@map message
        val localUiState = localState.toUiModel()
            .let { state ->
                if (state.draftId.startsWith(BudgetDraftLocalPrefix)) {
                    state.copy(draftId = state.draftId.removePrefix(BudgetDraftLocalPrefix))
                } else {
                    state
                }
            }
        if (localUiState.status == AiDraftStatusUiModel.Pending) return@map message
        val currentState = message.draftState
        if (currentState != null && currentState.status != AiDraftStatusUiModel.Pending) return@map message
        message.copy(
            status = localUiState.status,
            draftState = localUiState,
        )
    }
}

private fun AiChatMessageUiModel.localDraftStateKey(draftId: String): String {
    return if (type == AiChatMessageUiType.BudgetDraft) {
        "$BudgetDraftLocalPrefix$draftId"
    } else {
        draftId
    }
}

private fun AiDraftState.asBudgetLocalState(): AiDraftState {
    return copy(draftId = "$BudgetDraftLocalPrefix$draftId")
}

private fun List<AiChatMessageUiModel>.draftIdsWithStatus(status: AiDraftStatusUiModel): Set<String> {
    return mapNotNull { message ->
        if (message.type == AiChatMessageUiType.BudgetDraft) return@mapNotNull null
        val state = message.draftState ?: return@mapNotNull null
        state.draftId.takeIf { state.status == status && it.isNotBlank() }
    }.toSet()
}

private fun List<AiChatMessageUiModel>.budgetDraftIdsWithStatus(status: AiDraftStatusUiModel): Set<String> {
    return mapNotNull { message ->
        if (message.type != AiChatMessageUiType.BudgetDraft) return@mapNotNull null
        val state = message.draftState ?: return@mapNotNull null
        state.draftId.takeIf { state.status == status && it.isNotBlank() }
    }.toSet()
}

private fun List<AiChatMessageUiModel>.firstDraftState(draftId: String): AiDraftStateUiModel? {
    return asReversed().firstNotNullOfOrNull { message ->
        if (message.type == AiChatMessageUiType.BudgetDraft) {
            null
        } else {
            message.draftState?.takeIf { it.draftId == draftId }
        }
    }
}

private fun List<AiChatMessageUiModel>.firstBudgetDraftState(draftId: String): AiDraftStateUiModel? {
    return asReversed().firstNotNullOfOrNull { message ->
        if (message.type != AiChatMessageUiType.BudgetDraft) {
            null
        } else {
            message.draftState?.takeIf { it.draftId == draftId }
        }
    }
}

private fun List<AiChatMessageUiModel>.updateDraftState(
    draftId: String,
    newState: AiDraftStateUiModel,
): List<AiChatMessageUiModel> {
    return map { message ->
        if (message.draftId == draftId || message.draftState?.draftId == draftId) {
            message.copy(
                status = newState.status,
                draftState = newState,
            )
        } else {
            message
        }
    }
}

private fun AiSuggestedOption.toUiModel(): AiSuggestedOptionUiModel {
    return AiSuggestedOptionUiModel(
        id = id,
        name = name,
        type = type,
        kind = kind,
    )
}

private fun AiReportCard.toUiModel(): AiReportCardUiModel {
    return AiReportCardUiModel(
        id = id,
        title = title,
        value = value,
        subtitle = subtitle,
        trend = trend,
    )
}

private fun progressMessageUiModel(
    id: String,
    step: AiChatProgressStepUiModel,
): AiChatMessageUiModel {
    return AiChatMessageUiModel(
        id = id,
        role = AiChatMessageUiRole.Assistant,
        text = "",
        createdAtText = "",
        type = AiChatMessageUiType.Progress,
        progressStep = step,
    )
}

private fun errorMessageUiModel(
    title: String = "",
    message: String = "",
    retryAction: AiRetryActionUiModel? = null,
): AiChatMessageUiModel {
    return AiChatMessageUiModel(
        id = UUID.randomUUID().toString(),
        role = AiChatMessageUiRole.Assistant,
        text = message,
        createdAtText = "",
        type = AiChatMessageUiType.Error,
        errorTitle = title,
        errorCanRetry = retryAction != null,
        retryAction = retryAction,
    )
}

private fun defaultMessageFor(type: AiChatMessageUiType): String {
    return when (type) {
        AiChatMessageUiType.TransactionDraft,
        AiChatMessageUiType.TransactionDraftLocation,
        -> "AI created a transaction draft. Please review before saving."
        AiChatMessageUiType.BillScan,
        AiChatMessageUiType.BillScanDraft,
        -> "AI scanned the bill. Please review the draft."
        AiChatMessageUiType.BudgetDraft -> "AI created a budget draft. Please review before saving."
        AiChatMessageUiType.ReportSummary -> "AI report is ready."
        AiChatMessageUiType.Clarification -> "I need one more detail to continue."
        AiChatMessageUiType.UserImage,
        AiChatMessageUiType.Progress,
        AiChatMessageUiType.Text,
        AiChatMessageUiType.Loading,
        AiChatMessageUiType.Error,
        -> ""
    }
}

private fun formatMoney(amount: BigDecimal, currencyCode: String, type: String): String {
    val absoluteAmount = amount.abs()
    val prefix = when {
        type.equals("income", ignoreCase = true) -> "+"
        type.equals("expense", ignoreCase = true) -> "-"
        amount.signum() < 0 -> "-"
        else -> ""
    }
    val formatted = if (currencyCode.equals("VND", ignoreCase = true)) {
        "${DecimalFormat("#,###").format(absoluteAmount)} đ"
    } else {
        runCatching {
            NumberFormat.getCurrencyInstance(Locale("vi", "VN")).apply {
                currency = java.util.Currency.getInstance(currencyCode)
                maximumFractionDigits = 2
            }.format(absoluteAmount)
        }.getOrElse {
            "${absoluteAmount.stripTrailingZeros().toPlainString()} $currencyCode"
        }
    }
    return "$prefix$formatted"
}

private fun String?.toBigDecimalOrNullSafe(): BigDecimal? {
    return this?.trim()?.takeIf { it.isNotEmpty() }?.let {
        runCatching { BigDecimal(it) }.getOrNull()
    }
}

private fun String?.normalizedCategoryName(): String {
    val value = this?.trim()?.lowercase(Locale.ROOT).orEmpty()
    return Normalizer.normalize(value, Normalizer.Form.NFD)
        .replace("\\p{Mn}+".toRegex(), "")
        .filter { it.isLetterOrDigit() }
}

private fun String.isBillScanRequest(): Boolean {
    val value = lowercase()
    return value.contains("quét") || value.contains("quet") || value.contains("bill") || value.contains("scan")
}

private fun currentIsoTimestamp(): String {
    return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date())
}

private fun String?.toDraftDisplayDate(): String? {
    val rawValue = this?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val parsedDate = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
    ).firstNotNullOfOrNull { pattern ->
        runCatching {
            SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
            }.parse(rawValue)
        }.getOrNull()
    } ?: return rawValue

    return DateFormat
        .getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, Locale.getDefault())
        .format(parsedDate)
}

private data class AiChatFeedback(
    val message: UiMessage,
    val type: AppNotificationType,
)

private fun AppError.toPlainMessage(fallback: String): String {
    if (isBillScanNotReceipt()) {
        return "Ảnh này không phải hóa đơn. Vui lòng chụp/tải ảnh hóa đơn hợp lệ."
    }
    return when (this) {
        AppError.Network -> "Network issue. Please check your connection."
        AppError.Timeout -> "The request timed out. Please try again."
        is AppError.Unauthorized -> message ?: "Your session expired. Please sign in again."
        is AppError.Forbidden -> message ?: "You do not have permission for this action."
        is AppError.NotFound -> message ?: "Requested data was not found."
        is AppError.Validation -> details.firstOrNull() ?: message ?: fallback
        is AppError.Server -> message ?: fallback
        is AppError.Unknown -> message ?: fallback
    }
}

private fun AppError.toBillScanFailureTitle(): String {
    return if (isBillScanNotReceipt()) {
        "Ảnh không phải hóa đơn"
    } else {
        "Scan failed"
    }
}

private fun AppError.isBillScanNotReceipt(): Boolean {
    return this is AppError.Validation &&
        (
            code.equals(BillScanNotReceiptCode, ignoreCase = true) ||
                details.any { it.equals(BillScanNotReceiptCode, ignoreCase = true) }
            )
}

private fun AppError.toConfirmDraftFeedback(): AiChatFeedback {
    return when (this) {
        AppError.Network,
        AppError.Timeout,
        -> AiChatFeedback(UiMessage.AiChatNetworkRetry, AppNotificationType.Error)
        is AppError.Unauthorized -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
        is AppError.Forbidden -> AiChatFeedback(UiMessage.AiChatDraftConfirmForbidden, AppNotificationType.Error)
        is AppError.NotFound -> AiChatFeedback(UiMessage.AiChatDraftNotFound, AppNotificationType.Error)
        is AppError.Validation -> {
            val rawMessages = listOfNotNull(message) + details
            val isAlreadyHandled = rawMessages.any { value ->
                val normalized = value.lowercase()
                normalized.contains("already") || normalized.contains("handled")
            }
            if (isAlreadyHandled) {
                AiChatFeedback(UiMessage.AiChatDraftAlreadyHandled, AppNotificationType.Warning)
            } else {
                AiChatFeedback(UiMessage.AiChatReviewWalletCategory, AppNotificationType.Warning)
            }
        }
        is AppError.Server,
        is AppError.Unknown,
        -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
    }
}

private fun AppError.toConfirmBudgetDraftFeedback(): AiChatFeedback {
    return when (this) {
        AppError.Network,
        AppError.Timeout,
        -> AiChatFeedback(UiMessage.AiChatNetworkRetry, AppNotificationType.Error)
        is AppError.Unauthorized -> AiChatFeedback(UiMessage.AiChatDraftConfirmFailed, AppNotificationType.Error)
        is AppError.Forbidden,
        is AppError.NotFound,
        -> AiChatFeedback(UiMessage.AiChatBudgetDraftNotFound, AppNotificationType.Error)
        is AppError.Validation -> {
            val rawMessages = listOfNotNull(message) + details
            val isAlreadyHandled = rawMessages.any { value ->
                val normalized = value.lowercase()
                normalized.contains("already") ||
                    normalized.contains("handled") ||
                    normalized.contains("processed")
            }
            if (isAlreadyHandled) {
                AiChatFeedback(UiMessage.AiChatDraftAlreadyHandled, AppNotificationType.Warning)
            } else {
                AiChatFeedback(UiMessage.AiChatReviewBudgetDraft, AppNotificationType.Warning)
            }
        }
        is AppError.Server,
        is AppError.Unknown,
        -> AiChatFeedback(UiMessage.AiChatBudgetDraftConfirmFailed, AppNotificationType.Error)
    }
}

private const val LoadingMessageId = "ai-loading-message"
private const val BillScanNotReceiptCode = "BILL_SCAN_NOT_RECEIPT"
private const val HandledPendingImageUrisKey = "ai_chat_handled_pending_image_uris"
private const val MaxHandledPendingImageUris = 20
private const val BudgetDraftLocalPrefix = "budget:"
private const val BudgetDraftCategoryLookupLimit = 100
private const val HistoryPageSize = 10
private const val DefaultTimezone = "Asia/Ho_Chi_Minh"
