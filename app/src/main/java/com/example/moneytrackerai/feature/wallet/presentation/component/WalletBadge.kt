package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun WalletBadge(
    type: WalletBadgeType,
    modifier: Modifier = Modifier,
) {
    val label = when (type) {
        WalletBadgeType.Default -> stringResource(id = R.string.wallet_badge_default)
        WalletBadgeType.Excluded -> stringResource(id = R.string.wallet_badge_excluded)
    }
    val accent = when (type) {
        WalletBadgeType.Default -> MtColors.TextPrimary
        WalletBadgeType.Excluded -> MtColors.TextSecondary
    }
    Row(
        modifier = modifier
            .clip(MtShapes.pill)
            .background(MtColors.White.copy(alpha = 0.12f))
            .border(1.dp, MtColors.White.copy(alpha = 0.28f), MtShapes.pill)
            .padding(horizontal = MtSpacing.sm, vertical = MtSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = accent,
            style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
        )
    }
}

enum class WalletBadgeType {
    Default,
    Excluded,
}
