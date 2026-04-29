package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.feature.wallet.domain.model.WalletType

@Composable
fun WalletTypeSelector(
    selectedType: WalletType,
    onTypeSelected: (WalletType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        WalletType.entries.forEach { type ->
            val selected = type == selectedType
            val containerColor by animateColorAsState(
                targetValue = if (selected) MtColors.Primary else MtColors.Muted.copy(alpha = 0.74f),
                animationSpec = tween(durationMillis = 180),
                label = "walletTypeContainer",
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) MtColors.White else MtColors.TextSecondary,
                animationSpec = tween(durationMillis = 180),
                label = "walletTypeContent",
            )

            Surface(
                onClick = { onTypeSelected(type) },
                modifier = Modifier
                    .heightIn(min = 46.dp),
                shape = MtShapes.pill,
                color = containerColor,
                contentColor = contentColor,
                border = BorderStroke(
                    width = 1.dp,
                    color = if (selected) MtColors.Primary.copy(alpha = 0.95f) else MtColors.Stroke,
                ),
            ) {
                Text(
                    text = stringResource(id = type.labelRes()),
                    style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = 12.dp),
                )
            }
        }
    }
}
