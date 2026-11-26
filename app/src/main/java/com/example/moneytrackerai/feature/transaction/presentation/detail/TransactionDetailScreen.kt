package com.example.moneytrackerai.feature.transaction.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.transaction.domain.model.TransactionType
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.presentation.component.drawableRes
import com.example.moneytrackerai.feature.wallet.presentation.component.labelRes
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.SquareIconButton
import com.example.moneytrackerai.shared.component.location.LocationMapPreview
import com.example.moneytrackerai.shared.component.location.LocationMapPreviewUiModel
import com.example.moneytrackerai.shared.component.location.hasValidCoordinates
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
fun TransactionDetailScreen(
    uiState: TransactionDetailUiState,
    onEvent: (TransactionDetailUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(TransactionDetailBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.SecondaryAccent.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.92f, size.height * 0.2f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.12f),
                radius = size.minDimension * 0.6f,
                center = Offset(size.width * 0.12f, size.height * 0.95f),
            )
        }

        Column(modifier = Modifier.fillMaxSize()) {
            TransactionDetailHeader(
                onBackClick = { onEvent(TransactionDetailUiEvent.OnBackClick) },
                onEditClick = { onEvent(TransactionDetailUiEvent.OnEditClick) },
            )

            AnimatedContent(
                targetState = when {
                    uiState.isLoading -> "loading"
                    uiState.error != null -> "error"
                    uiState.transaction == null -> "empty"
                    else -> "content"
                },
                transitionSpec = {
                    fadeIn(tween(220)) + slideInVertically { it / 14 } togetherWith
                        fadeOut(tween(160)) + slideOutVertically { -it / 18 }
                },
                label = "transactionDetailState",
            ) { state ->
                when (state) {
                    "loading" -> TransactionDetailLoadingState()
                    "error" -> TransactionDetailErrorState(
                        message = uiState.error?.localizedMessage().orEmpty(),
                        onRetryClick = { onEvent(TransactionDetailUiEvent.OnRetryClick) },
                        onBackClick = { onEvent(TransactionDetailUiEvent.OnBackClick) },
                    )
                    "empty" -> TransactionDetailNotFoundState(
                        onBackClick = { onEvent(TransactionDetailUiEvent.OnBackClick) },
                    )
                    else -> TransactionDetailContent(
                        transaction = uiState.transaction,
                        onEvent = onEvent,
                    )
                }
            }
        }

        DeleteTransactionDialog(
            visible = uiState.showDeleteConfirmation,
            isDeleting = uiState.isDeleting,
            onDismissRequest = { onEvent(TransactionDetailUiEvent.OnDismissDeleteDialog) },
            onConfirmClick = { onEvent(TransactionDetailUiEvent.OnConfirmDeleteClick) },
        )
    }
}

@Composable
private fun TransactionDetailHeader(
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.96f),
    ) {
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .fillMaxWidth()
                .height(84.dp)
                .padding(horizontal = MtSpacing.lg),
            contentAlignment = Alignment.Center,
        ) {
            SquareIconButton(
                onClick = onBackClick,
                contentDescription = stringResource(id = R.string.common_back),
                emphasized = true,
                modifier = Modifier.align(Alignment.CenterStart),
            )
            Text(
                text = stringResource(id = R.string.transaction_detail_title),
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
                textAlign = TextAlign.Center,
            )
            SquareIconButton(
                onClick = onEditClick,
                contentDescription = stringResource(id = R.string.transaction_detail_edit),
                emphasized = true,
                icon = Icons.Rounded.Edit,
                modifier = Modifier.align(Alignment.CenterEnd),
            )
        }
    }
}

@Composable
private fun TransactionDetailContent(
    transaction: TransactionDetailUiModel?,
    onEvent: (TransactionDetailUiEvent) -> Unit,
) {
    if (transaction == null) return

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(
            start = MtSpacing.lg,
            end = MtSpacing.lg,
            top = MtSpacing.xl,
            bottom = MtSpacing.xxl,
        ),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        item {
            TransactionHeroCard(transaction = transaction)
        }
        item {
            TransactionQuickInfoCards(transaction = transaction)
        }
        transaction.location?.let { location ->
            item {
                SectionLabel(text = stringResource(id = R.string.add_transaction_location))
                Spacer(modifier = Modifier.height(MtSpacing.sm))
                TransactionLocationCard(location = location)
            }
        }
        item {
            AnimatedVisibility(visible = transaction.isAiDetection) {
                TransactionAiDetectedCard(
                    onViewBillClick = { onEvent(TransactionDetailUiEvent.OnViewBillClick) },
                    onAskAiClick = { onEvent(TransactionDetailUiEvent.OnAskAiClick) },
                )
            }
        }
        item {
            SectionLabel(text = stringResource(id = R.string.transaction_detail_items))
            Spacer(modifier = Modifier.height(MtSpacing.sm))
            TransactionItemsCard(transaction = transaction)
        }
        item {
            SectionLabel(text = stringResource(id = R.string.transaction_detail_attachment))
            Spacer(modifier = Modifier.height(MtSpacing.sm))
            TransactionAttachmentCard(
                imageUrl = transaction.imageUrls.firstOrNull(),
                onViewClick = { onEvent(TransactionDetailUiEvent.OnViewBillClick) },
            )
        }
        item {
            SectionLabel(text = stringResource(id = R.string.transaction_detail_note))
            Spacer(modifier = Modifier.height(MtSpacing.sm))
            TransactionNoteCard(note = transaction.note)
        }
        item {
            TransactionMetadataCard(
                createdAt = transaction.createdAtText,
                updatedAt = transaction.updatedAtText,
            )
        }
        item {
            TransactionBottomActions(
                onEditClick = { onEvent(TransactionDetailUiEvent.OnEditClick) },
                onDeleteClick = { onEvent(TransactionDetailUiEvent.OnDeleteClick) },
            )
        }
    }
}

@Composable
private fun TransactionHeroCard(
    transaction: TransactionDetailUiModel,
    modifier: Modifier = Modifier,
) {
    val isExpense = transaction.type == TransactionType.Expense
    val accent = if (isExpense) MtColors.Danger else MtColors.Success
    val walletType = WalletType.fromKey(transaction.walletTypeKey)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        color = MtColors.SurfaceCard.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.14f)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MtColors.Primary.copy(alpha = 0.32f),
                            accent.copy(alpha = 0.22f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.58f),
                        )
                    )
                )
                .heightIn(min = 280.dp)
                .padding(MtSpacing.xl),
        ) {
            Icon(
                imageVector = Icons.Rounded.ReceiptLong,
                contentDescription = null,
                tint = MtColors.TextPrimary.copy(alpha = 0.06f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(142.dp),
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Surface(
                    shape = MtShapes.pill,
                    color = accent.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.38f)),
                ) {
                    Text(
                        text = if (isExpense) {
                            stringResource(id = R.string.transaction_detail_expense)
                        } else {
                            stringResource(id = R.string.transaction_detail_income)
                        },
                        modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.xs),
                        color = accent,
                        style = MtTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                Text(
                    text = transaction.signedAmountText,
                    color = MtColors.TextPrimary,
                    style = MtTypography.displayLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = transaction.title,
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = transaction.dateTimeText,
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(MtSpacing.lg))
                Surface(
                    shape = MtShapes.pill,
                    color = MtColors.SurfaceCardAlt.copy(alpha = 0.78f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                    ) {
                        CategoryIconView(
                            iconKey = transaction.categoryIconKey,
                            size = 26.dp,
                            backgroundColor = MtColors.Transparent,
                            accentColor = MtColors.Warning,
                        )
                        Text(
                            text = transaction.categoryName,
                            color = MtColors.TextPrimary,
                            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Text(
                            text = "•",
                            color = MtColors.TextMuted,
                            style = MtTypography.bodyMedium,
                        )
                        Icon(
                            painter = painterResource(id = walletType.drawableRes()),
                            contentDescription = null,
                            tint = MtColors.Primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = transaction.walletName,
                            color = MtColors.TextPrimary,
                            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionQuickInfoCards(transaction: TransactionDetailUiModel) {
    val walletType = WalletType.fromKey(transaction.walletTypeKey)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        QuickInfoCard(
            label = stringResource(id = R.string.transaction_detail_wallet),
            value = transaction.walletName,
            icon = null,
            iconPainter = walletType.drawableRes(),
            modifier = Modifier.weight(1f),
        )
        QuickInfoCard(
            label = stringResource(id = R.string.transaction_detail_category),
            value = transaction.categoryName,
            icon = null,
            iconKey = transaction.categoryIconKey,
            modifier = Modifier.weight(1f),
        )
        QuickInfoCard(
            label = stringResource(id = R.string.transaction_detail_date_time),
            value = transaction.dateText,
            secondaryValue = transaction.timeText,
            icon = Icons.Rounded.CalendarMonth,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun QuickInfoCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    secondaryValue: String? = null,
    icon: ImageVector? = null,
    iconPainter: Int? = null,
    iconKey: String? = null,
) {
    Surface(
        modifier = modifier.heightIn(min = 126.dp),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                when {
                    iconKey != null -> CategoryIconView(
                        iconKey = iconKey,
                        size = 28.dp,
                        backgroundColor = MtColors.Transparent,
                        accentColor = MtColors.TextSecondary,
                    )
                    iconPainter != null -> Icon(
                        painter = painterResource(id = iconPainter),
                        contentDescription = null,
                        tint = MtColors.Primary,
                        modifier = Modifier.size(18.dp),
                    )
                    icon != null -> Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MtColors.TextSecondary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = label.uppercase(LocaleForUi),
                color = MtColors.TextMuted,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                color = MtColors.TextPrimary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (secondaryValue != null) {
                Text(
                    text = secondaryValue,
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun TransactionAiDetectedCard(
    onViewBillClick: () -> Unit,
    onAskAiClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, MtColors.SecondaryAccent.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.SecondaryAccent.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MtColors.SecondaryAccent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xxs)) {
                    Text(
                        text = stringResource(id = R.string.transaction_detail_ai_detected),
                        color = MtColors.TextPrimary,
                        style = MtTypography.titleMedium,
                    )
                    Text(
                        text = stringResource(id = R.string.transaction_detail_ai_detected_description),
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                MtOutlinedButton(
                    text = stringResource(id = R.string.transaction_detail_view_bill),
                    onClick = onViewBillClick,
                    modifier = Modifier.weight(1f),
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.transaction_detail_ask_ai),
                    onClick = onAskAiClick,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun TransactionLocationCard(
    location: TransactionDetailLocationUiModel,
    modifier: Modifier = Modifier,
) {
    val mapLocation = location.toLocationMapPreview()
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.64f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.10f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.md),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(MtShapes.pill)
                        .background(MtColors.AccentBlue.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocationOn,
                        contentDescription = null,
                        tint = MtColors.AccentBlue,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = location.name
                            ?: location.address
                            ?: stringResource(id = R.string.ai_location_detected),
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    location.address?.takeIf { it.isNotBlank() }?.let { address ->
                        Text(
                            text = address,
                            color = MtColors.TextSecondary,
                            style = MtTypography.caption,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            if (mapLocation.hasValidCoordinates()) {
                LocationMapPreview(
                    location = mapLocation,
                    height = 164.dp,
                    mapPreviewTestTag = "TransactionDetailMapPreview",
                    markerTestTag = "TransactionDetailMapMarker",
                )
            }
        }
    }
}

private fun TransactionDetailLocationUiModel.toLocationMapPreview(): LocationMapPreviewUiModel {
    return LocationMapPreviewUiModel(
        name = name,
        address = address,
        latitude = latitude,
        longitude = longitude,
    )
}

@Composable
private fun TransactionItemsCard(transaction: TransactionDetailUiModel) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.78f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        Column(modifier = Modifier.padding(MtSpacing.lg)) {
            if (transaction.items.isEmpty()) {
                EmptyTextCard(text = stringResource(id = R.string.transaction_detail_no_items))
            } else {
                transaction.items.forEachIndexed { index, item ->
                    TransactionItemRow(item = item)
                    if (index != transaction.items.lastIndex) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(MtColors.TextPrimary.copy(alpha = 0.08f)),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(MtSpacing.md))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(id = R.string.transaction_detail_items_total),
                        color = MtColors.TextMuted,
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = transaction.itemsTotalText,
                        color = MtColors.TextPrimary,
                        style = MtTypography.titleMedium,
                    )
                }
                if (transaction.isItemsTotalMismatch) {
                    Spacer(modifier = Modifier.height(MtSpacing.md))
                    Surface(
                        shape = MtShapes.pill,
                        color = MtColors.Warning.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, MtColors.Warning.copy(alpha = 0.45f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MtColors.Warning,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(id = R.string.transaction_detail_items_mismatch),
                                color = MtColors.Warning,
                                style = MtTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionItemRow(item: TransactionItemDetailUiModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            ) {
                Text(
                    text = item.name,
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (item.isAiDetection || item.isAutoGenerated) {
                    Surface(
                        shape = MtShapes.pill,
                        color = MtColors.SecondaryAccent.copy(alpha = 0.18f),
                    ) {
                        Text(
                            text = stringResource(id = R.string.transaction_detail_ai_badge),
                            modifier = Modifier.padding(horizontal = MtSpacing.xs, vertical = 2.dp),
                            color = MtColors.SecondaryAccent,
                            style = MtTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
            Text(
                text = buildString {
                    append(item.quantityText)
                    item.unitPriceText?.let { append(" x ").append(it) }
                },
                color = MtColors.TextSecondary,
                style = MtTypography.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = item.amountText,
            color = MtColors.TextPrimary,
            style = MtTypography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TransactionAttachmentCard(
    imageUrl: String?,
    onViewClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.62f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        if (imageUrl.isNullOrBlank()) {
            EmptyTextCard(
                text = stringResource(id = R.string.transaction_detail_no_attachment),
                modifier = Modifier.padding(MtSpacing.lg),
            )
        } else {
            val context = LocalContext.current
            Column(
                modifier = Modifier.padding(MtSpacing.lg),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(MtShapes.xLarge)
                        .background(MtColors.SurfaceCardAlt)
                        .clickable(onClick = onViewClick),
                    contentAlignment = Alignment.Center,
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = stringResource(id = R.string.transaction_detail_attachment_image),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Image,
                        contentDescription = null,
                        tint = MtColors.AccentBlue,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = stringResource(id = R.string.transaction_detail_attachment_image),
                        color = MtColors.TextSecondary,
                        style = MtTypography.caption,
                        modifier = Modifier.weight(1f),
                    )
                    SmallPillAction(
                        text = stringResource(id = R.string.transaction_detail_view_image),
                        icon = Icons.Rounded.OpenInNew,
                        onClick = onViewClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallPillAction(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = MtShapes.pill,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.12f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MtColors.TextSecondary,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = text,
                color = MtColors.TextPrimary,
                style = MtTypography.caption.copy(fontWeight = FontWeight.SemiBold),
            )
        }
    }
}

@Composable
private fun TransactionNoteCard(note: String?) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        Text(
            text = note?.takeIf { it.isNotBlank() } ?: stringResource(id = R.string.transaction_detail_no_note),
            modifier = Modifier.padding(MtSpacing.lg),
            color = if (note.isNullOrBlank()) MtColors.TextMuted else MtColors.TextPrimary,
            style = MtTypography.bodyLarge,
        )
    }
}

@Composable
private fun TransactionMetadataCard(
    createdAt: String,
    updatedAt: String?,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            MetadataRow(
                label = stringResource(id = R.string.transaction_detail_created),
                value = createdAt,
            )
            if (updatedAt != null) {
                MetadataRow(
                    label = stringResource(id = R.string.transaction_detail_updated),
                    value = updatedAt,
                )
            }
        }
    }
}

@Composable
private fun MetadataRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label.uppercase(LocaleForUi),
            color = MtColors.TextMuted,
            style = MtTypography.caption.copy(fontWeight = FontWeight.SemiBold),
        )
        Text(
            text = value,
            color = MtColors.TextSecondary,
            style = MtTypography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun TransactionBottomActions(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        MtPrimaryButton(
            text = stringResource(id = R.string.transaction_detail_edit),
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth(),
        )
        Surface(
            onClick = onDeleteClick,
            shape = MtShapes.pill,
            color = MtColors.Transparent,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = MtSpacing.lg, vertical = MtSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = null,
                    tint = MtColors.Danger,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(id = R.string.transaction_detail_delete),
                    color = MtColors.Danger,
                    style = MtTypography.button,
                )
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(LocaleForUi),
        color = MtColors.TextPrimary.copy(alpha = 0.88f),
        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
    )
}

@Composable
private fun EmptyTextCard(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = MtSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = MtColors.TextMuted,
            style = MtTypography.bodyMedium,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun TransactionDetailLoadingState() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MtSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        repeat(5) { index ->
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (index == 0) 250.dp else 112.dp),
                shape = if (index == 0) RoundedCornerShape(30.dp) else MtShapes.xLarge,
                color = MtColors.SurfaceCard.copy(alpha = 0.34f),
                border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.08f)),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (index == 0) {
                        CircularProgressIndicator(
                            color = MtColors.Primary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(36.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionDetailErrorState(
    message: String,
    onRetryClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MtSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.38f)),
        ) {
            Column(
                modifier = Modifier.padding(MtSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Text(
                    text = stringResource(id = R.string.transaction_detail_load_error_title),
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                MtPrimaryButton(
                    text = stringResource(id = R.string.common_try_again),
                    onClick = onRetryClick,
                    modifier = Modifier.fillMaxWidth(),
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_back),
                    onClick = onBackClick,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun TransactionDetailNotFoundState(onBackClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(MtSpacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(id = R.string.transaction_detail_not_found),
            color = MtColors.TextPrimary,
            style = MtTypography.titleLarge,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(MtSpacing.lg))
        MtPrimaryButton(
            text = stringResource(id = R.string.common_back),
            onClick = onBackClick,
        )
    }
}

@Composable
private fun DeleteTransactionDialog(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    if (!visible) return

    AlertDialog(
        onDismissRequest = onDismissRequest,
        containerColor = MtColors.SurfaceCardAlt,
        titleContentColor = MtColors.TextPrimary,
        textContentColor = MtColors.TextSecondary,
        title = {
            Text(
                text = stringResource(id = R.string.transaction_detail_delete_title),
                style = MtTypography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(id = R.string.transaction_detail_delete_message),
                style = MtTypography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmClick,
                enabled = !isDeleting,
                shape = MtShapes.pill,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MtColors.Danger,
                    contentColor = MtColors.TextPrimary,
                    disabledContainerColor = MtColors.Muted,
                    disabledContentColor = MtColors.TextMuted,
                ),
            ) {
                if (isDeleting) {
                    CircularProgressIndicator(
                        color = MtColors.TextPrimary,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                } else {
                    Text(
                        text = stringResource(id = R.string.transaction_detail_delete_confirm),
                        style = MtTypography.button,
                    )
                }
            }
        },
        dismissButton = {
            MtOutlinedButton(
                text = stringResource(id = R.string.common_cancel),
                onClick = onDismissRequest,
                enabled = !isDeleting,
            )
        },
    )
}

private fun String.toAttachmentName(): String {
    return substringAfterLast('/').substringBefore('?').takeIf { it.isNotBlank() }
        ?: "Transaction bill"
}

private val TransactionDetailBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFBBA7DC),
        MtColors.SurfaceCard.copy(alpha = 0.92f),
        MtColors.Background,
    )
)

private val LocaleForUi = java.util.Locale.US
