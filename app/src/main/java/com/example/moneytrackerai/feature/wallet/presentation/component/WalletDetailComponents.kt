package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTheme
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.presentation.WalletUiModel
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor
import com.example.moneytrackerai.feature.wallet.presentation.detail.WalletDetailStatType
import com.example.moneytrackerai.feature.wallet.presentation.detail.WalletDetailStatUiModel
import com.example.moneytrackerai.feature.wallet.presentation.detail.WalletRecentTransactionUiModel
import com.example.moneytrackerai.feature.wallet.presentation.detail.WalletTransactionType
import com.example.moneytrackerai.shared.component.CategoryIconView
import com.example.moneytrackerai.shared.component.SquareIconButton

@Composable
fun WalletDetailHeader(
    title: String,
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    editIcon: ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        SquareIconButton(
            onClick = onBackClick,
            contentDescription = stringResource(id = R.string.common_back),
            emphasized = true,
            modifier = Modifier.align(Alignment.CenterStart),
        )
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
        )
        SquareIconButton(
            onClick = onEditClick,
            contentDescription = stringResource(id = R.string.wallet_detail_cd_edit),
            emphasized = true,
            icon = editIcon,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
fun WalletHeroDetailCard(
    wallet: WalletUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = WalletThemeColor.fromKey(wallet.colorKey.orEmpty()).toAccentColor()
    val walletTypeLabel = stringResource(id = wallet.type.labelRes())
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.28f),
        border = BorderStroke(1.dp, MtColors.TextPrimary.copy(alpha = 0.11f)),
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.24f),
                            MtColors.TextPrimary.copy(alpha = 0.06f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.42f),
                        )
                    )
                )
                .padding(MtSpacing.lg),
        ) {
            Icon(
                painter = painterResource(id = wallet.iconRes),
                contentDescription = null,
                tint = MtColors.TextPrimary.copy(alpha = 0.07f),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .offset(x = 18.dp, y = 8.dp)
                    .size(108.dp),
            )
            Column(
                verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = wallet.name,
                            color = MtColors.TextPrimary,
                            style = MoneyTrackerTypography.titleLarge.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = walletTypeLabel,
                            color = MtColors.TextPrimary.copy(alpha = 0.68f),
                            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Medium),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    WalletHeroStatusCluster(
                        wallet = wallet,
                        walletTypeLabel = walletTypeLabel,
                    )
                }

                Column(
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(id = R.string.wallet_detail_current_balance),
                        color = MtColors.TextPrimary.copy(alpha = 0.7f),
                        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Medium),
                    )

                    Text(
                        text = wallet.balance,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.displayMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = wallet.currencyCode,
                        color = MtColors.TextPrimary.copy(alpha = 0.72f),
                        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    WalletHeroIconMark(
                        wallet = wallet,
                        accent = accent,
                    )
                }
            }
        }
    }
}

@Composable
private fun WalletHeroStatusCluster(
    wallet: WalletUiModel,
    walletTypeLabel: String,
) {
    val accent = WalletThemeColor.fromKey(wallet.colorKey.orEmpty()).toAccentColor()
    Column(
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        modifier = Modifier.widthIn(max = 124.dp),
    ) {
        if (wallet.isDefault) {
            StatusPill(
                text = stringResource(id = R.string.wallet_detail_default),
                accent = MtColors.Warning,
            )
        } else {
            WalletTypePill(
                text = walletTypeLabel,
                iconRes = wallet.iconRes,
                accent = accent,
            )
        }
        if (wallet.isExcluded) {
            StatusPill(
                text = stringResource(id = R.string.wallet_detail_excluded),
                accent = MtColors.Danger,
                muted = true,
            )
        }
    }
}

@Composable
private fun WalletTypePill(
    text: String,
    iconRes: Int,
    accent: Color,
) {
    Row(
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(MtColors.TextPrimary.copy(alpha = 0.12f))
            .border(1.dp, accent.copy(alpha = 0.62f), MtShapes.pill)
            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(MtShapes.pill)
                .background(accent.copy(alpha = 0.22f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = null,
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(13.dp),
            )
        }
        Text(
            text = text,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun WalletHeroIconMark(
    wallet: WalletUiModel,
    accent: Color,
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(MtShapes.large)
            .background(MtColors.TextPrimary.copy(alpha = 0.1f))
            .border(1.dp, accent.copy(alpha = 0.34f), MtShapes.large),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = wallet.iconRes),
            contentDescription = null,
            tint = MtColors.TextPrimary.copy(alpha = 0.78f),
            modifier = Modifier.size(22.dp),
        )
    }
}

@Composable
private fun StatusPill(
    text: String,
    accent: Color,
    muted: Boolean = false,
) {
    Text(
        text = text,
        color = if (muted) MtColors.TextPrimary.copy(alpha = 0.82f) else MtColors.TextPrimary,
        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier
            .clip(MtShapes.pill)
            .background(MtColors.TextPrimary.copy(alpha = if (muted) 0.08f else 0.1f))
            .border(1.dp, accent.copy(alpha = if (muted) 0.46f else 0.7f), MtShapes.pill)
            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xxs),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
fun WalletStatsRow(
    stats: List<WalletDetailStatUiModel>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        stats.forEachIndexed { index, stat ->
            EnterScale(index = index) {
                WalletStatCard(
                    stat = stat,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun WalletStatCard(
    stat: WalletDetailStatUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = when (stat.type) {
        WalletDetailStatType.Income -> MtColors.Success
        WalletDetailStatType.Expense -> MtColors.Danger
        WalletDetailStatType.Net -> if (stat.value.startsWith("-")) MtColors.Danger else MtColors.Success
    }
    val label = when (stat.type) {
        WalletDetailStatType.Income -> stringResource(id = R.string.wallet_detail_income)
        WalletDetailStatType.Expense -> stringResource(id = R.string.wallet_detail_expense)
        WalletDetailStatType.Net -> stringResource(id = R.string.wallet_detail_net)
    }
    Surface(
        modifier = modifier.heightIn(min = 96.dp),
        shape = MtShapes.large,
        color = MtColors.SurfaceCard.copy(alpha = 0.46f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.16f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.sm),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(MtShapes.pill)
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = when (stat.type) {
                        WalletDetailStatType.Income -> "+"
                        WalletDetailStatType.Expense -> "-"
                        WalletDetailStatType.Net -> "="
                    },
                    color = accent,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Text(
                text = label,
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stat.value,
                color = accent,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EnterScale(
    index: Int,
    content: @Composable () -> Unit,
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = true,
        enter = androidx.compose.animation.scaleIn(tween(180 + index * 40), initialScale = 0.96f) +
                androidx.compose.animation.fadeIn(tween(220 + index * 40)),
    ) {
        content()
    }
}

@Composable
fun WalletQuickActions(
    onIncomeClick: () -> Unit,
    onExpenseClick: () -> Unit,
    onTransferClick: () -> Unit,
    onReportClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        WalletQuickActionButton(
            label = stringResource(id = R.string.wallet_detail_income),
            iconRes = R.drawable.ic_home_receive,
            accent = MtColors.Success,
            onClick = onIncomeClick,
            modifier = Modifier.weight(1f),
        )
        WalletQuickActionButton(
            label = stringResource(id = R.string.wallet_detail_expense),
            iconRes = R.drawable.ic_home_send,
            accent = MtColors.Danger,
            onClick = onExpenseClick,
            modifier = Modifier.weight(1f),
        )
        WalletQuickActionButton(
            label = stringResource(id = R.string.wallet_detail_transfer),
            iconRes = R.drawable.ic_nav_activity,
            accent = MtColors.AccentBlue,
            onClick = onTransferClick,
            modifier = Modifier.weight(1f),
        )
        WalletQuickActionButton(
            label = stringResource(id = R.string.wallet_detail_report),
            iconRes = R.drawable.ic_report,
            accent = MtColors.Primary,
            onClick = onReportClick,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun WalletQuickActionButton(
    label: String,
    iconRes: Int,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = tween(120),
        label = "walletQuickActionScale",
    )
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        modifier = modifier
            .scale(scale)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCard.copy(alpha = 0.42f))
                .border(1.dp, accent.copy(alpha = 0.34f), MtShapes.large),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Text(
            text = label,
            color = MtColors.TextPrimary.copy(alpha = 0.82f),
            style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun WalletInsightCard(
    onViewDetailsClick: () -> Unit,
    onAskAiClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.58f),
        border = BorderStroke(1.dp, MtColors.Primary.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.Primary.copy(alpha = 0.15f))
                    .border(1.dp, MtColors.Primary.copy(alpha = 0.36f), MtShapes.pill),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "AI",
                    color = MtColors.SecondaryAccent,
                    style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Text(
                    text = stringResource(id = R.string.wallet_detail_insight_title),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = stringResource(id = R.string.wallet_detail_insight_text),
                    color = MtColors.TextPrimary.copy(alpha = 0.72f),
                    style = MoneyTrackerTypography.bodySmall,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                    TextAction(
                        text = stringResource(id = R.string.wallet_detail_view_details),
                        onClick = onViewDetailsClick,
                    )
                    TextAction(
                        text = stringResource(id = R.string.wallet_detail_ask_ai),
                        onClick = onAskAiClick,
                        muted = true,
                    )
                }
            }
        }
    }
}

@Composable
private fun TextAction(
    text: String,
    onClick: () -> Unit,
    muted: Boolean = false,
) {
    Text(
        text = text,
        color = if (muted) MtColors.TextSecondary else MtColors.Primary,
        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
        modifier = Modifier
            .clip(MtShapes.pill)
            .clickable(onClick = onClick)
            .padding(vertical = MtSpacing.xs),
    )
}

@Composable
fun WalletRecentTransactions(
    transactions: List<WalletRecentTransactionUiModel>,
    onSeeAllClick: () -> Unit,
    onTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        SectionHeader(
            title = stringResource(id = R.string.wallet_detail_recent_transactions),
            action = stringResource(id = R.string.wallet_detail_see_all),
            onActionClick = onSeeAllClick,
        )
        if (transactions.isEmpty()) {
            EmptyTransactionsCard()
        } else {
            transactions.forEachIndexed { index, transaction ->
                EnterScale(index = index) {
                    WalletRecentTransactionRow(
                        transaction = transaction,
                        onClick = { onTransactionClick(transaction.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    action: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier.weight(1f),
        )
        if (action != null && onActionClick != null) {
            Text(
                text = action,
                color = MtColors.Primary,
                style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .clickable(onClick = onActionClick)
                    .padding(MtSpacing.xs),
            )
        }
    }
}

@Composable
fun WalletRecentTransactionRow(
    transaction: WalletRecentTransactionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val amountColor =
        if (transaction.type == WalletTransactionType.Income) MtColors.Success else MtColors.Danger
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.transactionRow,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            CategoryIconView(
                iconKey = transaction.iconKey,
                size = 44.dp,
                backgroundColor = MtColors.SurfaceCard.copy(alpha = 0.86f),
                accentColor = if (transaction.type == WalletTransactionType.Income) MtColors.Success else MtColors.Warning,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.title,
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = transaction.subtitle,
                    color = MtColors.TextSecondary,
                    style = MoneyTrackerTypography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = transaction.amount,
                color = amountColor,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun WalletDescriptionCard(
    wallet: WalletUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = WalletThemeColor.fromKey(wallet.colorKey.orEmpty()).toAccentColor()
    val isEmpty = wallet.description.isNullOrBlank()
    val description = wallet.description
        ?: stringResource(id = R.string.wallet_detail_description_empty)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier.padding(MtSpacing.md),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(MtShapes.large)
                    .background(accent.copy(alpha = 0.14f))
                    .border(1.dp, accent.copy(alpha = 0.3f), MtShapes.large),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = wallet.iconRes),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                ) {
                    Text(
                        text = stringResource(id = R.string.wallet_detail_description_title),
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = stringResource(id = R.string.wallet_detail_description_badge),
                        color = accent,
                        style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.SemiBold),
                        modifier = Modifier
                            .clip(MtShapes.pill)
                            .background(accent.copy(alpha = 0.14f))
                            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
                    )
                }
                Text(
                    text = description,
                    color = if (isEmpty) {
                        MtColors.TextSecondary
                    } else {
                        MtColors.TextPrimary.copy(alpha = 0.86f)
                    },
                    style = MoneyTrackerTypography.bodyMedium,
                )
                if (isEmpty) {
                    Text(
                        text = stringResource(id = R.string.wallet_detail_description_hint),
                        color = MtColors.TextMuted,
                        style = MoneyTrackerTypography.caption,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTransactionsCard() {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.large,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.36f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = stringResource(id = R.string.wallet_detail_no_transactions),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(id = R.string.wallet_detail_no_transactions_description),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
            )
        }
    }
}

@Composable
fun WalletInformationCard(
    wallet: WalletUiModel,
    modifier: Modifier = Modifier,
) {
    val accent = WalletThemeColor.fromKey(wallet.colorKey.orEmpty()).toAccentColor()
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Text(
            text = stringResource(id = R.string.wallet_detail_information),
            color = MtColors.TextPrimary,
            style = MoneyTrackerTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MtShapes.xLarge,
            color = MtColors.SurfaceCard.copy(alpha = 0.5f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.28f)),
        ) {
            Column {
                InfoRow(
                    label = stringResource(id = R.string.wallet_detail_type),
                    value = stringResource(id = wallet.type.labelRes()),
                )
                InfoRow(
                    label = stringResource(id = R.string.wallet_detail_currency),
                    value = wallet.currencyCode,
                )
                InfoRow(
                    label = stringResource(id = R.string.wallet_detail_theme_color),
                    customValue = {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(MtShapes.pill)
                                .background(accent)
                                .border(
                                    1.dp,
                                    MtColors.TextPrimary.copy(alpha = 0.32f),
                                    MtShapes.pill
                                ),
                        )
                    },
                )
                InfoRow(
                    label = stringResource(id = R.string.wallet_detail_reports),
                    value = stringResource(
                        id = if (wallet.isExcluded) {
                            R.string.wallet_detail_excluded
                        } else {
                            R.string.wallet_detail_included
                        }
                    ),
                )
                InfoRow(
                    label = stringResource(id = R.string.wallet_detail_default_wallet),
                    customValue = {
                        ToggleVisual(enabled = wallet.isDefault)
                    },
                    showDivider = false,
                )
            }
        }
    }
}

@Composable
private fun InfoRow(
    label: String,
    value: String? = null,
    customValue: (@Composable () -> Unit)? = null,
    showDivider: Boolean = true,
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp)
                .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                modifier = Modifier.weight(1f),
            )
            if (customValue != null) {
                customValue()
            } else {
                Text(
                    text = value.orEmpty(),
                    color = MtColors.TextPrimary,
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    textAlign = TextAlign.End,
                )
            }
        }
        if (showDivider) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MtColors.Stroke.copy(alpha = 0.24f)),
            )
        }
    }
}

@Composable
private fun ToggleVisual(enabled: Boolean) {
    Box(
        modifier = Modifier
            .width(56.dp)
            .height(32.dp)
            .clip(MtShapes.pill)
            .background(if (enabled) MtColors.Primary else MtColors.Muted),
        contentAlignment = if (enabled) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .padding(4.dp)
                .size(24.dp)
                .clip(MtShapes.pill)
                .background(MtColors.TextPrimary),
        )
    }
}

@Composable
fun WalletDetailActions(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        MtPrimaryButton(
            text = stringResource(id = R.string.wallet_detail_edit_wallet),
            onClick = onEditClick,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = stringResource(id = R.string.wallet_detail_delete_wallet),
            color = MtColors.Danger,
            style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            modifier = Modifier
                .clip(MtShapes.pill)
                .clickable(onClick = onDeleteClick)
                .padding(horizontal = MtSpacing.lg, vertical = MtSpacing.sm),
        )
    }
}

@Composable
fun WalletDetailLoadingState() {
    Column(
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        LoadingBlock(height = 260.dp)
        Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
            LoadingBlock(modifier = Modifier.weight(1f), height = 110.dp)
            LoadingBlock(modifier = Modifier.weight(1f), height = 110.dp)
            LoadingBlock(modifier = Modifier.weight(1f), height = 110.dp)
        }
        LoadingBlock(height = 150.dp)
        LoadingBlock(height = 240.dp)
    }
}

@Composable
private fun LoadingBlock(
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCard.copy(alpha = 0.42f),
        border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.24f)),
    ) {}
}

@Composable
fun WalletDetailErrorState(
    message: String,
    onRetryClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MtShapes.xLarge,
        color = MtColors.SurfaceCardAlt.copy(alpha = 0.84f),
        border = BorderStroke(1.dp, MtColors.Danger.copy(alpha = 0.42f)),
    ) {
        Column(
            modifier = Modifier.padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(id = R.string.wallet_detail_error_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.caption,
                textAlign = TextAlign.Center,
            )
            MtOutlinedButton(
                text = stringResource(id = R.string.common_retry),
                onClick = onRetryClick,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletDeleteConfirmationSheet(
    visible: Boolean,
    isDeleting: Boolean,
    onDismissRequest: () -> Unit,
    onConfirmClick: () -> Unit,
) {
    if (!visible) return

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MtColors.SurfaceCardAlt,
        contentColor = MtColors.TextPrimary,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = MtSpacing.sm, bottom = MtSpacing.xs)
                    .size(width = 42.dp, height = 4.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.TextSecondary.copy(alpha = 0.32f)),
            )
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = stringResource(id = R.string.wallet_detail_delete_confirm_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = stringResource(id = R.string.wallet_detail_delete_confirm_message),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodySmall,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_cancel),
                    onClick = onDismissRequest,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                )
                MtPrimaryButton(
                    text = stringResource(id = R.string.wallet_detail_delete_wallet),
                    onClick = onConfirmClick,
                    modifier = Modifier.weight(1f),
                    enabled = !isDeleting,
                    isLoading = isDeleting,
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun WalletHeroDetailCardDefaultPreview() {
    WalletHeroPreviewContainer {
        WalletHeroDetailCard(
            wallet = walletHeroPreviewWallet(
                name = "Main Checking",
                type = WalletType.BankAccount,
                balance = "$12,450.00",
                currencyCode = "USD",
                colorKey = WalletThemeColor.Purple.key,
                isDefault = true,
                iconRes = R.drawable.ic_wallet_bank,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun WalletHeroDetailCardCashPreview() {
    WalletHeroPreviewContainer {
        WalletHeroDetailCard(
            wallet = walletHeroPreviewWallet(
                name = "Daily Cash",
                type = WalletType.Cash,
                balance = "100,000 VND",
                currencyCode = "VND",
                colorKey = WalletThemeColor.Blue.key,
                iconRes = R.drawable.ic_wallet_cash,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun WalletHeroDetailCardExcludedPreview() {
    WalletHeroPreviewContainer {
        WalletHeroDetailCard(
            wallet = walletHeroPreviewWallet(
                name = "Work Reimbursements",
                type = WalletType.EWallet,
                balance = "$540.25",
                currencyCode = "USD",
                colorKey = WalletThemeColor.Pink.key,
                isExcluded = true,
                iconRes = R.drawable.ic_wallet_phone,
            ),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun WalletHeroDetailCardLongNamePreview() {
    WalletHeroPreviewContainer {
        WalletHeroDetailCard(
            wallet = walletHeroPreviewWallet(
                name = "Very Long Emergency Savings Wallet For Family Goals",
                type = WalletType.Savings,
                balance = "$124,562.90",
                currencyCode = "USD",
                colorKey = WalletThemeColor.Green.key,
                iconRes = R.drawable.ic_wallet_savings,
            ),
        )
    }
}

@Composable
private fun WalletHeroPreviewContainer(content: @Composable () -> Unit) {
    MtTheme {
        Box(
            modifier = Modifier
                .background(MtColors.Background)
                .padding(MtSpacing.lg),
        ) {
            content()
        }
    }
}

private fun walletHeroPreviewWallet(
    name: String,
    type: WalletType,
    balance: String,
    currencyCode: String,
    colorKey: String,
    iconRes: Int,
    isDefault: Boolean = false,
    isExcluded: Boolean = false,
): WalletUiModel {
    return WalletUiModel(
        id = name,
        name = name,
        balance = balance,
        currencyCode = currencyCode,
        type = type,
        description = null,
        colorKey = colorKey,
        isDefault = isDefault,
        isExcluded = isExcluded,
        iconKey = null,
        iconRes = iconRes,
    )
}
