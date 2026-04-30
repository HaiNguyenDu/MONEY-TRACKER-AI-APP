package com.example.moneytrackerai.feature.wallet.presentation

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun WalletDetailRoute(
    walletId: String,
    onBackClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MtColors.Background)
            .statusBarsPadding()
            .padding(MtSpacing.xl),
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt)
                .border(1.dp, MtColors.Stroke, MtShapes.large)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_wallet_arrow_back),
                contentDescription = stringResource(id = R.string.common_back),
                tint = MtColors.TextPrimary,
                modifier = Modifier.size(24.dp),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = stringResource(id = R.string.wallet_detail_title),
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
            )
            Text(
                text = walletId,
                color = MtColors.TextSecondary,
                style = MtTypography.caption.copy(fontWeight = FontWeight.Medium),
            )
        }
    }
}
