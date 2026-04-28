package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtGradient
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun MtWalletCard(
    walletName: String,
    balance: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    MtGradientCard(
        modifier = modifier.fillMaxWidth(),
        brush = MtGradient.wallet,
        borderColor = MtColors.Primary.copy(alpha = 0.35f),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(MtSpacing.sm))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = walletName,
                        color = MtColors.TextSecondary,
                        style = MtTypography.caption,
                    )
                    if (subtitle != null) {
                        Text(
                            text = subtitle,
                            color = MtColors.TextMuted,
                            style = MtTypography.smallCaption,
                        )
                    }
                }
                action?.invoke()
            }
            Column {
                Text(
                    text = balance,
                    color = MtColors.TextPrimary,
                    style = MtTypography.heading1,
                )
                Spacer(modifier = Modifier.height(MtSpacing.xs))
                Text(
                    text = "Available balance",
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                )
            }
        }
    }
}
