package com.example.moneytrackerai.feature.ai_chat.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiChatHeader
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiChatInputBar
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiMessageBubble
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiSuggestionChips
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiTimeSeparator
import com.example.moneytrackerai.feature.ai_chat.presentation.component.AiWelcomeMessage
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
fun AiChatScreen(
    uiState: AiChatUiState,
    onEvent: (AiChatUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggestions = listOf(
        stringResource(id = R.string.ai_suggestion_market_30k),
        stringResource(id = R.string.ai_suggestion_month_report),
        stringResource(id = R.string.ai_suggestion_scan_bill),
        stringResource(id = R.string.ai_suggestion_food_120k),
    )
    val visibleState = uiState.copy(
        suggestions = uiState.suggestions.ifEmpty { suggestions },
    )
    val listState = rememberLazyListState()
    var canLoadOlderAfterInitialScroll by remember { mutableStateOf(false) }
    var expandedTransactionDraftMessageId by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(visibleState.conversationId) {
        canLoadOlderAfterInitialScroll = false
        expandedTransactionDraftMessageId = null
    }

    LaunchedEffect(visibleState.messages) {
        val expandedId = expandedTransactionDraftMessageId
        if (expandedId != null && visibleState.messages.none { it.id == expandedId }) {
            expandedTransactionDraftMessageId = null
        }
    }

    LaunchedEffect(visibleState.scrollToBottomRequest) {
        if (visibleState.messages.isNotEmpty() && visibleState.lastPrependedCount == 0) {
            listState.animateScrollToItem(index = listState.layoutInfo.totalItemsCount.coerceAtLeast(1) - 1)
            canLoadOlderAfterInitialScroll = true
        }
    }

    LaunchedEffect(visibleState.lastPrependedCount) {
        val insertedCount = visibleState.lastPrependedCount
        if (insertedCount > 0) {
            val firstIndex = listState.firstVisibleItemIndex
            val firstOffset = listState.firstVisibleItemScrollOffset
            listState.scrollToItem(
                index = firstIndex + insertedCount,
                scrollOffset = firstOffset,
            )
            onEvent(AiChatUiEvent.OnOlderMessagesScrollHandled)
        }
    }

    LaunchedEffect(
        listState,
        visibleState.hasMoreBefore,
        visibleState.isLoadingOlderMessages,
        visibleState.isRestoringHistory,
        visibleState.oldestCursorCreatedAt,
        visibleState.oldestCursorId,
        canLoadOlderAfterInitialScroll,
    ) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .distinctUntilChanged()
            .collect { index ->
                if (
                    canLoadOlderAfterInitialScroll &&
                    index <= 1 &&
                    visibleState.hasMoreBefore &&
                    !visibleState.isLoadingOlderMessages &&
                    !visibleState.isRestoringHistory &&
                    !visibleState.oldestCursorCreatedAt.isNullOrBlank() &&
                    !visibleState.oldestCursorId.isNullOrBlank()
                ) {
                    onEvent(AiChatUiEvent.OnLoadOlderMessages)
                }
            }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AiChatBackgroundBrush),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AiChatGlowBrush),
        )
        Column(modifier = Modifier.fillMaxSize()) {
            AiChatHeader(
                onBackClick = { onEvent(AiChatUiEvent.OnBackClick) },
                onNewChatClick = { onEvent(AiChatUiEvent.OnNewChatClick) },
                onHistoryClick = { onEvent(AiChatUiEvent.OnHistoryClick) },
                modifier = Modifier.fillMaxWidth(),
            )

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = MtSpacing.md,
                    top = MtSpacing.lg,
                    end = MtSpacing.md,
                    bottom = MtSpacing.xl,
                ),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                if (visibleState.messages.isEmpty() && visibleState.isRestoringHistory) {
                    item(key = "restore-loading") {
                        AiMessageBubble(
                            message = AiChatMessageUiModel(
                                id = "restore-loading",
                                role = AiChatMessageUiRole.Assistant,
                                text = "",
                                createdAtText = "",
                                type = AiChatMessageUiType.Loading,
                            ),
                            isConfirming = false,
                            isRejecting = false,
                            isConfirmed = false,
                            isRejected = false,
                            onConfirmClick = {},
                            onRejectClick = {},
                            onEditClick = {},
                            onViewTransactionClick = {},
                            onConfirmBudgetClick = {},
                            onRejectBudgetClick = {},
                            onEditBudgetClick = {},
                            onViewBudgetClick = {},
                            onSuggestedOptionClick = {},
                            onRetryMessageClick = {},
                            isLastestMessage = true
                        )
                    }
                } else if (visibleState.messages.isEmpty()) {
                    item(key = "welcome") {
                        AiWelcomeMessage(
                            message = stringResource(id = R.string.ai_welcome_message),
                        )
                    }
                    item(key = "suggestions") {
                        AiSuggestionChips(
                            suggestions = visibleState.suggestions,
                            onSuggestionClick = {
                                onEvent(AiChatUiEvent.OnSuggestionClick(it))
                            },
                        )
                    }
                } else {
                    if (visibleState.isLoadingOlderMessages) {
                        item(key = "older-loading") {
                            AiOlderMessagesLoadingRow(
                                text = stringResource(id = R.string.ai_loading_older_messages),
                            )
                        }
                    }
                    item(key = "time-separator") {
                        AiTimeSeparator(text = stringResource(id = R.string.ai_today_time_separator))
                    }
                    itemsIndexed(
                        items = visibleState.messages,
                        key = { _, message -> message.id },
                    ) { index, message ->
                        val draftId = message.draftId
                        val isRestoredConfirmed = message.status == AiDraftStatusUiModel.Confirmed
                        val isRestoredRejected = message.status == AiDraftStatusUiModel.Rejected
                        val canExpandTransactionDraft = message.type == AiChatMessageUiType.TransactionDraft ||
                            message.type == AiChatMessageUiType.TransactionDraftLocation ||
                            message.type == AiChatMessageUiType.BillScan ||
                            message.type == AiChatMessageUiType.BillScanDraft
                        AiMessageBubble(
                            message = message,
                            isConfirming = draftId != null && visibleState.confirmingDraftIds.contains(draftId),
                            isRejecting = draftId != null && visibleState.rejectingDraftIds.contains(draftId),
                            isConfirmed = isRestoredConfirmed ||
                                (draftId != null && visibleState.confirmedDraftIds.contains(draftId)),
                            isRejected = isRestoredRejected ||
                                (draftId != null && visibleState.rejectedDraftIds.contains(draftId)),
                            onConfirmClick = { onEvent(AiChatUiEvent.OnConfirmDraftClick(it)) },
                            onRejectClick = { onEvent(AiChatUiEvent.OnRejectDraftClick(it)) },
                            onEditClick = { onEvent(AiChatUiEvent.OnEditDraftClick(it)) },
                            onViewTransactionClick = {
                                onEvent(AiChatUiEvent.OnViewTransactionClick(it))
                            },
                            onConfirmBudgetClick = {
                                onEvent(AiChatUiEvent.OnConfirmBudgetDraftClick(it))
                            },
                            onRejectBudgetClick = {
                                onEvent(AiChatUiEvent.OnRejectBudgetDraftClick(it))
                            },
                            onEditBudgetClick = {
                                onEvent(AiChatUiEvent.OnEditBudgetDraftClick(it))
                            },
                            onViewBudgetClick = {
                                onEvent(AiChatUiEvent.OnViewBudgetClick(it))
                            },
                            onSuggestedOptionClick = {
                                onEvent(AiChatUiEvent.OnSuggestedOptionClick(it))
                            },
                            onRetryMessageClick = {
                                onEvent(AiChatUiEvent.OnRetryMessage(it))
                            },
                            isLastestMessage = index == visibleState.messages.size - 1,
                            isTransactionDraftExpanded = canExpandTransactionDraft &&
                                expandedTransactionDraftMessageId == message.id,
                            onTransactionDraftExpandedChange = { expanded ->
                                expandedTransactionDraftMessageId = if (expanded) message.id else null
                            },
                        )
                    }
                }
            }

            AiChatInputBar(
                value = visibleState.inputText,
                onValueChange = { onEvent(AiChatUiEvent.OnInputChanged(it)) },
                onAttachClick = { onEvent(AiChatUiEvent.OnAttachImageClick) },
                onMicClick = { onEvent(AiChatUiEvent.OnVoiceInputClick) },
                onSendClick = { onEvent(AiChatUiEvent.OnSendClick) },
                enabled = !visibleState.isSending,
                isSending = visibleState.isSending,
                placeholder = stringResource(id = R.string.ai_input_placeholder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = MtSpacing.lg)
                    .padding(bottom = MtSpacing.md),
            )
        }
    }
}

@Composable
private fun AiOlderMessagesLoadingRow(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = MtSpacing.xs),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MtShapes.pill,
            color = MtColors.SurfaceCard.copy(alpha = 0.46f),
        ) {
            Row(
                modifier = Modifier
                    .heightIn(min = 34.dp)
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xxs),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = MtColors.Primary,
                    strokeWidth = 2.dp,
                )
                Text(
                    text = text,
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                )
            }
        }
    }
}

private val AiChatBackgroundBrush = Brush.verticalGradient(
    colors = listOf(
        MtColors.Background,
        MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
        MtColors.SurfaceCard.copy(alpha = 0.88f),
        MtColors.TextSecondary.copy(alpha = 0.74f),
    ),
)

private val AiChatGlowBrush = Brush.radialGradient(
    colors = listOf(
        MtColors.Primary.copy(alpha = 0.16f),
        MtColors.SecondaryAccent.copy(alpha = 0.06f),
        Color.Transparent,
    ),
    radius = 760f,
)
