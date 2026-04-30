package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
internal fun TimePeriodAmountHint(
    showAmounts: Boolean,
    label: String,
    onShowAmountsChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                style = MoneyTrackerTypography.smallCaption,
                color = MtColors.TextSecondary,
            )
            Spacer(modifier = Modifier.width(MtSpacing.xs))
            Text(
                text = "+IN",
                style = MoneyTrackerTypography.smallCaption,
                color = MtColors.Success,
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = "-OUT",
                style = MoneyTrackerTypography.smallCaption,
                color = MtColors.SecondaryAccent,
            )
        }
        Switch(
            checked = showAmounts,
            onCheckedChange = onShowAmountsChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = MtColors.TextPrimary,
                checkedTrackColor = MtColors.Primary,
                uncheckedThumbColor = MtColors.TextMuted,
                uncheckedTrackColor = MtColors.Muted,
                uncheckedBorderColor = MtColors.Stroke,
            ),
        )
    }
}
