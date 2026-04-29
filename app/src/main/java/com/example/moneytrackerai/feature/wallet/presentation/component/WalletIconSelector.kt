package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.domain.model.WalletIcon
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor

@Composable
fun WalletIconSelector(
    selectedIcon: WalletIcon,
    selectedColorKey: String,
    onIconSelected: (WalletIcon) -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = WalletThemeColor.fromKey(selectedColorKey).toAccentColor()

    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        WalletIcon.entries.forEach { icon ->
            val selected = icon == selectedIcon
            val containerColor by animateColorAsState(
                targetValue = if (selected) accentColor.copy(alpha = 0.2f) else MtColors.Muted.copy(alpha = 0.68f),
                animationSpec = tween(durationMillis = 180),
                label = "walletIconContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) accentColor else MtColors.TextSecondary,
                animationSpec = tween(durationMillis = 180),
                label = "walletIconContent",
            )
            val scale by animateFloatAsState(
                targetValue = if (selected) 1f else 1f,
                animationSpec = tween(durationMillis = 180),
                label = "walletIconScale",
            )

            Surface(
                onClick = { onIconSelected(icon) },
                modifier = Modifier
                    .size(56.dp)
                    .scale(scale),
                shape = MtShapes.pill,
                color = containerColor,
                contentColor = contentColor,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (selected) accentColor else MtColors.Stroke.copy(alpha = 0.55f),
                ),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(id = icon.drawableRes()),
                        contentDescription = stringResource(id = icon.contentDescriptionRes()),
                        tint = contentColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}
