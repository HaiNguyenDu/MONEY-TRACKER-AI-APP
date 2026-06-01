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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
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

@OptIn(ExperimentalMaterial3Api::class)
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
        val reviewTransactionDraftMessage = visibleState.reviewingTransactionDraftId?.let { draftId ->
            visibleState.messages.firstOrNull { it.draftId == draftId || it.draftState?.draftId == draftId }
        }
        val reviewTransactionDraft = reviewTransactionDraftMessage?.draftTransaction
        val reviewTransactionDraftId = visibleState.reviewingTransactionDraftId
        if (reviewTransactionDraft != null && !reviewTransactionDraftId.isNullOrBlank()) {
            ModalBottomSheet(
                onDismissRequest = { onEvent(AiChatUiEvent.OnDismissTransactionDraftReview) },
                containerColor = MtColors.SurfaceCardAlt,
                contentColor = MtColors.TextPrimary,
                shape = MtShapes.xLarge,
            ) {
                AiTransactionDraftReviewBottomSheet(
                    draft = reviewTransactionDraft,
                    draftId = reviewTransactionDraftId,
                    isSaving = visibleState.savingTransactionDraftIds.contains(reviewTransactionDraftId),
                    errorMessage = visibleState.transactionDraftReviewError,
                    onDismiss = { onEvent(AiChatUiEvent.OnDismissTransactionDraftReview) },
                    onSave = { title, amount, walletId, categoryId, date, note, currencyCode ->
                        onEvent(
                            AiChatUiEvent.OnTransactionDraftReviewSave(
                                draftId = reviewTransactionDraftId,
                                title = title,
                                amount = amount,
                                walletId = walletId,
                                categoryId = categoryId,
                                transactionDate = date,
                                note = note,
                                currencyCode = currencyCode,
                            )
                        )
                    },
                )
            }
        }
        val reviewDraft = visibleState.reviewingBudgetDraftId?.let { draftId ->
            visibleState.messages.firstOrNull { it.draftId == draftId }?.draftBudget
        }
        if (reviewDraft != null) {
            ModalBottomSheet(
                onDismissRequest = { onEvent(AiChatUiEvent.OnDismissBudgetDraftReview) },
                containerColor = MtColors.SurfaceCardAlt,
                contentColor = MtColors.TextPrimary,
                shape = MtShapes.xLarge,
            ) {
                AiBudgetDraftReviewBottomSheet(
                    draft = reviewDraft,
                    onDismiss = { onEvent(AiChatUiEvent.OnDismissBudgetDraftReview) },
                    onSave = { name, amount, categoryId, startDate, endDate, periodType, currencyCode ->
                        onEvent(
                            AiChatUiEvent.OnBudgetDraftReviewSave(
                                draftId = reviewDraft.id,
                                name = name,
                                amount = amount,
                                categoryId = categoryId,
                                startDate = startDate,
                                endDate = endDate,
                                periodType = periodType,
                                currencyCode = currencyCode,
                            )
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun AiTransactionDraftReviewBottomSheet(
    draft: AiTransactionDraftUiModel,
    draftId: String,
    isSaving: Boolean,
    errorMessage: String?,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        amount: String,
        walletId: String?,
        categoryId: String?,
        date: String?,
        note: String?,
        currencyCode: String?,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var title by remember(draftId) { mutableStateOf(draft.title) }
    var amount by remember(draftId) { mutableStateOf(draft.amount) }
    var walletId by remember(draftId) { mutableStateOf(draft.walletId.orEmpty()) }
    var categoryId by remember(draftId) { mutableStateOf(draft.categoryId.orEmpty()) }
    var date by remember(draftId) { mutableStateOf(draft.dateText.orEmpty()) }
    var note by remember(draftId) { mutableStateOf(draft.note.orEmpty()) }
    var currencyCode by remember(draftId) { mutableStateOf(draft.currencyCode) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Text(
            text = stringResource(id = R.string.ai_transaction_review_title),
            color = MtColors.TextPrimary,
            style = MtTypography.heading2,
        )
        Text(
            text = stringResource(id = R.string.ai_transaction_review_subtitle),
            color = MtColors.TextSecondary,
            style = MtTypography.caption,
        )
        BudgetReviewTextField(value = title, onValueChange = { title = it }, label = stringResource(id = R.string.add_transaction_title_merchant))
        BudgetReviewTextField(value = amount, onValueChange = { amount = it }, label = stringResource(id = R.string.add_budget_amount))
        BudgetReviewTextField(value = walletId, onValueChange = { walletId = it }, label = stringResource(id = R.string.ai_draft_wallet))
        BudgetReviewTextField(value = categoryId, onValueChange = { categoryId = it }, label = stringResource(id = R.string.ai_draft_category))
        BudgetReviewTextField(value = date, onValueChange = { date = it }, label = stringResource(id = R.string.ai_draft_date))
        BudgetReviewTextField(value = note, onValueChange = { note = it }, label = stringResource(id = R.string.ai_draft_note))
        BudgetReviewTextField(value = currencyCode, onValueChange = { currencyCode = it }, label = stringResource(id = R.string.add_budget_currency))
        if (draft.items.isNotEmpty()) {
            Surface(
                shape = MtShapes.large,
                color = MtColors.Muted.copy(alpha = 0.34f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
            ) {
                Column(
                    modifier = Modifier.padding(MtSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Text(
                        text = stringResource(id = R.string.ai_draft_items),
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    draft.items.take(3).forEach { item ->
                        Text(
                            text = "${item.name}  ${item.amountText.orEmpty()}",
                            color = MtColors.TextSecondary,
                            style = MtTypography.smallCaption,
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(id = R.string.ai_location_later),
            color = MtColors.TextMuted,
            style = MtTypography.smallCaption,
        )
        errorMessage?.takeIf { it.isNotBlank() }?.let {
            Text(text = it, color = MtColors.Danger, style = MtTypography.smallCaption)
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = stringResource(id = R.string.add_budget_cancel), color = MtColors.TextSecondary)
            }
            Surface(
                onClick = {
                    onSave(
                        title,
                        amount,
                        walletId.takeIf { it.isNotBlank() },
                        categoryId.takeIf { it.isNotBlank() },
                        date.takeIf { it.isNotBlank() },
                        note.takeIf { it.isNotBlank() },
                        currencyCode.takeIf { it.isNotBlank() },
                    )
                },
                enabled = !isSaving,
                shape = MtShapes.pill,
                color = MtColors.Primary,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MtColors.TextPrimary,
                            strokeWidth = 2.dp,
                        )
                    } else {
                        Text(
                            text = stringResource(id = R.string.ai_save),
                            color = MtColors.TextPrimary,
                            style = MtTypography.button,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AiBudgetDraftReviewBottomSheet(
    draft: AiBudgetDraftUiModel,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        amount: String,
        categoryId: String?,
        startDate: String?,
        endDate: String?,
        periodType: String?,
        currencyCode: String?,
    ) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember(draft.id) { mutableStateOf(draft.name) }
    var amount by remember(draft.id) { mutableStateOf(draft.amount) }
    var categoryId by remember(draft.id) { mutableStateOf(draft.categoryId.orEmpty()) }
    var startDate by remember(draft.id) { mutableStateOf(draft.startDate.orEmpty()) }
    var endDate by remember(draft.id) { mutableStateOf(draft.endDate.orEmpty()) }
    var periodType by remember(draft.id) { mutableStateOf(draft.periodType.orEmpty()) }
    var currencyCode by remember(draft.id) { mutableStateOf(draft.currencyCode) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Text(
            text = stringResource(id = R.string.ai_budget_review_title),
            color = MtColors.TextPrimary,
            style = MtTypography.heading2,
        )
        Text(
            text = stringResource(id = R.string.ai_budget_review_subtitle),
            color = MtColors.TextSecondary,
            style = MtTypography.caption,
        )
        BudgetReviewTextField(value = name, onValueChange = { name = it }, label = stringResource(id = R.string.add_budget_name))
        BudgetReviewTextField(value = amount, onValueChange = { amount = it }, label = stringResource(id = R.string.add_budget_amount))
        BudgetReviewTextField(value = categoryId, onValueChange = { categoryId = it }, label = stringResource(id = R.string.add_budget_select_category))
        BudgetReviewTextField(value = periodType, onValueChange = { periodType = it }, label = stringResource(id = R.string.add_budget_time_period))
        BudgetReviewTextField(value = startDate, onValueChange = { startDate = it }, label = stringResource(id = R.string.budget_detail_this_period))
        BudgetReviewTextField(value = endDate, onValueChange = { endDate = it }, label = stringResource(id = R.string.budget_detail_monthly_period))
        BudgetReviewTextField(value = currencyCode, onValueChange = { currencyCode = it }, label = stringResource(id = R.string.add_budget_currency))
        Surface(
            shape = MtShapes.large,
            color = MtColors.Muted.copy(alpha = 0.42f),
            border = androidx.compose.foundation.BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
        ) {
            Row(
                modifier = Modifier.padding(MtSpacing.md),
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.ai_budget_auto_create_off_title),
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = stringResource(id = R.string.ai_budget_auto_create_off_value),
                        color = MtColors.TextMuted,
                        style = MtTypography.smallCaption,
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            ) {
                Text(text = stringResource(id = R.string.add_budget_cancel), color = MtColors.TextSecondary)
            }
            Surface(
                onClick = {
                    onSave(
                        name,
                        amount,
                        categoryId.takeIf { it.isNotBlank() },
                        startDate.takeIf { it.isNotBlank() },
                        endDate.takeIf { it.isNotBlank() },
                        periodType.takeIf { it.isNotBlank() },
                        currencyCode.takeIf { it.isNotBlank() },
                    )
                },
                shape = MtShapes.pill,
                color = MtColors.Primary,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(id = R.string.ai_save_budget),
                        color = MtColors.TextPrimary,
                        style = MtTypography.button,
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetReviewTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(text = label) },
        singleLine = true,
        modifier = modifier.fillMaxWidth(),
    )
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
