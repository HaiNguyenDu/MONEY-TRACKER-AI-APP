package com.example.moneytrackerai.feature.wallet.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun WalletListHeader(
    onAddWalletClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(id = R.string.wallet_list_title),
            color = MtColors.TextPrimary,
            style = MtTypography.displayLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.weight(1f),
        )
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(MtShapes.large)
                .background(MtColors.Primary.copy(alpha = 0.18f))
                .border(1.dp, MtColors.Primary.copy(alpha = 0.62f), MtShapes.large)
                .clickable(onClick = onAddWalletClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_wallet_add),
                contentDescription = stringResource(id = R.string.wallet_cd_add_wallet),
                tint = MtColors.Primary,
                modifier = Modifier.size(30.dp),
            )
        }
    }
}
