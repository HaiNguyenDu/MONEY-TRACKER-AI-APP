package com.example.moneytrackerai.shared.component.timeperiod

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
internal fun TimePeriodPickerFooter(
    clearText: String,
    applyText: String,
    applyEnabled: Boolean,
    onClear: () -> Unit,
    onApply: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        OutlinedButton(
            onClick = onClear,
            modifier = Modifier
                .weight(0.85f)
                .height(56.dp),
            shape = MtShapes.large,
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.7f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = MtColors.SurfaceCard.copy(alpha = 0.74f),
                contentColor = MtColors.TextPrimary,
            ),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Text(text = clearText, style = MoneyTrackerTypography.button)
        }
        Button(
            onClick = onApply,
            modifier = Modifier
                .weight(1.35f)
                .height(56.dp),
            enabled = applyEnabled,
            shape = MtShapes.large,
            colors = ButtonDefaults.buttonColors(
                containerColor = MtColors.Primary,
                contentColor = MtColors.TextPrimary,
                disabledContainerColor = MtColors.Muted,
                disabledContentColor = MtColors.TextMuted,
            ),
            contentPadding = ButtonDefaults.ContentPadding,
        ) {
            Text(
                text = applyText,
                style = MoneyTrackerTypography.button,
                modifier = Modifier.padding(horizontal = MtSpacing.md),
            )
        }
    }
}
