package com.example.moneytrackerai.feature.auth.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun AuthBottomSwitchText(
    prompt: String,
    actionText: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = prompt,
            color = MtColors.TextSecondary,
            style = MoneyTrackerTypography.caption.copy(fontWeight = FontWeight.Medium)
        )
        TextButton(onClick = onActionClick) {
            Text(
                text = actionText,
                color = MtColors.AccentBlue,
                style = MoneyTrackerTypography.button,
            )
        }
    }
}
