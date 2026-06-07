package com.example.moneytrackerai.feature.home.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.feature.home.presentation.component.AiInsightCard
import com.example.moneytrackerai.feature.home.presentation.component.HomeHeader
import com.example.moneytrackerai.feature.home.presentation.component.HomeQuickActions
import com.example.moneytrackerai.feature.home.presentation.component.MonthlyBudgetCard
import com.example.moneytrackerai.feature.home.presentation.component.RecentTransactionList
import com.example.moneytrackerai.feature.home.presentation.component.SpendingLocationMapPreview
import com.example.moneytrackerai.feature.home.presentation.component.TotalBalanceCard
import com.example.moneytrackerai.feature.home.presentation.component.WalletHorizontalList
import com.example.moneytrackerai.shared.component.CoinyBottomNavContentPadding
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerBottomSheet
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerMode
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerResult
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodSelection
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    var isMapGestureActive by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MtColors.Primary.copy(alpha = 0.38f),
                        MtColors.Background,
                        MtColors.SurfaceCardAlt,
                    ),
                ),
            ),
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            userScrollEnabled = !isMapGestureActive,
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = MtSpacing.lg,
                bottom = CoinyBottomNavContentPadding,
            ),
        ) {
            item {
                HomeHeader(
                    userName = uiState.userName,
                    onNotificationClick = {
                        onEvent(HomeUiEvent.OnNotificationClick)
                    },
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                val errorMessage = uiState.error?.localizedMessage()
                AnimatedVisibility(
                    visible = uiState.isLoading || uiState.isRefreshing || errorMessage != null,
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                ) {
                    HomeReportStatusCard(
                        isLoading = uiState.isLoading,
                        isRefreshing = uiState.isRefreshing,
                        errorMessage = errorMessage,
                        onRetryClick = {
                            onEvent(HomeUiEvent.OnRetryClick)
                        },
                    )
                }
            }
            item {
                TotalBalanceCard(
                    totalBalance = uiState.totalBalance,
                    income = uiState.income,
                    expense = uiState.expense,
                    selectedTimeframe = uiState.selectedTimeframe,
                    monthLabel = uiState.monthLabel,
                    onTimeframeSelected = { timeframe ->
                        onEvent(HomeUiEvent.OnTimeframeSelected(timeframe))
                    },
                    onMonthClick = {
                        onEvent(HomeUiEvent.OnMonthClick)
                    },
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                HomeQuickActions(
                    actions = uiState.quickActions,
                    onActionClick = { actionType ->
                        onEvent(HomeUiEvent.OnQuickActionClick(actionType))
                    },
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                WalletHorizontalList(
                    wallets = uiState.wallets,
                    onWalletClick = { walletId ->
                        onEvent(HomeUiEvent.OnWalletClick(walletId))
                    },
                    onSeeAllClick = {
                        onEvent(HomeUiEvent.OnSeeAllWalletsClick)
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                AiInsightCard(
                    body = uiState.aiInsightText,
                    onClick = {
                        onEvent(HomeUiEvent.OnInsightClick)
                    },
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                HomeFullReportCta(
                    onClick = {
                        onEvent(HomeUiEvent.OnViewFullReportClick)
                    },
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                MonthlyBudgetCard(
                    remaining = uiState.budgetRemaining,
                    progress = uiState.budgetProgress,
                    modifier = Modifier.padding(horizontal = MtSpacing.xl),
                )
            }
            item {
                RecentTransactionList(
                    transactions = uiState.transactions,
                    onSeeAllClick = {
                        onEvent(HomeUiEvent.OnSeeAllTransactionsClick)
                    },
                    onTransactionClick = { transactionId ->
                        onEvent(HomeUiEvent.OnTransactionClick(transactionId))
                    },
                )
            }
            item {
                SpendingLocationMapPreview(
                    transactions = uiState.mapTransactions,
                    mapCenter = uiState.mapCenter,
                    onTransactionClick = { transactionId ->
                        onEvent(HomeUiEvent.OnTransactionClick(transactionId))
                    },
                    onMapGestureActiveChange = { active ->
                        isMapGestureActive = active
                    },
                )
            }
        }

        TimePeriodPickerBottomSheet(
            visible = uiState.isTimePeriodPickerVisible,
            mode = TimePeriodPickerMode.Month,
            onDismissRequest = {
                onEvent(HomeUiEvent.OnTimePeriodPickerDismiss)
            },
            onApply = { result ->
                if (result is TimePeriodPickerResult.Month) {
                    onEvent(HomeUiEvent.OnMonthPickerApplied(result.year, result.month))
                }
            },
            onClear = {
                onEvent(HomeUiEvent.OnTimePeriodPickerClear)
            },
            initialSelection = TimePeriodSelection.Month(
                year = uiState.selectedMonthYear,
                month = uiState.selectedMonth,
            ),
        )
    }
}

@Composable
private fun HomeFullReportCta(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCard.copy(alpha = 0.82f))
            .border(1.dp, MtColors.Primary.copy(alpha = 0.32f), MtShapes.card)
            .clickable(onClick = onClick)
            .padding(MtSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(MtShapes.medium)
                .background(MtColors.Primary.copy(alpha = 0.18f)),
            contentAlignment = androidx.compose.ui.Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_report),
                contentDescription = null,
                tint = MtColors.Primary,
                modifier = Modifier.size(22.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(id = R.string.home_view_full_report),
                color = MtColors.TextPrimary,
                style = MtTypography.titleMedium,
            )
            Text(
                text = stringResource(id = R.string.home_view_full_report_subtitle),
                color = MtColors.TextSecondary,
                style = MtTypography.bodyMedium,
            )
        }
        Text(
            text = ">",
            color = MtColors.Primary,
            style = MtTypography.titleMedium.copy(fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
private fun HomeReportStatusCard(
    isLoading: Boolean,
    isRefreshing: Boolean,
    errorMessage: String?,
    onRetryClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCardAlt.copy(alpha = 0.9f))
            .border(1.dp, MtColors.Stroke.copy(alpha = 0.72f), MtShapes.card)
            .padding(MtSpacing.lg),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        if (isLoading || isRefreshing) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MtColors.Primary,
                strokeWidth = 2.dp,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Text(
                text = if (errorMessage != null) {
                    stringResource(id = R.string.home_report_error_title)
                } else if (isRefreshing) {
                    stringResource(id = R.string.home_report_refreshing)
                } else {
                    stringResource(id = R.string.home_report_loading)
                },
                color = MtColors.TextPrimary,
                style = MtTypography.titleMedium,
            )
            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium,
                )
                MtOutlinedButton(
                    text = stringResource(id = R.string.common_retry),
                    onClick = onRetryClick,
                    modifier = Modifier.padding(top = MtSpacing.xs),
                )
            }
        }
    }
}
