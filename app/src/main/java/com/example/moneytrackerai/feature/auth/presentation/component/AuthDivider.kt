package com.example.moneytrackerai.feature.auth.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun AuthDivider(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(min = 48.dp)
                .height(1.dp)
                .background(MtColors.Stroke),
        )
        Text(
            text = text,
            color = MtColors.TextMuted,
            style = MoneyTrackerTypography.smallCaption.copy(fontWeight = FontWeight.Bold,),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .widthIn(min = 48.dp)
                .height(1.dp)
                .background(MtColors.Stroke),
        )
    }
}
