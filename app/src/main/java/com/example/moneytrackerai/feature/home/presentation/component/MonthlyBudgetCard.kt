package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography

@Composable
fun MonthlyBudgetCard(
    remaining: String,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "budgetProgress",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCard.copy(alpha = 0.94f))
            .border(1.dp, MtColors.Primary.copy(alpha = 0.2f), MtShapes.card)
            .padding(MtSpacing.lg),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(id = R.string.home_monthly_budget),
                    color = MtColors.TextPrimary,
                    style = MtTypography.titleMedium,
                )
                Text(
                    text = remaining,
                    color = MtColors.TextSecondary,
                    style = MtTypography.caption,
                )
            }
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                color = MtColors.TextPrimary,
                style = MtTypography.heading2,
            )
        }
        Box(
            modifier = Modifier
                .padding(top = MtSpacing.lg)
                .fillMaxWidth()
                .height(10.dp)
                .clip(MtShapes.pill)
                .background(MtColors.Background.copy(alpha = 0.8f)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)
                    .height(10.dp)
                    .clip(MtShapes.pill)
                    .background(MtColors.SecondaryAccent),
            )
        }
    }
}
