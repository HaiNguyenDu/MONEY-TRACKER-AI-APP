package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtEmptyState
import com.example.moneytrackerai.core.designsystem.component.MtErrorState

@Composable
fun WalletListLoadingState(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "walletListLoading")
    val alpha by transition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "walletListLoadingAlpha",
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        repeat(3) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(178.dp)
                    .clip(MtShapes.card)
                    .background(MtColors.SurfaceCard.copy(alpha = alpha))
                    .border(1.dp, MtColors.Stroke.copy(alpha = alpha), MtShapes.card),
            )
        }
    }
}

@Composable
fun WalletListErrorState(
    message: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MtErrorState(
        title = stringResource(id = R.string.error_unknown_title),
        description = message,
        actionText = stringResource(id = R.string.common_try_again),
        onActionClick = onRetryClick,
        modifier = modifier,
    )
}

@Composable
fun WalletListEmptyState(
    onAddWalletClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    MtEmptyState(
        title = stringResource(id = R.string.wallet_empty_title),
        description = stringResource(id = R.string.wallet_empty_description),
        actionText = stringResource(id = R.string.wallet_add_title),
        onActionClick = onAddWalletClick,
        modifier = modifier,
        icon = {
            Image(
                painter = painterResource(id = R.drawable.img_mascot_sitdown),
                contentDescription = stringResource(id = R.string.cd_wallet_setup_mascot),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(112.dp),
            )
        },
    )
}
