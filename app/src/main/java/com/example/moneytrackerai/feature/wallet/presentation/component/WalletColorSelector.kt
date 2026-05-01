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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.presentation.add.WalletThemeColor

@Composable
fun WalletColorSelector(
    selectedColorKey: String,
    onColorSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = modifier.horizontalScroll(scrollState).padding(horizontal = 5.dp),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        WalletThemeColor.entries.forEach { color ->
            val selected = color.key == selectedColorKey
            val scale by animateFloatAsState(
                targetValue = if (selected) 1.08f else 1f,
                animationSpec = tween(durationMillis = 160),
                label = "walletColorScale",
            )
            val borderColor by animateColorAsState(
                targetValue = if (selected) MtColors.White else Color.Transparent,
                animationSpec = tween(durationMillis = 160),
                label = "walletColorBorder",
            )

            Surface(
                onClick = { onColorSelected(color.key) },
                modifier = Modifier
                    .size(48.dp)
                    .scale(scale),
                shape = MtShapes.pill,
                color = color.toAccentColor(),
                border = BorderStroke(2.dp, borderColor),
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    if (selected) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_notification_success),
                            contentDescription = stringResource(id = R.string.wallet_color_selected),
                            tint = MtColors.White,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}
