package com.example.moneytrackerai.feature.wallet.presentation.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDeleteConfirmationSheet
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDescriptionCard
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDetailActions
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDetailErrorState
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDetailHeader
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletDetailLoadingState
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletHeroDetailCard
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletInformationCard
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletInsightCard
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletQuickActions
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletRecentTransactions
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletStatsRow
import com.example.moneytrackerai.shared.component.InlineErrorBanner
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.localizedString

@Composable
fun WalletDetailScreen(
    uiState: WalletDetailUiState,
    onEvent: (WalletDetailUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(WalletDetailBackground),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.16f),
                radius = size.minDimension * 0.46f,
                center = Offset(size.width * 0.92f, size.height * 0.03f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.13f),
                radius = size.minDimension * 0.5f,
                center = Offset(size.width * 0.24f, size.height * 0.94f),
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                start = MtSpacing.lg,
                end = MtSpacing.lg,
                top = MtSpacing.lg,
                bottom = MtSpacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            item {
                WalletDetailHeader(
                    title = stringResource(id = R.string.wallet_detail_title),
                    onBackClick = { onEvent(WalletDetailUiEvent.OnBackClick) },
                    onEditClick = { onEvent(WalletDetailUiEvent.OnEditClick) },
                    editIcon = Icons.Rounded.Edit,
                )
            }

            item {
                AnimatedContent(
                    targetState = when {
                        uiState.isLoading -> "loading"
                        uiState.error != null -> "error"
                        else -> "content"
                    },
                    transitionSpec = {
                        fadeIn(tween(220)) + slideInVertically { it / 12 } togetherWith
                            fadeOut(tween(160)) + slideOutVertically { -it / 16 }
                    },
                    label = "walletDetailContent",
                ) { state ->
                    when (state) {
                        "loading" -> WalletDetailLoadingState()
                        "error" -> WalletDetailErrorState(
                            message = uiState.error?.localizedMessage().orEmpty(),
                            onRetryClick = { onEvent(WalletDetailUiEvent.OnRetryClick) },
                        )
                        else -> {
                            WalletDetailContent(
                                uiState = uiState,
                                onEvent = onEvent,
                            )
                        }
                    }
                }
            }
        }

        WalletDeleteConfirmationSheet(
            visible = uiState.showDeleteConfirmation,
            isDeleting = uiState.isDeleting,
            onDismissRequest = { onEvent(WalletDetailUiEvent.OnDismissDeleteDialog) },
            onConfirmClick = { onEvent(WalletDetailUiEvent.OnConfirmDeleteWallet) },
        )
    }
}

@Composable
private fun WalletDetailContent(
    uiState: WalletDetailUiState,
    onEvent: (WalletDetailUiEvent) -> Unit,
) {
    val wallet = uiState.wallet ?: return
    androidx.compose.foundation.layout.Column(
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
    ) {
        AnimatedVisibility(
            visible = uiState.inlineMessage != null,
            enter = fadeIn() + slideInVertically { -it / 3 },
            exit = fadeOut() + slideOutVertically { -it / 3 },
        ) {
            InlineErrorBanner(message = uiState.inlineMessage?.localizedString())
        }

        WalletHeroDetailCard(wallet = wallet)

        WalletDescriptionCard(wallet = wallet)

        WalletStatsRow(stats = uiState.stats)

        WalletQuickActions(
            onIncomeClick = { onEvent(WalletDetailUiEvent.OnAddIncomeClick) },
            onExpenseClick = { onEvent(WalletDetailUiEvent.OnAddExpenseClick) },
            onTransferClick = { onEvent(WalletDetailUiEvent.OnTransferClick) },
            onReportClick = { onEvent(WalletDetailUiEvent.OnReportClick) },
        )

        WalletInsightCard(
            onViewDetailsClick = { onEvent(WalletDetailUiEvent.OnInsightClick) },
            onAskAiClick = { onEvent(WalletDetailUiEvent.OnAskAiClick) },
        )

        WalletRecentTransactions(
            transactions = uiState.recentTransactions,
            onSeeAllClick = { onEvent(WalletDetailUiEvent.OnSeeAllTransactionsClick) },
            onTransactionClick = { onEvent(WalletDetailUiEvent.OnTransactionClick(it)) },
        )

        WalletInformationCard(wallet = wallet)

        WalletDetailActions(
            onEditClick = { onEvent(WalletDetailUiEvent.OnEditClick) },
            onDeleteClick = { onEvent(WalletDetailUiEvent.OnDeleteWalletClick) },
        )
    }
}

private val WalletDetailBackground = Brush.verticalGradient(
    colors = listOf(
        MtColors.Primary.copy(alpha = 0.66f),
        MtColors.Background,
        MtColors.AccentBlue.copy(alpha = 0.34f),
    ),
)
