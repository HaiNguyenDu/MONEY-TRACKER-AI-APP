package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor

@Composable
fun WalletPreviewCard(
    walletName: String,
    walletType: WalletType,
    balanceText: String,
    icon: WalletIcon,
    colorKey: String,
    modifier: Modifier = Modifier,
) {
    val accentColor = WalletThemeColor.fromKey(colorKey).toAccentColor()
    val displayName =
        walletName.ifBlank { stringResource(id = R.string.wallet_preview_name_placeholder) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.34f),
                        MtColors.SurfaceCard.copy(alpha = 0.94f),
                        MtColors.SurfaceCardAlt,
                    )
                )
            )
            .border(
                border = BorderStroke(1.dp, MtColors.White.copy(alpha = 0.12f)),
                shape = MtShapes.card,
            )
            .padding(MtSpacing.lg),
    ) {
        Icon(
            painter = painterResource(
                id = R.drawable.ic_star
            ),
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier
                .size(50.dp)
                .alpha(0.6f)
                .align(Alignment.BottomEnd),
        )
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                ) {
                    Text(
                        text = displayName,
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = stringResource(id = walletType.labelRes()),
                        color = MtColors.TextPrimary,
                        style = MoneyTrackerTypography.bodyMedium.copy(fontSize = 12.sp),
                        modifier = Modifier
                            .clip(MtShapes.pill)
                            .border(
                                width = 1.dp,
                                color = MtColors.White.copy(alpha = 0.35f),
                                shape = MtShapes.pill
                            )
                            .background(MtColors.White.copy(alpha = 0.14f))
                            .padding(horizontal = MtSpacing.sm, vertical = 4.dp),
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .aspectRatio(1f)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(MtColors.White.copy(alpha = 0.13f))
                        .border(
                            1.dp,
                            MtColors.White.copy(alpha = 0.35f),
                            shape = RoundedCornerShape(20.dp)
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = icon.drawableRes()),
                        contentDescription = stringResource(id = icon.contentDescriptionRes()),
                        tint = Color.White,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(34.dp))

            Text(
                text = stringResource(id = R.string.wallet_initial_balance_label),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyMedium,
            )
            Text(
                text = balanceText,
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.displayLarge.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}
