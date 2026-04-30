package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.shared.component.SquareIconButton

@Composable
fun WalletListHeader(
    onAddWalletClick: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        SquareIconButton(
            onClick = onBackClick,
            emphasized = true,
        )

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.wallet_list_title),
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
            )
            Text(
                text = stringResource(R.string.wallet_list_screen_subtitle),
                color = MtColors.TextSecondary.copy(alpha = 0.72f),
                style = MtTypography.bodyMedium,
            )
        }

        Icon(
            imageVector = Icons.Rounded.Add,
            contentDescription = null,
            modifier = Modifier
                .size(30.dp)
                .clickable {
                    onAddWalletClick()
                },
        )
    }
}
