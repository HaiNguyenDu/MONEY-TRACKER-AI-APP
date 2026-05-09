package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun WalletTotalBalanceSection(
    totalBalance: String,
    hiddenWalletCount: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
    ) {
        Text(
            text = stringResource(id = R.string.wallet_total_balance),
            color = MtColors.TextSecondary.copy(alpha = 0.72f),
            style = MtTypography.heading2.copy(fontWeight = FontWeight.Medium),
            textAlign = TextAlign.Center,
        )
        Text(
            text = totalBalance,
            color = MtColors.TextPrimary,
            style = MtTypography.displayLarge,
            textAlign = TextAlign.Center,
        )
        if (hiddenWalletCount > 0) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(MtSpacing.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "i",
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = pluralStringResource(
                        id = R.plurals.wallet_hidden_count,
                        count = hiddenWalletCount,
                        hiddenWalletCount,
                    ),
                    color = MtColors.TextSecondary.copy(alpha = 0.76f),
                    style = MtTypography.bodyMedium,
                )
            }
        }
    }
}
