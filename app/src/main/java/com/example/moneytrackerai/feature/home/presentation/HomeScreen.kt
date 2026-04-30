package com.example.moneytrackerai.feature.home.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.home.presentation.component.AiInsightCard
import com.example.moneytrackerai.feature.home.presentation.component.HomeHeader
import com.example.moneytrackerai.feature.home.presentation.component.HomeQuickActions
import com.example.moneytrackerai.feature.home.presentation.component.MonthlyBudgetCard
import com.example.moneytrackerai.feature.home.presentation.component.RecentTransactionList
import com.example.moneytrackerai.feature.home.presentation.component.SpendingLocationMapPreview
import com.example.moneytrackerai.feature.home.presentation.component.TotalBalanceCard
import com.example.moneytrackerai.feature.home.presentation.component.WalletHorizontalList
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerBottomSheet
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerMode
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodPickerResult
import com.example.moneytrackerai.shared.component.timeperiod.TimePeriodSelection

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()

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
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xl),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                top = MtSpacing.xl,
                bottom = 132.dp,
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
                    onClick = {
                        onEvent(HomeUiEvent.OnInsightClick)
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
                    onViewFullMapClick = {
                        onEvent(HomeUiEvent.OnViewFullMapClick)
                    },
                )
            }
        }

        TimePeriodPickerBottomSheet(
            visible = uiState.isTimePeriodPickerVisible,
            mode = TimePeriodPickerMode.DateRange,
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
