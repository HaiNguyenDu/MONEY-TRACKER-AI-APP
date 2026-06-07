package com.example.moneytrackerai.feature.ai_chat.presentation.component

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.example.moneytrackerai.feature.ai_chat.presentation.AiChatProgressStepUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiBudgetDraftUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiDraftStateUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiDraftStatusUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiReportCardUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiSuggestedOptionUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiTransactionDraftUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.AiTransactionDraftItemUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.UploadStatusUiModel
import com.example.moneytrackerai.feature.ai_chat.presentation.hasLocation
import com.example.moneytrackerai.feature.ai_chat.presentation.transactionDraftLocationVisibility
import java.net.URL
import kotlin.math.max
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private const val MessageMaxWidthFraction = 0.70f
private const val DraftCardMaxWidthFraction = 0.84f
private const val MaxPreviewItems = 3
private const val MaxChatImagePreviewSidePx = 1280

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
    onRetryMessageClick: (String) -> Unit,
    isLastestMessage: Boolean,
    isTransactionDraftExpanded: Boolean = false,
    onTransactionDraftExpandedChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (message.role == AiChatMessageUiRole.User) {
        if (message.type == AiChatMessageUiType.UserImage) {
            UserImageBubble(message = message, modifier = modifier)
        } else {
            UserMessageBubble(message = message, modifier = modifier)
        }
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
            expanded = isTransactionDraftExpanded,
            onExpandedChange = onTransactionDraftExpandedChange,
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
            expanded = isTransactionDraftExpanded,
            onExpandedChange = onTransactionDraftExpandedChange,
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

        AiChatMessageUiType.Progress,
        AiChatMessageUiType.Loading,
            -> AiLoadingBubble(message = message, modifier = modifier)
        AiChatMessageUiType.Error -> AiErrorBubble(
            message = message,
            onRetryClick = { onRetryMessageClick(message.id) },
            modifier = modifier,
        )
        AiChatMessageUiType.UserImage -> UserImageBubble(message = message, modifier = modifier)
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
private fun UserImageBubble(
    message: AiChatMessageUiModel,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * MessageMaxWidthFraction
        val imageSource = message.localImageUri?.takeIf { it.isNotBlank() }
            ?: message.remoteImageUrl?.takeIf { it.isNotBlank() }
        val imageBitmap = rememberChatImageBitmap(imageSource)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            Surface(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                shape = UserBubbleShape,
                color = MtColors.Primary.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.10f)),
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.82f)
                            .heightIn(min = 176.dp, max = 260.dp)
                            .background(MtColors.TextPrimary.copy(alpha = 0.13f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (imageBitmap != null) {
                            Image(
                                bitmap = imageBitmap,
                                contentDescription = stringResource(id = R.string.ai_bill_image_description),
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Image,
                                contentDescription = stringResource(id = R.string.ai_bill_image_description),
                                tint = MtColors.TextPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            tint = MtColors.TextPrimary.copy(alpha = 0.82f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = uploadStatusText(message.uploadStatus),
                            color = MtColors.TextPrimary,
                            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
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
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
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
        expanded = expanded,
        onExpandedChange = onExpandedChange,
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
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val draft = message.draftTransaction
    DraftCreatedCard(
        label = stringResource(id = R.string.ai_draft_created_label),
        draft = draft,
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
        showLocation = draft?.hasLocation == true,
        headerIcon = Icons.Rounded.AutoAwesome,
        avatarIcon = Icons.Rounded.AutoAwesome,
        receiptImageUrl = draft?.imageUrl?.takeIf { it.isNotBlank() }
            ?: draft?.imageUrls?.firstOrNull { it.isNotBlank() },
        receiptBadge = draft?.source?.takeIf { it.equals("cache", ignoreCase = true) }?.uppercase(),
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier,
    )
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
    headerIcon: ImageVector = Icons.Rounded.AutoAwesome,
    avatarIcon: ImageVector = Icons.Rounded.AutoAwesome,
    receiptImageUrl: String? = null,
    receiptBadge: String? = null,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locationVisibility = transactionDraftLocationVisibility(
        expanded = expanded,
        draft = draft,
        showLocation = showLocation,
    )
    val chevronRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "transactionDraftExpandRotation",
    )
    AssistantCardFrame(
        modifier = modifier.testTag("TransactionDraftCard"),
        avatarIcon = avatarIcon,
    ) {
        Column(
            modifier = Modifier.animateContentSize(
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
            ),
        ) {
            CardHeader(
                icon = headerIcon,
                label = label,
                badge = null,
                type = draft?.type,
            )
            Column(
                modifier = Modifier.padding(MtSpacing.md),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                if (!receiptImageUrl.isNullOrBlank()) {
                    ReceiptPreviewStrip(
                        imageUrl = receiptImageUrl,
                        badge = receiptBadge,
                        confidence = draft?.confidence,
                    )
                }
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
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = draft?.amountText.orEmpty(),
                            color = amountColor(draft?.type),
                            style = MtTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        IconButton(
                            onClick = { onExpandedChange(!expanded) },
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("TransactionDraftExpandToggle"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = MtColors.TextSecondary,
                                modifier = Modifier
                                    .size(19.dp)
                                    .graphicsLayer(rotationZ = chevronRotation),
                            )
                        }
                    }
                }
                if (locationVisibility.showCollapsedLine && draft != null) {
                    CollapsedLocationLine(draft = draft)
                }
                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(animationSpec = tween(180)) + expandVertically(
                        animationSpec = tween(260, easing = FastOutSlowInEasing),
                    ),
                    exit = fadeOut(animationSpec = tween(140)) + shrinkVertically(
                        animationSpec = tween(220, easing = FastOutSlowInEasing),
                    ),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                        DraftMetaPill(draft = draft)
                        TransactionItemsPreview(draft = draft)
                        if (locationVisibility.showExpandedSection && draft != null) {
                            ExpandedLocationSection(draft = draft)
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
                }
                if (!expanded && warnings.isNotEmpty()) {
                    Text(
                        text = warnings.first(),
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
        val chipText = badge ?: type.toDraftTypeLabel()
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
private fun ReceiptPreviewStrip(
    imageUrl: String,
    badge: String?,
    confidence: Double?,
) {
    val imageBitmap = rememberChatImageBitmap(imageUrl)
    Surface(
        shape = MtShapes.large,
        color = MtColors.Primary.copy(alpha = 0.10f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.18f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MtSpacing.sm),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(MtShapes.medium)
                    .background(MtColors.SurfaceCardAlt.copy(alpha = 0.86f)),
                contentAlignment = Alignment.Center,
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = stringResource(id = R.string.ai_bill_image_description),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MtColors.TextSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs),
            ) {
                Text(
                    text = stringResource(id = R.string.ai_receipt_scanned_label).replace("\n", " "),
                    color = MtColors.TextPrimary,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = confidence?.let {
                        stringResource(
                            id = R.string.ai_confidence_percent,
                            (it * 100).roundToInt().coerceIn(0, 100),
                        )
                    }
                        ?: stringResource(id = R.string.ai_created_from_ai),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            badge?.takeIf { it.isNotBlank() }?.let {
                TypeBadge(text = it, isIncome = false)
            }
        }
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
private fun AiLoadingBubble(
    message: AiChatMessageUiModel,
    modifier: Modifier = Modifier,
) {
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
                        text = progressText(message.progressStep),
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                    )
                }
            }
        }
    }
}

@Composable
private fun AiErrorBubble(
    message: AiChatMessageUiModel,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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
                Column(
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Text(
                        text = message.errorTitle?.takeIf { it.isNotBlank() }
                            ?: stringResource(id = R.string.ai_service_unavailable),
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    message.text.takeIf { it.isNotBlank() }?.let { body ->
                        Text(
                            text = body,
                            color = MtColors.TextSecondary,
                            style = MtTypography.smallCaption,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (message.errorCanRetry) {
                        Surface(
                            onClick = onRetryClick,
                            shape = MtShapes.pill,
                            color = MtColors.Primary.copy(alpha = 0.78f),
                        ) {
                            Row(
                                modifier = Modifier.padding(
                                    horizontal = MtSpacing.sm,
                                    vertical = MtSpacing.xxs,
                                ),
                                horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = null,
                                    tint = MtColors.TextPrimary,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = stringResource(id = R.string.ai_retry),
                                    color = MtColors.TextPrimary,
                                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberChatImageBitmap(imageSource: String?): ImageBitmap? {
    val context = LocalContext.current
    var imageBitmap by remember(imageSource) { mutableStateOf<ImageBitmap?>(null) }

    LaunchedEffect(imageSource) {
        imageBitmap = imageSource
            ?.takeIf { it.isNotBlank() }
            ?.let { loadChatImageBitmap(context = context, source = it) }
    }

    return imageBitmap
}

private suspend fun loadChatImageBitmap(
    context: Context,
    source: String,
): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val bitmap = when {
            source.startsWith("http://", ignoreCase = true) ||
                source.startsWith("https://", ignoreCase = true) -> {
                URL(source).openStream().use(BitmapFactory::decodeStream)
            }
            else -> {
                context.contentResolver.openInputStream(Uri.parse(source))?.use(BitmapFactory::decodeStream)
            }
        } ?: return@runCatching null

        bitmap.scaledForChatPreview().asImageBitmap()
    }.getOrNull()
}

private fun Bitmap.scaledForChatPreview(): Bitmap {
    val largerSide = max(width, height)
    if (largerSide <= MaxChatImagePreviewSidePx) return this

    val scale = MaxChatImagePreviewSidePx.toFloat() / largerSide.toFloat()
    val targetWidth = (width * scale).roundToInt().coerceAtLeast(1)
    val targetHeight = (height * scale).roundToInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(this, targetWidth, targetHeight, true)
    if (scaled != this) recycle()
    return scaled
}

@Composable
private fun uploadStatusText(status: UploadStatusUiModel?): String {
    return when (status) {
        UploadStatusUiModel.LocalOnly -> stringResource(id = R.string.ai_bill_image_ready)
        UploadStatusUiModel.Uploading -> stringResource(id = R.string.ai_bill_uploading_image)
        UploadStatusUiModel.Uploaded -> stringResource(id = R.string.ai_bill_image_uploaded)
        UploadStatusUiModel.Failed -> stringResource(id = R.string.ai_bill_image_upload_failed)
        null -> stringResource(id = R.string.ai_bill_image_ready)
    }
}

@Composable
private fun progressText(step: AiChatProgressStepUiModel?): String {
    return when (step) {
        AiChatProgressStepUiModel.UploadingImage -> stringResource(id = R.string.ai_bill_uploading_image)
        AiChatProgressStepUiModel.ReadingReceipt -> stringResource(id = R.string.ai_bill_reading_receipt)
        AiChatProgressStepUiModel.ExtractingItems -> stringResource(id = R.string.ai_bill_extracting_items)
        AiChatProgressStepUiModel.BuildingDraft -> stringResource(id = R.string.ai_bill_building_draft)
        AiChatProgressStepUiModel.Done -> stringResource(id = R.string.ai_bill_done)
        null -> stringResource(id = R.string.ai_loading_response)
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

@Composable
private fun statusLabel(status: AiDraftStatusUiModel): String {
    return when (status) {
        AiDraftStatusUiModel.Pending -> stringResource(id = R.string.ai_status_review)
        AiDraftStatusUiModel.Confirmed -> stringResource(id = R.string.ai_saved)
        AiDraftStatusUiModel.Rejected -> stringResource(id = R.string.ai_discarded)
        AiDraftStatusUiModel.Expired -> stringResource(id = R.string.ai_expired)
        AiDraftStatusUiModel.Failed -> stringResource(id = R.string.ai_failed)
        AiDraftStatusUiModel.Unknown -> stringResource(id = R.string.ai_status_review)
    }
}

@Composable
private fun String?.toDraftTypeLabel(): String? {
    return when {
        equals("income", ignoreCase = true) -> stringResource(id = R.string.transaction_detail_income)
        equals("expense", ignoreCase = true) -> stringResource(id = R.string.transaction_detail_expense)
        isNullOrBlank() -> null
        else -> uppercase()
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
