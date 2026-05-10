package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.home.presentation.HomeAccent
import com.example.moneytrackerai.feature.home.presentation.HomeWalletUiModel

@Composable
fun WalletHorizontalList(
    wallets: List<HomeWalletUiModel>,
    onWalletClick: (String) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        HomeSectionHeader(
            title = stringResource(id = R.string.home_my_wallets),
            actionLabel = stringResource(id = R.string.home_see_all),
            onActionClick = onSeeAllClick,
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
            contentPadding = PaddingValues(horizontal = MtSpacing.xl),
        ) {
            if (wallets.isEmpty()) {
                item {
                    HomeWalletEmptyCard()
                }
            } else {
                items(wallets, key = { it.id }) { wallet ->
                    HomeWalletCard(
                        wallet = wallet,
                        onClick = { onWalletClick(wallet.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeWalletEmptyCard() {
    Column(
        modifier = Modifier
            .width(260.dp)
            .height(150.dp)
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCard.copy(alpha = 0.82f))
            .border(1.dp, MtColors.Stroke, MtShapes.card)
            .padding(MtSpacing.lg),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(id = R.string.wallet_empty_title),
            color = MtColors.TextPrimary,
            style = MtTypography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(id = R.string.wallet_empty_description),
            color = MtColors.TextSecondary,
            style = MtTypography.caption,
            modifier = Modifier.padding(top = MtSpacing.xs),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun HomeWalletCard(
    wallet: HomeWalletUiModel,
    onClick: () -> Unit,
) {
    val accent = wallet.accent.color()
    Box(
        modifier = Modifier
            .width(if (wallet.isPrimary) 260.dp else 218.dp)
            .wrapContentHeight()
            .clip(MtShapes.card)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MtColors.SurfaceCard.copy(alpha = 0.95f),
                        accent.copy(alpha = if (wallet.isPrimary) 0.45f else 0.32f),
                        MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
                    ),
                ),
            )
            .border(
                width = 1.dp,
                color = if (wallet.isPrimary) accent.copy(alpha = 0.42f) else MtColors.Stroke,
                shape = MtShapes.card,
            )
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.CenterStart)
                .padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = wallet.name,
                    color = MtColors.TextSecondary,
                    style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(MtShapes.medium)
                        .background(MtColors.White.copy(alpha = 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = wallet.iconRes),
                        contentDescription = stringResource(id = R.string.home_cd_wallet_card),
                        tint = MtColors.TextPrimary.copy(alpha = 0.82f),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = wallet.balance,
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = wallet.subtitle,
                color = MtColors.TextMuted,
                style = MtTypography.caption,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun HomeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = MtSpacing.xl),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = MtColors.TextPrimary,
            style = MtTypography.heading2,
            modifier = Modifier.weight(1f),
        )
        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                color = MtColors.Primary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                modifier = Modifier
                    .clip(MtShapes.pill)
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = MtSpacing.xs, vertical = MtSpacing.xxs),
            )
        }
    }
}

private fun HomeAccent.color(): Color {
    return when (this) {
        HomeAccent.Purple -> MtColors.Primary
        HomeAccent.Blue -> MtColors.AccentBlue
        HomeAccent.Pink -> MtColors.SecondaryAccent
        HomeAccent.Green -> MtColors.Success
    }
}
