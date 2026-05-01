package com.example.moneytrackerai.feature.wallet.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletListContent
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletListEmptyState
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletListErrorState
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletListHeader
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletListLoadingState
import com.example.moneytrackerai.feature.wallet.presentation.component.WalletTotalBalanceSection
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
fun WalletListScreen(
    uiState: WalletListUiState,
    onEvent: (WalletListUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    var contentVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        contentVisible = true
    }
    val errorMessage = uiState.error?.localizedMessage()
    val scrollState = rememberScrollState()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MtColors.Primary.copy(alpha = 0.38f),
                        MtColors.Background,
                        MtColors.SurfaceCardAlt.copy(alpha = 0.72f),
                    ),
                ),
            ),
    ) {

        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = MtColors.Primary.copy(alpha = 0.18f),
                radius = size.minDimension * 0.42f,
                center = Offset(size.width * 0.92f, size.height * 0.05f),
            )
            drawCircle(
                color = MtColors.AccentBlue.copy(alpha = 0.14f),
                radius = size.minDimension * 0.55f,
                center = Offset(size.width * 0.2f, size.height * 0.9f),
            )
        }

        AnimatedVisibility(
            visible = contentVisible,
            enter = fadeIn(animationSpec = tween(260)) +
                    slideInVertically(animationSpec = tween(300), initialOffsetY = { it / 10 }),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = MtSpacing.xl, end = MtSpacing.xl, start = MtSpacing.xl)
                    .statusBarsPadding(),
            ) {
                WalletListHeader(
                    onAddWalletClick = {
                        onEvent(WalletListUiEvent.OnAddWalletClick)
                    },
                    onBackClick = {
                        onEvent(WalletListUiEvent.OnBackClick)
                    }
                )

                Spacer(modifier = Modifier.height(MtSpacing.xl))

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .padding(bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xl),
                ) {
                    WalletTotalBalanceSection(
                        totalBalance = uiState.totalVisibleBalance,
                        hiddenWalletCount = uiState.hiddenWalletCount,
                        modifier = Modifier.padding(top = MtSpacing.xs),
                    )
                    when {
                        uiState.isLoading -> {

                            WalletListLoadingState()

                        }
                        errorMessage != null -> {

                            WalletListErrorState(
                                message = errorMessage,
                                onRetryClick = {
                                    onEvent(WalletListUiEvent.OnRetryClick)
                                },
                            )

                        }
                        uiState.isEmpty -> {

                            WalletListEmptyState(
                                onAddWalletClick = {
                                    onEvent(WalletListUiEvent.OnAddWalletClick)
                                },
                            )

                        }
                        else -> {
                            uiState.wallets.forEachIndexed { index, wallet ->
                                WalletListContent(
                                    wallet = wallet,
                                    index = index,
                                    onWalletClick = {
                                        onEvent(WalletListUiEvent.OnWalletClick(wallet.id))
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
