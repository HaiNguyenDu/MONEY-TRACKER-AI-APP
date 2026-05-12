package com.example.moneytrackerai.feature.budget_report.presentation.detail.component

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.feature.budget_report.presentation.detail.BudgetStatusUi

internal fun BudgetStatusUi.accentColor(): Color {
    return when (this) {
        BudgetStatusUi.OnTrack -> MtColors.Success
        BudgetStatusUi.NearLimit -> MtColors.Warning
        BudgetStatusUi.OverBudget -> MtColors.Danger
    }
}

internal fun BudgetStatusUi.cardBrush(): Brush {
    val accent = accentColor()
    return Brush.linearGradient(
        colors = listOf(
            MtColors.TextPrimary.copy(alpha = 0.08f),
            accent.copy(alpha = 0.18f),
            MtColors.SurfaceCard.copy(alpha = 0.86f),
        ),
    )
}

