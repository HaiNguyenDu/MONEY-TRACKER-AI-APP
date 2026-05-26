package com.example.moneytrackerai.feature.ai_chat.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtGradient
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.ai_chat.presentation.AiChatMessageUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiChatMessageUiRole
import com.example.moneytrackerai.feature.ai_chat.presentation.AiChatMessageUiType
import com.example.moneytrackerai.feature.ai_chat.presentation.AiBudgetDraftUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiDraftStateUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiDraftStatusUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiReportCardUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiSuggestedOptionUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiTransactionDraftUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiTransactionDraftItemUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.hasLocation

private const val MessageMaxWidthFraction = 0.70f
private const val DraftCardMaxWidthFraction = 0.84f
private const val MaxPreviewItems = 3

@Composable
fun AiMessageBubble(
    message: AiChatMessageUiModel,
    isConfirming: Boolean,
    isRejecting: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    onConfirmClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onEditClick: (String) -> Unit,
    onViewTransactionClick: (String) -> Unit,
    onConfirmBudgetClick: (String) -> Unit,
    onRejectBudgetClick: (String) -> Unit,
    onEditBudgetClick: (String) -> Unit,
    onViewBudgetClick: (String) -> Unit,
    onSuggestedOptionClick: (AiSuggestedOptionUiModel) -> Unit,
    isLastestMessage: Boolean,
    modifier: Modifier = Modifier,
) {
    if (message.role == AiChatMessageUiRole.User) {
        UserMessageBubble(message = message, modifier = modifier)
        return
    }

    when (message.type) {
        AiChatMessageUiType.TransactionDraft,
        AiChatMessageUiType.TransactionDraftLocation,
            -> AiTransactionDraftCard(
            message = message,
            isConfirming = isConfirming,
            isRejecting = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            onConfirmClick = onConfirmClick,
            onRejectClick = onRejectClick,
            onEditClick = onEditClick,
            onViewTransactionClick = onViewTransactionClick,
            modifier = modifier,
        )

        AiChatMessageUiType.BillScan,
        AiChatMessageUiType.BillScanDraft,
            -> AiReceiptScannedCard(
            message = message,
            isConfirming = isConfirming,
            isRejecting = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            onConfirmClick = onConfirmClick,
            onRejectClick = onRejectClick,
            onEditClick = onEditClick,
            onViewTransactionClick = onViewTransactionClick,
            modifier = modifier,
        )

        AiChatMessageUiType.BudgetDraft -> AiBudgetDraftCard(
            message = message,
            isConfirming = isConfirming,
            isRejecting = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            onConfirmClick = onConfirmBudgetClick,
            onRejectClick = onRejectBudgetClick,
            onEditClick = onEditBudgetClick,
            onViewBudgetClick = onViewBudgetClick,
            modifier = modifier,
        )

        AiChatMessageUiType.ReportSummary -> AiReportSummaryBubble(
            message = message,
            modifier = modifier,
        )

        AiChatMessageUiType.Clarification -> AiClarificationBubble(
            message = message,
            onSuggestedOptionClick = onSuggestedOptionClick,
            modifier = modifier,
            isLastestMessage = isLastestMessage
        )

        AiChatMessageUiType.Loading -> AiLoadingBubble(modifier = modifier)
        AiChatMessageUiType.Error -> AiErrorBubble(modifier = modifier)
        AiChatMessageUiType.Text -> AssistantTextBubble(message = message, modifier = modifier)
    }
}

@Composable
private fun UserMessageBubble(
    message: AiChatMessageUiModel,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * MessageMaxWidthFraction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = bubbleMaxWidth)
                    .background(
                        brush = MtGradient.accent,
                        shape = UserBubbleShape,
                    )
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            ) {
                Text(
                    text = message.text,
                    color = MtColors.White,
                    style = MtTypography.bodyMedium,
                    maxLines = 16,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun AssistantTextBubble(
    message: AiChatMessageUiModel,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector = Icons.Rounded.AutoAwesome,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * MessageMaxWidthFraction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            AiSmallAvatar(icon = leadingIcon)
            Surface(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                shape = AssistantBubbleShape,
                color = MtColors.SurfaceCard.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
            ) {
                Text(
                    text = message.text,
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium,
                    maxLines = 18,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun AiTransactionDraftCard(
    message: AiChatMessageUiModel,
    isConfirming: Boolean,
    isRejecting: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    onConfirmClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onEditClick: (String) -> Unit,
    onViewTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    DraftCreatedCard(
        label = stringResource(id = R.string.ai_draft_created_label),
        draft = message.draftTransaction,
        draftState = message.draftState,
        body = message.text,
        draftId = message.draftId,
        warnings = message.warnings,
        isConfirming = isConfirming,
        isRejecting = isRejecting,
        isConfirmed = isConfirmed,
        isRejected = isRejected,
        primaryActionText = stringResource(id = R.string.ai_save),
        secondaryActionText = stringResource(id = R.string.ai_reject),
        onPrimaryClick = onConfirmClick,
        onSecondaryClick = onRejectClick,
        middleActionText = stringResource(id = R.string.ai_edit),
        onMiddleClick = onEditClick,
        onViewTransactionClick = onViewTransactionClick,
        showLocation = message.type == AiChatMessageUiType.TransactionDraftLocation,
        modifier = modifier,
    )
}

@Composable
fun AiReceiptScannedCard(
    message: AiChatMessageUiModel,
    isConfirming: Boolean,
    isRejecting: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    onConfirmClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onEditClick: (String) -> Unit,
    onViewTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = message.draftTransaction
    AssistantCardFrame(
        modifier = modifier,
        avatarIcon = Icons.AutoMirrored.Rounded.ReceiptLong,
    ) {
        CardHeader(
            icon = Icons.AutoMirrored.Rounded.ReceiptLong,
            label = stringResource(id = R.string.ai_receipt_scanned_label),
            badge = draft?.source?.takeIf { it.equals("cache", ignoreCase = true) }?.uppercase(),
            type = null,
        )
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReceiptThumbnail(hasImage = draft?.imageUrls?.isNotEmpty() == true)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft?.title ?: message.text,
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = draft?.dateText ?: stringResource(id = R.string.ai_created_from_ai),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = draft?.amountText.orEmpty(),
                    color = amountColor(draft?.type),
                    style = MtTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        TransactionItemsPreview(draft = draft)
        CardFooter(
            draftId = message.draftId,
            draftState = message.draftState,
            isPrimaryLoading = isConfirming,
            isSecondaryLoading = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            primaryText = stringResource(id = R.string.ai_review_save),
            secondaryText = stringResource(id = R.string.ai_discard),
            onPrimaryClick = onConfirmClick,
            onSecondaryClick = onRejectClick,
            onViewTransactionClick = onViewTransactionClick,
            onViewBudgetClick = {},
        )
    }
}

@Composable
fun AiBudgetDraftCard(
    message: AiChatMessageUiModel,
    isConfirming: Boolean,
    isRejecting: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    onConfirmClick: (String) -> Unit,
    onRejectClick: (String) -> Unit,
    onEditClick: (String) -> Unit,
    onViewBudgetClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = message.draftBudget
    AssistantCardFrame(
        modifier = modifier,
        avatarIcon = Icons.Rounded.AccountBalanceWallet,
    ) {
        CardHeader(
            icon = Icons.Rounded.AccountBalanceWallet,
            label = stringResource(id = R.string.ai_budget_draft_label),
            badge = statusLabel(message.draftState?.status ?: message.status),
            type = null,
        )
        BudgetDraftBody(
            draft = draft,
            body = message.text,
            warnings = message.warnings,
        )
        CardFooter(
            draftId = message.draftId ?: draft?.id,
            draftState = message.draftState,
            isPrimaryLoading = isConfirming,
            isSecondaryLoading = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            primaryText = stringResource(id = R.string.ai_save_budget),
            secondaryText = stringResource(id = R.string.ai_discard),
            onPrimaryClick = onConfirmClick,
            onSecondaryClick = onRejectClick,
            middleText = stringResource(id = R.string.ai_edit),
            onMiddleClick = onEditClick,
            onViewTransactionClick = {},
            onViewBudgetClick = onViewBudgetClick,
        )
    }
}

@Composable
private fun BudgetDraftBody(
    draft: AiBudgetDraftUiModel?,
    body: String,
    warnings: List<String>,
) {
    Column(
        modifier = Modifier.padding(MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft?.name ?: body,
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(id = R.string.ai_budget_draft_subtitle),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = draft?.amountText.orEmpty(),
                color = MtColors.Primary,
                style = MtTypography.heading2.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = MtShapes.large,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.66f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            ) {
                MetaItem(
                    icon = Icons.Rounded.Category,
                    text = draft?.categoryDisplayName?.takeIf { it.isNotBlank() }
                        ?: draft?.categoryName
                        ?: draft?.categoryId?.let { stringResource(id = R.string.ai_category_selected) }
                        ?: stringResource(id = R.string.ai_choose_category),
                    modifier = Modifier.fillMaxWidth(),
                )
                MetaItem(
                    icon = Icons.Rounded.CalendarMonth,
                    text = draft?.displayPeriod?.takeIf { it.isNotBlank() }
                        ?: stringResource(id = R.string.add_budget_time_period),
                    modifier = Modifier.fillMaxWidth(),
                )
                if (!draft?.currencyCode.isNullOrBlank() && draft?.currencyCode != "VND") {
                    MetaItem(
                        icon = Icons.Rounded.AccountBalanceWallet,
                        text = draft.currencyCode,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
        BudgetProgressPreview(draft = draft)
        warnings.distinct().take(2).forEach { warning ->
            Text(
                text = warning,
                color = MtColors.Warning,
                style = MtTypography.smallCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun BudgetProgressPreview(draft: AiBudgetDraftUiModel?) {
    val targetFraction = ((draft?.progressPercent ?: 0.0) / 100.0).coerceIn(0.0, 1.0).toFloat()
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 420),
        label = "budgetDraftProgress",
    )
    Surface(
        shape = MtShapes.large,
        color = MtColors.Primary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(id = R.string.budget_spent),
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = draft?.progressText ?: "0%",
                    color = MtColors.TextPrimary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(MtColors.TextPrimary.copy(alpha = 0.10f), MtShapes.pill),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFraction)
                        .height(6.dp)
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(MtColors.Primary, MtColors.SecondaryAccent),
                            ),
                            shape = MtShapes.pill,
                        ),
                )
            }
            if (draft == null) {
                Text(
                    text = stringResource(id = R.string.ai_budget_progress_placeholder),
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                Text(
                    text = stringResource(id = R.string.budget_spent_of, draft.spentAmountText, draft.amountText),
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                draft.remainingAmountText?.let { remaining ->
                    Text(
                        text = stringResource(id = R.string.budget_left_amount, remaining),
                        color = MtColors.TextMuted,
                        style = MtTypography.smallCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DraftCreatedCard(
    label: String,
    draft: AiTransactionDraftUiModel?,
    draftState: AiDraftStateUiModel?,
    body: String,
    draftId: String?,
    warnings: List<String>,
    isConfirming: Boolean,
    isRejecting: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    primaryActionText: String,
    secondaryActionText: String,
    onPrimaryClick: (String) -> Unit,
    onSecondaryClick: (String) -> Unit,
    middleActionText: String? = null,
    onMiddleClick: ((String) -> Unit)? = null,
    onViewTransactionClick: (String) -> Unit,
    showLocation: Boolean,
    modifier: Modifier = Modifier,
) {
    AssistantCardFrame(modifier = modifier) {
        CardHeader(
            icon = Icons.Rounded.AutoAwesome,
            label = label,
            badge = null,
            type = draft?.type,
        )
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.Top,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = draft?.title ?: body,
                        color = MtColors.TextPrimary,
                        style = MtTypography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = draft?.note ?: stringResource(id = R.string.ai_added_via_chat),
                        color = MtColors.TextMuted,
                        style = MtTypography.smallCaption,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Text(
                    text = draft?.amountText.orEmpty(),
                    color = amountColor(draft?.type),
                    style = MtTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            DraftMetaPill(draft = draft)
            TransactionItemsPreview(draft = draft)
            if (showLocation && draft?.hasLocation == true) {
                LocationCard(draft = draft)
            }
            warnings.take(1).forEach { warning ->
                Text(
                    text = warning,
                    color = MtColors.Warning,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        CardFooter(
            draftId = draftId,
            draftState = draftState,
            isPrimaryLoading = isConfirming,
            isSecondaryLoading = isRejecting,
            isConfirmed = isConfirmed,
            isRejected = isRejected,
            primaryText = primaryActionText,
            secondaryText = secondaryActionText,
            onPrimaryClick = onPrimaryClick,
            onSecondaryClick = onSecondaryClick,
            middleText = middleActionText,
            onMiddleClick = onMiddleClick,
            onViewTransactionClick = onViewTransactionClick,
            onViewBudgetClick = {},
        )
    }
}

@Composable
private fun AiClarificationBubble(
    message: AiChatMessageUiModel,
    onSuggestedOptionClick: (AiSuggestedOptionUiModel) -> Unit,
    modifier: Modifier = Modifier,
    isLastestMessage: Boolean = false
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AssistantTextBubble(message = message, leadingIcon = Icons.Rounded.AutoAwesome)
        if (message.suggestedOptions.isNotEmpty() && isLastestMessage) {
            Spacer(modifier = Modifier.height(MtSpacing.xs))
            AiSuggestedOptionsRow(
                options = message.suggestedOptions,
                onOptionClick = onSuggestedOptionClick,
            )
        }
    }
}

@Composable
private fun AiReportSummaryBubble(
    message: AiChatMessageUiModel,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        AssistantTextBubble(
            message = message,
            leadingIcon = Icons.Rounded.BarChart,
        )
        if (message.reportCards.isNotEmpty()) {
            Spacer(modifier = Modifier.height(MtSpacing.xs))
            ReportCardsRow(cards = message.reportCards)
        }
    }
}

@Composable
private fun ReportCardsRow(
    cards: List<AiReportCardUiModel>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(start = 42.dp, end = MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        cards.take(3).forEach { card ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MtShapes.large,
                color = MtColors.SurfaceCard.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(MtColors.AccentBlue.copy(alpha = 0.16f), MtShapes.pill),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BarChart,
                            contentDescription = null,
                            tint = MtColors.AccentBlue,
                            modifier = Modifier.size(17.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = card.title,
                            color = MtColors.TextSecondary,
                            style = MtTypography.smallCaption,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        card.subtitle?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                color = MtColors.TextMuted,
                                style = MtTypography.smallCaption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        card.value?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                color = MtColors.TextPrimary,
                                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        card.trend?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                color = MtColors.Success,
                                style = MtTypography.smallCaption,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssistantCardFrame(
    modifier: Modifier = Modifier,
    avatarIcon: ImageVector = Icons.Rounded.AutoAwesome,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val cardMaxWidth = maxWidth * DraftCardMaxWidthFraction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            AiSmallAvatar(icon = avatarIcon)
            Surface(
                modifier = Modifier
                    .widthIn(max = cardMaxWidth)
                    .widthIn(max = 360.dp),
                shape = MtShapes.card,
                color = MtColors.SurfaceCard.copy(alpha = 0.64f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
            ) {
                Column(content = content)
            }
        }
    }
}

@Composable
private fun CardHeader(
    icon: ImageVector,
    label: String,
    badge: String?,
    type: String?,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MtColors.SurfaceCard.copy(alpha = 0.40f))
            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(26.dp)
                .background(MtColors.SecondaryAccent.copy(alpha = 0.18f), MtShapes.pill),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MtColors.SecondaryAccent,
                modifier = Modifier.size(15.dp),
            )
        }
        Text(
            text = label,
            color = MtColors.TextPrimary,
            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            modifier = Modifier.weight(1f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        val chipText = badge ?: type?.uppercase()
        if (!chipText.isNullOrBlank()) {
            TypeBadge(text = chipText, isIncome = type.equals("income", ignoreCase = true))
        }
    }
}

@Composable
private fun TypeBadge(text: String, isIncome: Boolean) {
    val color = if (isIncome) MtColors.Success else MtColors.Danger
    Surface(
        shape = MtShapes.pill,
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.42f)),
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xxs),
            color = color,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DraftMetaPill(draft: AiTransactionDraftUiModel?) {
    Surface(
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.66f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetaItem(
                    icon = Icons.Rounded.Category,
                    text = draft?.categoryDisplayName?.takeIf { it.isNotBlank() }
                        ?: draft?.categoryName
                        ?: draft?.categoryId?.let { stringResource(id = R.string.ai_category_selected) }
                        ?: stringResource(id = R.string.ai_choose_category),
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .background(MtColors.TextMuted.copy(alpha = 0.46f), MtShapes.pill),
                )
                MetaItem(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    text = draft?.walletName
                        ?: draft?.walletId?.let { stringResource(id = R.string.ai_wallet_selected) }
                        ?: stringResource(id = R.string.ai_choose_wallet),
                    modifier = Modifier.weight(1f),
                )
            }
            draft?.dateText?.takeIf { it.isNotBlank() }?.let { dateText ->
                MetaItem(
                    icon = Icons.Rounded.CalendarMonth,
                    text = dateText,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun MetaItem(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MtColors.Warning,
            modifier = Modifier.size(15.dp),
        )
        Text(
            text = text,
            color = MtColors.TextSecondary,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun LocationCard(draft: AiTransactionDraftUiModel) {
    Surface(
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(MtColors.Background.copy(alpha = 0.72f), MtShapes.pill),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = null,
                    tint = MtColors.AccentBlue,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = draft.placeName ?: stringResource(id = R.string.ai_location_detected),
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                draft.address?.let {
                    Text(
                        text = it,
                        color = MtColors.TextMuted,
                        style = MtTypography.smallCaption,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReceiptThumbnail(hasImage: Boolean) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .clip(MtShapes.large)
            .background(
                brush = Brush.linearGradient(
                    colors = if (hasImage) {
                        listOf(MtColors.TextSecondary.copy(alpha = 0.58f), MtColors.SurfaceCardAlt)
                    } else {
                        listOf(MtColors.SurfaceCardAlt, MtColors.Muted.copy(alpha = 0.74f))
                    },
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
            contentDescription = null,
            tint = MtColors.TextSecondary,
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun TransactionItemsPreview(draft: AiTransactionDraftUiModel?) {
    val items = draft?.items.orEmpty()
    val itemCount = draft?.itemCount ?: items.size
    if (itemCount <= 0) return

    Surface(
        modifier = Modifier
            .padding(horizontal = MtSpacing.md)
            .fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.TextSecondary.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, MtColors.TextSecondary.copy(alpha = 0.12f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = pluralStringResource(
                        id = R.plurals.ai_transaction_items_count,
                        count = itemCount,
                        itemCount,
                    ),
                    color = MtColors.TextSecondary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                draft?.itemsTotalText?.takeIf { it.isNotBlank() }?.let { total ->
                    Text(
                        text = total,
                        color = MtColors.TextPrimary,
                        style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            items.take(MaxPreviewItems).forEach { item ->
                TransactionItemPreviewRow(item = item)
            }
            val hiddenCount = itemCount - MaxPreviewItems
            if (hiddenCount > 0) {
                Text(
                    text = stringResource(id = R.string.ai_transaction_items_more, hiddenCount),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TransactionItemPreviewRow(item: AiTransactionDraftItemUiModel) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "•",
            color = MtColors.SecondaryAccent,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = item.name,
            color = MtColors.TextPrimary,
            style = MtTypography.smallCaption,
            modifier = Modifier.weight(1f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = item.amountText ?: "—",
            color = MtColors.TextSecondary,
            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun CardFooter(
    draftId: String?,
    draftState: AiDraftStateUiModel?,
    isPrimaryLoading: Boolean,
    isSecondaryLoading: Boolean,
    isConfirmed: Boolean,
    isRejected: Boolean,
    primaryText: String,
    secondaryText: String,
    onPrimaryClick: (String) -> Unit,
    onSecondaryClick: (String) -> Unit,
    middleText: String? = null,
    onMiddleClick: ((String) -> Unit)? = null,
    onViewTransactionClick: (String) -> Unit,
    onViewBudgetClick: (String) -> Unit,
) {
    val effectiveState = draftState?.let {
        when {
            isConfirmed -> it.copy(
                status = AiDraftStatusUiModel.Confirmed,
                canConfirm = false,
                canReject = false
            )

            isRejected -> it.copy(
                status = AiDraftStatusUiModel.Rejected,
                canConfirm = false,
                canReject = false
            )

            else -> it
        }
    } ?: when {
        isConfirmed && !draftId.isNullOrBlank() -> AiDraftStateUiModel(
            draftId = draftId,
            status = AiDraftStatusUiModel.Confirmed,
            transactionId = null,
            budgetId = null,
            confirmedAt = null,
            rejectedAt = null,
            updatedAt = null,
            canConfirm = false,
            canReject = false,
        )

        isRejected && !draftId.isNullOrBlank() -> AiDraftStateUiModel(
            draftId = draftId,
            status = AiDraftStatusUiModel.Rejected,
            transactionId = null,
            budgetId = null,
            confirmedAt = null,
            rejectedAt = null,
            updatedAt = null,
            canConfirm = false,
            canReject = false,
        )

        else -> null
    }
    Column(
        modifier = Modifier.padding(
            start = MtSpacing.md,
            end = MtSpacing.md,
            bottom = MtSpacing.md
        ),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        when (effectiveState?.status) {
            AiDraftStatusUiModel.Confirmed -> {
                StatusPill(text = stringResource(id = R.string.ai_saved), positive = true)
                effectiveState.transactionId?.takeIf { it.isNotBlank() }?.let { transactionId ->
                    CompactAction(
                        text = stringResource(id = R.string.ai_view_transaction),
                        onClick = { onViewTransactionClick(transactionId) },
                        enabled = !isPrimaryLoading && !isSecondaryLoading,
                        loading = false,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                effectiveState.budgetId?.takeIf { it.isNotBlank() }?.let { budgetId ->
                    CompactAction(
                        text = stringResource(id = R.string.ai_view_budget),
                        onClick = { onViewBudgetClick(budgetId) },
                        enabled = !isPrimaryLoading && !isSecondaryLoading,
                        loading = false,
                        primary = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            AiDraftStatusUiModel.Rejected -> {
                StatusPill(text = stringResource(id = R.string.ai_discarded), positive = false)
                DraftStatusHelper(text = stringResource(id = R.string.ai_draft_discarded_helper))
            }

            AiDraftStatusUiModel.Expired -> {
                StatusPill(text = stringResource(id = R.string.ai_expired), positive = false)
                DraftStatusHelper(text = stringResource(id = R.string.ai_draft_expired_helper))
            }

            AiDraftStatusUiModel.Failed -> {
                StatusPill(text = stringResource(id = R.string.ai_failed), positive = false)
                DraftStatusHelper(text = stringResource(id = R.string.ai_draft_failed_helper))
            }

            AiDraftStatusUiModel.Unknown -> {
                StatusPill(
                    text = stringResource(id = R.string.ai_draft_status_unavailable),
                    positive = false
                )
                DraftStatusHelper(text = stringResource(id = R.string.ai_draft_status_unavailable_helper))
            }

            AiDraftStatusUiModel.Pending -> Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val resolvedDraftId = effectiveState.draftId
                CompactAction(
                    text = secondaryText,
                    onClick = { onSecondaryClick(resolvedDraftId) },
                    enabled = effectiveState.canReject && !isPrimaryLoading && !isSecondaryLoading,
                    loading = isSecondaryLoading,
                    modifier = Modifier.weight(1f),
                )
                if (!middleText.isNullOrBlank() && onMiddleClick != null) {
                    CompactAction(
                        text = middleText,
                        onClick = { onMiddleClick(resolvedDraftId) },
                        enabled = !isPrimaryLoading && !isSecondaryLoading,
                        loading = false,
                        modifier = Modifier.weight(1f),
                    )
                }
                CompactAction(
                    text = primaryText,
                    onClick = { onPrimaryClick(resolvedDraftId) },
                    enabled = effectiveState.canConfirm && !isPrimaryLoading && !isSecondaryLoading,
                    loading = isPrimaryLoading,
                    primary = true,
                    modifier = Modifier.weight(1f),
                )
            }

            null -> {
                if (draftId.isNullOrBlank()) {
                    Text(
                        text = stringResource(id = R.string.ai_draft_id_missing),
                        color = MtColors.Warning,
                        style = MtTypography.smallCaption,
                    )
                } else {
                    StatusPill(
                        text = stringResource(id = R.string.ai_draft_status_unavailable),
                        positive = false
                    )
                    DraftStatusHelper(text = stringResource(id = R.string.ai_draft_status_unavailable_helper))
                }
            }
        }
    }
}

@Composable
private fun DraftStatusHelper(text: String) {
    Text(
        text = text,
        color = MtColors.TextMuted,
        style = MtTypography.smallCaption,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CompactAction(
    text: String,
    onClick: () -> Unit,
    enabled: Boolean,
    loading: Boolean,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.heightIn(min = 38.dp),
        shape = MtShapes.pill,
        color = if (primary) MtColors.Primary.copy(alpha = 0.82f) else MtColors.TextSecondary.copy(
            alpha = 0.12f
        ),
        border = if (primary) null else BorderStroke(
            1.dp,
            MtColors.TextSecondary.copy(alpha = 0.18f)
        ),
    ) {
        Box(
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xxs),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = MtColors.TextPrimary,
                    strokeWidth = 2.dp,
                )
            } else {
                Text(
                    text = text,
                    color = MtColors.TextPrimary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun StatusPill(text: String, positive: Boolean) {
    Surface(
        shape = MtShapes.pill,
        color = if (positive) MtColors.Success.copy(alpha = 0.14f) else MtColors.Danger.copy(alpha = 0.14f),
        border = BorderStroke(
            1.dp,
            if (positive) MtColors.Success.copy(alpha = 0.28f) else MtColors.Danger.copy(alpha = 0.28f)
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (positive) MtColors.Success else MtColors.Danger,
                modifier = Modifier.size(14.dp),
            )
            Text(text = text, color = MtColors.TextPrimary, style = MtTypography.smallCaption)
        }
    }
}

@Composable
private fun AiLoadingBubble(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * MessageMaxWidthFraction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AiSmallAvatar(icon = Icons.Rounded.HourglassTop)
            Surface(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                shape = AssistantBubbleShape,
                color = MtColors.SurfaceCard.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.16f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(15.dp),
                        color = MtColors.Primary,
                        strokeWidth = 2.dp
                    )
                    Text(
                        text = stringResource(id = R.string.ai_loading_response),
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun AiErrorBubble(modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * MessageMaxWidthFraction
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.Top,
        ) {
            AiSmallAvatar(icon = Icons.Rounded.ErrorOutline)
            Surface(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                shape = AssistantBubbleShape,
                color = MtColors.SurfaceCard.copy(alpha = 0.62f),
                border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.24f)),
            ) {
                Text(
                    text = stringResource(id = R.string.ai_service_unavailable),
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    color = MtColors.TextPrimary,
                    style = MtTypography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun AiSmallAvatar(icon: ImageVector) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .background(MtColors.TextPrimary.copy(alpha = 0.10f), MtShapes.pill),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MtColors.TextPrimary,
            modifier = Modifier.size(15.dp),
        )
    }
}

private fun amountColor(type: String?): Color {
    return if (type.equals("income", ignoreCase = true)) MtColors.Success else MtColors.Danger
}

private fun statusLabel(status: AiDraftStatusUiModel): String {
    return when (status) {
        AiDraftStatusUiModel.Pending -> "Review"
        AiDraftStatusUiModel.Confirmed -> "Saved"
        AiDraftStatusUiModel.Rejected -> "Discarded"
        AiDraftStatusUiModel.Expired -> "Expired"
        AiDraftStatusUiModel.Failed -> "Failed"
        AiDraftStatusUiModel.Unknown -> "Review"
    }
}

private val UserBubbleShape = RoundedCornerShape(
    topStart = 22.dp,
    topEnd = 22.dp,
    bottomStart = 22.dp,
    bottomEnd = 8.dp,
)

private val AssistantBubbleShape = RoundedCornerShape(
    topStart = 10.dp,
    topEnd = 22.dp,
    bottomStart = 22.dp,
    bottomEnd = 22.dp,
)
