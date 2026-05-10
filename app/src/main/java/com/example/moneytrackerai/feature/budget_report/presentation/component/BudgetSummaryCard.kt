package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.budget_report.presentation.TotalBudgetUiModel

@Composable
fun BudgetSummaryCard(
    totalBudget: TotalBudgetUiModel,
    warningCount: Int,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MtShapes.card,
        color = MtColors.SurfaceCard.copy(alpha = 0.46f),
        border = BorderStroke(1.dp, MtColors.White.copy(alpha = 0.1f)),
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.linearGradient(
                        listOf(
                            MtColors.Primary.copy(alpha = 0.28f),
                            MtColors.SurfaceCard.copy(alpha = 0.58f),
                            MtColors.AccentBlue.copy(alpha = 0.14f),
                        ),
                    ),
                )
                .padding(MtSpacing.lg),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.budget_remaining_budget),
                        style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MtColors.TextSecondary,
                    )
                    Text(
                        text = totalBudget.remainingAmount,
                        style = MtTypography.heading1,
                        color = if (totalBudget.isExceeded) MtColors.Danger else MtColors.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = stringResource(R.string.budget_of_total, totalBudget.budgetAmount),
                        style = MtTypography.caption,
                        color = MtColors.TextSecondary.copy(alpha = 0.72f),
                    )
                }
                Spacer(modifier = Modifier.width(MtSpacing.md))
                BudgetProgressRing(
                    progress = totalBudget.progress,
                    percent = totalBudget.progressPercent,
                    isExceeded = totalBudget.isExceeded,
                )
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MtShapes.large,
                color = MtColors.SurfaceCardAlt.copy(alpha = 0.66f),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = MtSpacing.md, vertical = MtSpacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(MtSpacing.md),
                ) {
                    Text(
                        text = if (warningCount > 0) "!" else "+",
                        color = if (warningCount > 0) MtColors.SecondaryAccent else MtColors.Success,
                        style = MtTypography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    )
                    Text(
                        text = if (warningCount > 0) {
                            stringResource(R.string.budget_ai_warning_message)
                        } else {
                            stringResource(R.string.budget_ai_on_track_message)
                        },
                        color = MtColors.TextPrimary,
                        style = MtTypography.bodyMedium,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

@Composable
private fun BudgetProgressRing(
    progress: Float,
    percent: Int,
    isExceeded: Boolean,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 650),
        label = "budgetProgressRing",
    )
    val ringColor = if (isExceeded) MtColors.Danger else MtColors.Primary
    val displayPercent = if (percent > 999) "999+%" else "$percent%"

    Box(
        modifier = modifier.size(78.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(78.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            val topLeft = Offset(stroke.width / 2f, stroke.width / 2f)
            drawArc(
                color = MtColors.Muted.copy(alpha = 0.5f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke,
            )
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = stroke,
            )
        }
        Text(
            text = displayPercent,
            style = MtTypography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MtColors.TextPrimary,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}
