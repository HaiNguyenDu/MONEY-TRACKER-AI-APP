package com.example.moneytrackerai.feature.auth.presentation.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors

@Composable
fun AuthFieldLabel(
    text: String,
) {
    Text(
        text = text,
        color = MtColors.TextSecondary,
        style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Bold),
    )
}
