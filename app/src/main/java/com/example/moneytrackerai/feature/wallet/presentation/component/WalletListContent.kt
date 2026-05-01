package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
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
import com.example.moneytrackerai.feature.wallet.presentation.WalletUiModel
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor
import kotlinx.coroutines.delay

@Composable
fun WalletListContent(
    wallet: WalletUiModel,
    index: Int,
    onWalletClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var visible by remember(wallet.id) { mutableStateOf(false) }
    LaunchedEffect(wallet.id) {
        delay(index * 70L)
        visible = true
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)) + slideInVertically(
            animationSpec = tween(260),
            initialOffsetY = { it / 5 }),
        modifier = modifier,
    ) {
        WalletCardItem(
            wallet = wallet,
            onClick = onWalletClick,
        )
    }
}

@Composable
fun WalletCardItem(
    wallet: WalletUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "walletCardPressScale",
    )
    val color = WalletThemeColor.fromKey(wallet.colorKey ?: "").toAccentColor()
    val accent = wallet.accentColor(color.toArgb())
    Box(
        modifier = modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(MtShapes.card)
            .background(
                Brush.linearGradient(
                    colors = if (wallet.isExcluded) {
                        listOf(
                            MtColors.SurfaceCard.copy(alpha = 0.68f),
                            MtColors.Muted.copy(alpha = 0.72f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.9f),
                        )
                    } else {
                        listOf(
                            MtColors.SurfaceCard.copy(alpha = 0.92f),
                            accent.copy(alpha = if (wallet.isDefault) 0.34f else 0.24f),
                            MtColors.SurfaceCardAlt.copy(alpha = 0.98f),
                        )
                    },
                ),
            )
            .border(
                width = 1.dp,
                color = if (wallet.isDefault) {
                    MtColors.White.copy(alpha = 0.22f)
                } else {
                    accent.copy(alpha = 0.26f)
                },
                shape = MtShapes.card,
            )
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        val released = tryAwaitRelease()
                        pressed = false
                        if (released) onClick()
                    },
                )
            }
            .padding(MtSpacing.lg),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = wallet.name,
                            color = MtColors.TextPrimary,
                            style = MtTypography.heading2.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(weight = 1f, fill = false),
                        )
                        if (wallet.isDefault) {
                            WalletBadge(type = WalletBadgeType.Default)
                        }
                    }
                    Text(
                        text = stringResource(id = wallet.type.labelRes()),
                        color = MtColors.TextPrimary,
                        style = MtTypography.smallCaption.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(MtShapes.pill)
                            .background(accent.copy(alpha = 0.18f))
                            .border(
                                width = 1.dp,
                                color = accent.copy(alpha = 0.42f),
                                shape = MtShapes.pill,
                            )
                            .padding(horizontal = MtSpacing.sm, vertical = 4.dp),
                    )
                }
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(MtShapes.large)
                        .background(MtColors.White.copy(alpha = if (wallet.isDefault) 0.16f else 0.08f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = wallet.iconRes),
                        contentDescription = stringResource(id = R.string.wallet_cd_wallet_icon),
                        tint = MtColors.TextPrimary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(MtSpacing.md))

            Text(
                text = stringResource(id = R.string.wallet_balance_label),
                color = MtColors.TextSecondary,
                style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = wallet.balance,
                    color = MtColors.TextPrimary,
                    style = MtTypography.displayMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = true)
                )

                Spacer(modifier = Modifier.height(MtSpacing.sm))

                Icon(
                    painter = painterResource(
                        id = R.drawable.ic_star
                    ),
                    contentDescription = null,
                    tint = accent.copy(0.5f),
                    modifier = Modifier
                        .size(50.dp)
                        .alpha(0.6f)
                )
            }
        }
    }
}

private fun WalletUiModel.accentColor(index: Int): Color {
    return when {
        isExcluded -> MtColors.TextMuted
        isDefault -> MtColors.Primary
        index % 4 == 1 -> MtColors.AccentBlue
        index % 4 == 2 -> MtColors.Success
        else -> MtColors.SecondaryAccent
    }
}
