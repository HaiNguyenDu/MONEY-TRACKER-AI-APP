package com.example.moneytrackerai.feature.report.presentation.full

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTheme
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.model.CategoryIcon
import com.example.moneytrackerai.shared.component.localizedMessage
import kotlin.math.max

@Composable
fun FullReportScreen(
    uiState: FullReportUiState,
    onEvent: (FullReportUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MtColors.Background,
                        MtColors.Primary.copy(alpha = 0.52f),
                        MtColors.SurfaceCardAlt,
                        MtColors.Background,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = MtSpacing.xl,
                top = MtSpacing.md,
                end = MtSpacing.xl,
                bottom = MtSpacing.xxl,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            item {
                FullReportHeader(
                    onBackClick = { onEvent(FullReportUiEvent.OnBackClick) },
                    onExportClick = { onEvent(FullReportUiEvent.OnExportClick) },
                    isRefreshing = uiState.isRefreshing,
                )
            }
            item {
                ReportPeriodSelector(
                    label = uiState.selectedMonthLabel,
                    onPreviousClick = { onEvent(FullReportUiEvent.OnPreviousPeriodClick) },
                    onNextClick = { onEvent(FullReportUiEvent.OnNextPeriodClick) },
                    onPeriodClick = { onEvent(FullReportUiEvent.OnPeriodClick) },
                )
            }
            item {
                ReportInternalTabs(
                    selectedTab = uiState.selectedTab,
                    onTabSelected = { onEvent(FullReportUiEvent.OnTabSelected(it)) },
                )
            }
            item {
                Crossfade(
                    targetState = uiState.isLoading,
                    animationSpec = tween(220),
                    label = "fullReportLoadingCrossfade",
                ) { loading ->
                    when {
                        loading -> ReportLoadingState()
                        uiState.error != null -> ReportErrorState(
                            message = uiState.error.localizedMessage(),
                            onRetryClick = { onEvent(FullReportUiEvent.OnRetryClick) },
                        )
                        uiState.isEmpty -> ReportEmptyState(
                            onAddTransactionClick = { onEvent(FullReportUiEvent.OnAddTransactionClick) },
                        )
                        else -> AnimatedContent(
                            targetState = uiState.selectedTab,
                            transitionSpec = {
                                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 12 })
                                    .togetherWith(
                                        fadeOut(tween(160)) + slideOutVertically(tween(160)) { -it / 14 },
                                    )
                                    .using(SizeTransform(clip = false))
                            },
                            label = "fullReportTabContent",
                        ) { tab ->
                            when (tab) {
                                FullReportTab.Overview -> ReportOverviewContent(
                                    uiState = uiState,
                                    onAskAiClick = { onEvent(FullReportUiEvent.OnAskAiClick) },
                                    onAddTransactionClick = { onEvent(FullReportUiEvent.OnAddTransactionClick) },
                                )
                                FullReportTab.Category -> ReportCategoryContent(
                                    categories = uiState.categories,
                                    totalExpense = uiState.overview?.totalExpense.orEmpty(),
                                    onCategoryClick = { onEvent(FullReportUiEvent.OnCategoryClick(it)) },
                                )
                                FullReportTab.Wallet -> ReportWalletContent(
                                    wallets = uiState.wallets,
                                    onWalletClick = { onEvent(FullReportUiEvent.OnWalletClick(it)) },
                                )
                                FullReportTab.Trend -> ReportTrendContent(
                                    selectedGroup = uiState.selectedTrendGroup,
                                    points = uiState.datePoints,
                                    onGroupSelected = {
                                        onEvent(FullReportUiEvent.OnTrendGroupSelected(it))
                                    },
                                )
                                FullReportTab.Budget -> ReportBudgetContent(
                                    budget = uiState.budget,
                                    onAddTransactionClick = { onEvent(FullReportUiEvent.OnAddTransactionClick) },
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
private fun FullReportHeader(
    onBackClick: () -> Unit,
    onExportClick: () -> Unit,
    isRefreshing: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        CircleIconButton(
            iconRes = R.drawable.ic_wallet_arrow_back,
            contentDescription = stringResource(id = R.string.common_back),
            onClick = onBackClick,
        )
        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = stringResource(id = R.string.full_report_title),
                color = MtColors.TextPrimary,
                style = MtTypography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(id = R.string.full_report_subtitle),
                color = MtColors.TextSecondary,
                style = MtTypography.smallCaption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        CircleIconButton(
            iconRes = R.drawable.ic_report,
            contentDescription = stringResource(id = R.string.full_report_cd_export),
            onClick = onExportClick,
            showLoading = isRefreshing,
        )
    }
}

@Composable
private fun CircleIconButton(
    iconRes: Int,
    contentDescription: String,
    onClick: () -> Unit,
    showLoading: Boolean = false,
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MtColors.SurfaceCard.copy(alpha = 0.82f))
            .border(1.dp, MtColors.Stroke.copy(alpha = 0.48f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (showLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                color = MtColors.Primary,
                strokeWidth = 2.dp,
            )
        } else {
            Icon(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun ReportPeriodSelector(
    label: String,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onPeriodClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircleIconTextButton(text = "<", onClick = onPreviousClick)
        Text(
            text = label,
            color = MtColors.TextPrimary,
            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier
                .padding(horizontal = MtSpacing.sm)
                .clip(MtShapes.pill)
                .background(MtColors.SurfaceCard.copy(alpha = 0.76f))
                .border(1.dp, MtColors.Stroke.copy(alpha = 0.42f), MtShapes.pill)
                .clickable(onClick = onPeriodClick)
                .padding(horizontal = MtSpacing.xl, vertical = MtSpacing.sm),
        )
        CircleIconTextButton(text = ">", onClick = onNextClick)
    }
}

@Composable
private fun CircleIconTextButton(
    text: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(MtColors.SurfaceCard.copy(alpha = 0.72f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = MtColors.TextSecondary,
            style = MtTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun ReportInternalTabs(
    selectedTab: FullReportTab,
    onTabSelected: (FullReportTab) -> Unit,
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        contentPadding = PaddingValues(horizontal = 2.dp),
    ) {
        items(FullReportTab.entries, key = { it.name }) { tab ->
            val selected = tab == selectedTab
            Text(
                text = tab.label(),
                color = if (selected) MtColors.TextPrimary else MtColors.TextSecondary,
                style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .background(if (selected) MtColors.Primary else MtColors.SurfaceCard.copy(alpha = 0.66f))
                    .border(1.dp, if (selected) MtColors.Primary else MtColors.Stroke.copy(alpha = 0.45f), MtShapes.pill)
                    .clickable { onTabSelected(tab) }
                    .padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
            )
        }
    }
}

@Composable
private fun ReportOverviewContent(
    uiState: FullReportUiState,
    onAskAiClick: () -> Unit,
    onAddTransactionClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
        val overview = uiState.overview
        if (overview == null) {
            ReportEmptyState(onAddTransactionClick = onAddTransactionClick)
            return@Column
        }
        ReportOverviewHeroCard(overview = overview)
        ReportAiInsightCard(text = uiState.aiInsightText, onClick = onAskAiClick)
        SpendingTrendCard(points = uiState.datePoints.takeLast(12))
        TopSpendingCard(
            categories = uiState.categories.take(5),
            title = stringResource(id = R.string.full_report_top_spending),
        )
        BudgetProgressReportCard(budget = uiState.budget)
    }
}

@Composable
private fun ReportOverviewHeroCard(overview: ReportOverviewUiModel) {
    ReportGlassCard {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Text(
                text = stringResource(id = R.string.full_report_net_label),
                color = MtColors.TextMuted,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = overview.netBalance,
                color = MtColors.TextPrimary,
                style = MtTypography.heading1,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                SummaryMetricPill(stringResource(id = R.string.full_report_income), overview.totalIncome, MtColors.Success, Modifier.weight(1f))
                SummaryMetricPill(stringResource(id = R.string.full_report_expense), overview.totalExpense, MtColors.Danger, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                MiniStat(stringResource(id = R.string.full_report_transactions), overview.transactionCount.toString(), Modifier.weight(1f))
                MiniStat(stringResource(id = R.string.full_report_daily_avg), overview.averageDailyExpense, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SummaryMetricPill(
    label: String,
    amount: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.62f))
            .padding(MtSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        Text(text = label, color = MtColors.TextMuted, style = MtTypography.smallCaption)
        Text(
            text = amount,
            color = color,
            style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCard.copy(alpha = 0.55f))
            .padding(MtSpacing.md),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = label.uppercase(), color = MtColors.TextMuted, style = MtTypography.smallCaption)
        Text(
            text = value,
            color = MtColors.TextPrimary,
            style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ReportAiInsightCard(
    text: String,
    onClick: () -> Unit,
) {
    ReportGlassCard(
        modifier = Modifier.clickable(onClick = onClick),
        accent = MtColors.SecondaryAccent,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md), verticalAlignment = Alignment.Top) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MtColors.SecondaryAccent.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_star),
                    contentDescription = null,
                    tint = MtColors.SecondaryAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.xs), modifier = Modifier.weight(1f)) {
                Text(text = stringResource(id = R.string.full_report_ai_insight), color = MtColors.TextPrimary, style = MtTypography.titleMedium)
                Text(text = text, color = MtColors.TextSecondary, style = MtTypography.bodyMedium)
                Text(text = stringResource(id = R.string.full_report_ask_ai), color = MtColors.Primary, style = MtTypography.caption.copy(fontWeight = FontWeight.Bold))
            }
        }
    }
}

@Composable
private fun SpendingTrendCard(points: List<DateReportPointUiModel>) {
    ReportGlassCard {
        SectionHeader(title = stringResource(id = R.string.full_report_spending_trend))
        Spacer(modifier = Modifier.height(MtSpacing.md))
        if (points.none { it.hasActivity }) {
            SmallEmptyText(stringResource(id = R.string.full_report_no_trend_data))
        } else {
            SimpleBarChart(points = points)
        }
    }
}

@Composable
private fun SimpleBarChart(points: List<DateReportPointUiModel>) {
    val maxValue = max(
        points.maxOfOrNull { it.rawIncome } ?: 0f,
        points.maxOfOrNull { it.rawExpense } ?: 0f,
    ).coerceAtLeast(1f)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        verticalAlignment = Alignment.Bottom,
    ) {
        points.takeLast(10).forEach { point ->
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                ChartBar(value = point.rawExpense, maxValue = maxValue, color = MtColors.Danger)
                Spacer(modifier = Modifier.height(4.dp))
                ChartBar(value = point.rawIncome, maxValue = maxValue, color = MtColors.Success)
                Text(
                    text = point.label.takeLast(2),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ChartBar(
    value: Float,
    maxValue: Float,
    color: Color,
) {
    val target = (value / maxValue).coerceIn(0.04f, 1f)
    val animated by animateFloatAsState(targetValue = target, animationSpec = tween(650), label = "reportBarHeight")
    Box(
        modifier = Modifier
            .width(10.dp)
            .height(58.dp)
            .clip(MtShapes.pill)
            .background(MtColors.SurfaceCard.copy(alpha = 0.68f)),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(animated)
                .clip(MtShapes.pill)
                .background(color),
        )
    }
}

@Composable
private fun ReportCategoryContent(
    categories: List<CategoryReportUiModel>,
    totalExpense: String,
    onCategoryClick: (String?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
        ReportGlassCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
                DonutProgress(
                    progress = categories.firstOrNull()?.percent?.div(100f) ?: 0f,
                    centerText = totalExpense.ifBlank { "0 VND" },
                    modifier = Modifier.size(134.dp),
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.xs)) {
                    Text(text = stringResource(id = R.string.full_report_category), color = MtColors.TextMuted, style = MtTypography.caption)
                    Text(text = stringResource(id = R.string.full_report_total_expense), color = MtColors.TextPrimary, style = MtTypography.titleMedium)
                    Text(
                        text = stringResource(id = R.string.full_report_active_categories, categories.size),
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                    )
                }
            }
        }
        TopSpendingCard(
            categories = categories,
            title = stringResource(id = R.string.full_report_top_spending),
            onCategoryClick = onCategoryClick,
        )
    }
}

@Composable
private fun DonutProgress(
    progress: Float,
    centerText: String,
    modifier: Modifier = Modifier,
) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(800), label = "donutProgress")
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val size = Size(size.width - strokeWidth, size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
            drawArc(
                color = Color.White.copy(alpha = 0.10f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = size,
                style = Stroke(strokeWidth, cap = StrokeCap.Round),
            )
            drawArc(
                color = MtColors.Warning,
                startAngle = -90f,
                sweepAngle = 360f * animated,
                useCenter = false,
                topLeft = topLeft,
                size = size,
                style = Stroke(strokeWidth, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = stringResource(id = R.string.full_report_total), color = MtColors.TextMuted, style = MtTypography.smallCaption)
            Text(
                text = centerText,
                color = MtColors.TextPrimary,
                style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun TopSpendingCard(
    categories: List<CategoryReportUiModel>,
    title: String,
    onCategoryClick: (String?) -> Unit = {},
) {
    ReportGlassCard {
        SectionHeader(title = title)
        Spacer(modifier = Modifier.height(MtSpacing.md))
        if (categories.isEmpty()) {
            SmallEmptyText(stringResource(id = R.string.full_report_no_category_spending))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                categories.forEach { category ->
                    CategoryReportRow(category = category, onClick = { onCategoryClick(category.id) })
                }
            }
        }
    }
}

@Composable
private fun CategoryReportRow(
    category: CategoryReportUiModel,
    onClick: () -> Unit,
) {
    val icon = CategoryIcon.fromKey(category.iconKey)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.72f))
            .clickable(onClick = onClick)
            .padding(MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(MtShapes.medium)
                    .background(MtColors.Primary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = icon.drawableRes),
                    contentDescription = null,
                    tint = MtColors.TextPrimary,
                    modifier = Modifier.size(18.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = category.name, color = MtColors.TextPrimary, style = MtTypography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = stringResource(id = R.string.full_report_transaction_count, category.transactionCount),
                    color = MtColors.TextMuted,
                    style = MtTypography.smallCaption,
                )
            }
            Text(text = category.amount, color = MtColors.TextPrimary, style = MtTypography.caption.copy(fontWeight = FontWeight.Bold))
        }
        ReportProgressBar(progress = category.percent / 100f, color = MtColors.SecondaryAccent)
    }
}

@Composable
private fun ReportWalletContent(
    wallets: List<WalletReportUiModel>,
    onWalletClick: (String?) -> Unit,
) {
    ReportGlassCard {
        SectionHeader(title = stringResource(id = R.string.full_report_wallet_spending))
        Spacer(modifier = Modifier.height(MtSpacing.md))
        if (wallets.isEmpty()) {
            SmallEmptyText(stringResource(id = R.string.full_report_no_wallet_data))
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                wallets.forEach { wallet ->
                    WalletReportCard(wallet = wallet, onClick = { onWalletClick(wallet.id) })
                }
            }
        }
    }
}

@Composable
private fun WalletReportCard(
    wallet: WalletReportUiModel,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MtColors.SurfaceCard.copy(alpha = 0.92f),
                        MtColors.Primary.copy(alpha = 0.22f),
                        MtColors.SurfaceCardAlt.copy(alpha = 0.92f),
                    ),
                ),
            )
            .border(1.dp, MtColors.Primary.copy(alpha = 0.25f), MtShapes.card)
            .clickable(onClick = onClick)
            .padding(MtSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(MtShapes.medium)
                    .background(MtColors.Primary.copy(alpha = 0.20f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(id = wallet.iconRes),
                    contentDescription = null,
                    tint = MtColors.TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = wallet.name, color = MtColors.TextPrimary, style = MtTypography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = wallet.typeLabel, color = MtColors.TextMuted, style = MtTypography.smallCaption)
            }
            Text(text = "${wallet.percentOfExpense.toInt()}%", color = MtColors.TextSecondary, style = MtTypography.caption.copy(fontWeight = FontWeight.Bold))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
            WalletMetric(stringResource(id = R.string.full_report_income), wallet.income, MtColors.Success, Modifier.weight(1f))
            WalletMetric(stringResource(id = R.string.full_report_expense), wallet.expense, MtColors.Danger, Modifier.weight(1f))
            WalletMetric(stringResource(id = R.string.full_report_net_label), wallet.net, MtColors.Primary, Modifier.weight(1f))
        }
    }
}

@Composable
private fun WalletMetric(label: String, amount: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(MtShapes.medium)
            .background(MtColors.Background.copy(alpha = 0.38f))
            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.sm),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = label.uppercase(), color = MtColors.TextMuted, style = MtTypography.smallCaption)
        Text(text = amount, color = color, style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold), maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ReportTrendContent(
    selectedGroup: ReportTrendGroup,
    points: List<DateReportPointUiModel>,
    onGroupSelected: (ReportTrendGroup) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
        ReportGlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                ReportTrendGroup.entries.forEach { group ->
                    val selected = group == selectedGroup
                    Text(
                        text = group.label(),
                        color = if (selected) MtColors.TextPrimary else MtColors.TextMuted,
                        style = MtTypography.smallCaption.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        ),
                        modifier = Modifier
                            .padding(horizontal = MtSpacing.xs)
                            .clip(MtShapes.pill)
                            .background(if (selected) MtColors.Primary else MtColors.SurfaceCardAlt)
                            .clickable { onGroupSelected(group) }
                            .padding(horizontal = MtSpacing.md, vertical = MtSpacing.xs),
                    )
                }
            }
            Spacer(modifier = Modifier.height(MtSpacing.md))
            SimpleBarChart(points = points.takeLast(10))
        }
        ReportGlassCard {
            SectionHeader(title = selectedGroup.breakdownTitle())
            Spacer(modifier = Modifier.height(MtSpacing.md))
            if (points.none { it.hasActivity }) {
                SmallEmptyText(stringResource(id = R.string.full_report_no_trend_activity))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                    points.filter { it.hasActivity }.takeLast(8).forEach { point ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MtShapes.medium)
                                .background(MtColors.SurfaceCardAlt.copy(alpha = 0.62f))
                                .padding(MtSpacing.md),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(text = point.label, color = MtColors.TextPrimary, style = MtTypography.caption, modifier = Modifier.weight(1f))
                            Text(text = point.income, color = MtColors.Success, style = MtTypography.smallCaption, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = point.expense, color = MtColors.Danger, style = MtTypography.smallCaption, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                            Text(text = point.net, color = MtColors.Primary, style = MtTypography.smallCaption, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportBudgetContent(
    budget: BudgetProgressUiModel?,
    onAddTransactionClick: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
        if (budget == null || !budget.hasBudget) {
            ReportGlassCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
                ) {
                    Text(text = stringResource(id = R.string.full_report_no_budget_title), color = MtColors.TextPrimary, style = MtTypography.titleMedium)
                    Text(
                        text = stringResource(id = R.string.full_report_no_budget_description),
                        color = MtColors.TextSecondary,
                        style = MtTypography.bodyMedium,
                        textAlign = TextAlign.Center,
                    )
                    PrimaryPillButton(text = stringResource(id = R.string.add_transaction_title), onClick = onAddTransactionClick)
                }
            }
            return@Column
        }
        BudgetProgressReportCard(budget = budget)
        ReportGlassCard {
            SectionHeader(title = stringResource(id = R.string.full_report_category_budgets))
            Spacer(modifier = Modifier.height(MtSpacing.md))
            if (budget.categoryBudgets.isEmpty()) {
                SmallEmptyText(stringResource(id = R.string.full_report_no_category_budgets))
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                    budget.categoryBudgets.forEach { item ->
                        CategoryBudgetRow(item = item)
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressReportCard(budget: BudgetProgressUiModel?) {
    ReportGlassCard(accent = MtColors.Warning) {
        if (budget == null || !budget.hasBudget) {
            SmallEmptyText(stringResource(id = R.string.full_report_no_monthly_budget))
            return@ReportGlassCard
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = budget.name, color = MtColors.TextMuted, style = MtTypography.smallCaption)
                Text(text = budget.budgetAmount, color = MtColors.TextPrimary, style = MtTypography.heading2)
                Text(
                    text = stringResource(id = R.string.full_report_spent_amount, budget.spentAmount),
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                )
            }
            if (budget.warningCount > 0) {
                Text(
                    text = stringResource(id = R.string.full_report_warning_count, budget.warningCount),
                    color = MtColors.Warning,
                    style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .clip(MtShapes.pill)
                        .background(MtColors.Warning.copy(alpha = 0.16f))
                        .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
                )
            }
        }
        Spacer(modifier = Modifier.height(MtSpacing.md))
        ReportProgressBar(
            progress = budget.progressPercent,
            color = if (budget.isExceeded) MtColors.Danger else MtColors.Warning,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = budget.remainingAmount, color = MtColors.Success, style = MtTypography.smallCaption)
            Text(text = budget.progressLabel, color = MtColors.TextPrimary, style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
private fun CategoryBudgetRow(item: CategoryBudgetUiModel) {
    val icon = CategoryIcon.fromKey(item.iconKey)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.68f))
            .padding(MtSpacing.md),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
            Icon(painter = painterResource(id = icon.drawableRes), contentDescription = null, tint = MtColors.TextPrimary, modifier = Modifier.size(28.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = item.name, color = MtColors.TextPrimary, style = MtTypography.caption.copy(fontWeight = FontWeight.Bold))
                Text(text = "${item.spentAmount} / ${item.budgetAmount}", color = MtColors.TextMuted, style = MtTypography.smallCaption)
            }
            Text(
                text = item.statusLabel,
                color = if (item.isExceeded) MtColors.Danger else MtColors.Warning,
                style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
            )
        }
        ReportProgressBar(progress = item.progressPercent, color = if (item.isExceeded) MtColors.Danger else MtColors.Warning)
    }
}

@Composable
private fun ReportProgressBar(
    progress: Float,
    color: Color,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(600),
        label = "reportProgressBar",
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(MtShapes.pill)
            .background(MtColors.Background.copy(alpha = 0.62f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(MtShapes.pill)
                .background(color),
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        color = MtColors.TextPrimary,
        style = MtTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
private fun ReportGlassCard(
    modifier: Modifier = Modifier,
    accent: Color = MtColors.Primary,
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(),
        shape = MtShapes.card,
        color = Color.Transparent,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.22f)),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            MtColors.SurfaceCard.copy(alpha = 0.86f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.86f),
                        ),
                    ),
                )
                .padding(MtSpacing.lg),
            content = content,
        )
    }
}

@Composable
private fun ReportLoadingState() {
    Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.lg)) {
        repeat(4) { index ->
            ReportGlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(MtSpacing.md)) {
                    Box(
                        modifier = Modifier
                            .size(if (index == 0) 72.dp else 46.dp)
                            .clip(if (index == 0) MtShapes.card else CircleShape)
                            .background(MtColors.Muted.copy(alpha = 0.5f)),
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.58f)
                                .height(16.dp)
                                .clip(MtShapes.pill)
                                .background(MtColors.Muted.copy(alpha = 0.56f)),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(MtShapes.large)
                                .background(MtColors.Muted.copy(alpha = 0.38f)),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportEmptyState(
    onAddTransactionClick: () -> Unit,
) {
    ReportGlassCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MtSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_report),
                contentDescription = null,
                tint = MtColors.Primary,
                modifier = Modifier.size(54.dp),
            )
            Text(text = stringResource(id = R.string.full_report_empty_title), color = MtColors.TextPrimary, style = MtTypography.titleMedium)
            Text(
                text = stringResource(id = R.string.full_report_empty_description),
                color = MtColors.TextSecondary,
                style = MtTypography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            PrimaryPillButton(text = stringResource(id = R.string.add_transaction_title), onClick = onAddTransactionClick)
        }
    }
}

@Composable
private fun ReportErrorState(
    message: String,
    onRetryClick: () -> Unit,
) {
    ReportGlassCard(accent = MtColors.Danger) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = MtSpacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MtColors.Danger.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(text = "!", color = MtColors.Danger, style = MtTypography.heading2.copy(fontWeight = FontWeight.Bold))
            }
            Text(text = stringResource(id = R.string.full_report_error_title), color = MtColors.TextPrimary, style = MtTypography.titleMedium)
            Text(text = message, color = MtColors.TextSecondary, style = MtTypography.bodyMedium, textAlign = TextAlign.Center)
            PrimaryPillButton(text = stringResource(id = R.string.common_retry), onClick = onRetryClick)
        }
    }
}

@Composable
private fun PrimaryPillButton(
    text: String,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        shape = MtShapes.pill,
        colors = ButtonDefaults.buttonColors(
            containerColor = MtColors.Primary,
            contentColor = MtColors.TextPrimary,
        ),
        contentPadding = PaddingValues(horizontal = MtSpacing.xl, vertical = MtSpacing.sm),
    ) {
        Text(text = text, style = MtTypography.button)
    }
}

@Composable
private fun SmallEmptyText(text: String) {
    Text(
        text = text,
        color = MtColors.TextSecondary,
        style = MtTypography.bodyMedium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.large)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.58f))
            .padding(MtSpacing.lg),
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun FullReportTab.label(): String {
    return when (this) {
        FullReportTab.Overview -> stringResource(id = R.string.full_report_tab_overview)
        FullReportTab.Category -> stringResource(id = R.string.full_report_tab_category)
        FullReportTab.Wallet -> stringResource(id = R.string.full_report_tab_wallet)
        FullReportTab.Trend -> stringResource(id = R.string.full_report_tab_trend)
        FullReportTab.Budget -> stringResource(id = R.string.full_report_tab_budget)
    }
}

@Composable
private fun ReportTrendGroup.label(): String {
    return when (this) {
        ReportTrendGroup.Day -> stringResource(id = R.string.full_report_group_day)
        ReportTrendGroup.Week -> stringResource(id = R.string.full_report_group_week)
        ReportTrendGroup.Month -> stringResource(id = R.string.full_report_group_month)
    }
}

@Composable
private fun ReportTrendGroup.breakdownTitle(): String {
    return when (this) {
        ReportTrendGroup.Day -> stringResource(id = R.string.full_report_daily_breakdown)
        ReportTrendGroup.Week -> stringResource(id = R.string.full_report_weekly_breakdown)
        ReportTrendGroup.Month -> stringResource(id = R.string.full_report_monthly_breakdown)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF11122C)
@Composable
private fun FullReportScreenPreview() {
    MtTheme {
        FullReportScreen(
            uiState = FullReportUiState(
                isLoading = false,
                overview = ReportOverviewUiModel(
                    netBalance = "+5,240,000 VND",
                    totalIncome = "8,450,000 VND",
                    totalExpense = "3,210,000 VND",
                    transactionCount = 42,
                    averageDailyExpense = "107,000 VND",
                    topExpenseCategory = "Food & Drinks",
                ),
                categories = listOf(
                    CategoryReportUiModel("1", "Food & Drinks", "food_and_drinks", "1,700,000 VND", 1700000f, 53f, 16),
                    CategoryReportUiModel("2", "Shopping", "shopping", "960,000 VND", 960000f, 30f, 8),
                ),
            ),
            onEvent = {},
        )
    }
}
