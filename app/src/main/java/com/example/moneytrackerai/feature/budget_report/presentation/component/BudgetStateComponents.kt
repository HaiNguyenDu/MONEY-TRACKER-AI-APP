package com.example.moneytrackerai.feature.budget_report.presentation.component

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.common.result.AppError
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.shared.component.localizedMessage

@Composable
fun BudgetLoadingState(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "budgetLoading")
    val alpha by transition.animateFloat(
        initialValue = 0.38f,
        targetValue = 0.82f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "budgetLoadingAlpha",
    )

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        contentPadding = PaddingValues(top = MtSpacing.xl, bottom = 132.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(MtSpacing.sm)) {
                LoadingBlock(widthFraction = 0.42f, height = 34.dp, alpha = alpha)
                LoadingBlock(widthFraction = 0.64f, height = 18.dp, alpha = alpha)
            }
        }
        item { LoadingBlock(widthFraction = 0.62f, height = 52.dp, alpha = alpha) }
        item { LoadingBlock(widthFraction = 1f, height = 230.dp, alpha = alpha) }
        item { LoadingBlock(widthFraction = 1f, height = 92.dp, alpha = alpha) }
        item { LoadingBlock(widthFraction = 1f, height = 132.dp, alpha = alpha) }
        item { LoadingBlock(widthFraction = 1f, height = 132.dp, alpha = alpha) }
    }
}

@Composable
fun BudgetErrorState(
    error: AppError?,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MtShapes.card,
            color = MtColors.SurfaceCardAlt.copy(alpha = 0.9f),
            border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.56f)),
        ) {
            Column(
                modifier = Modifier.padding(MtSpacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                Text(
                    text = stringResource(R.string.error_unknown_title),
                    style = MtTypography.titleMedium,
                    color = MtColors.TextPrimary,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = error?.localizedMessage() ?: stringResource(R.string.error_unknown),
                    style = MtTypography.bodyMedium,
                    color = MtColors.TextSecondary,
                    textAlign = TextAlign.Center,
                )
                Surface(
                    onClick = onRetryClick,
                    shape = MtShapes.pill,
                    color = MtColors.Primary,
                ) {
                    Text(
                        text = stringResource(R.string.common_try_again),
                        style = MtTypography.button,
                        color = MtColors.TextPrimary,
                        modifier = Modifier.padding(horizontal = MtSpacing.xl, vertical = MtSpacing.sm),
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetEmptyState(
    periodLabel: String,
    onPreviousMonthClick: () -> Unit,
    onNextMonthClick: () -> Unit,
    onCreateBudgetClick: () -> Unit,
    onAddBudgetClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
        contentPadding = PaddingValues(
            start = MtSpacing.xl,
            top = MtSpacing.xl,
            end = MtSpacing.xl,
            bottom = 132.dp,
        ),
    ) {
        item {
            BudgetHeader(
                onAddBudgetClick = onAddBudgetClick,
            )
        }
        item {
            BudgetPeriodSelector(
                periodLabel = periodLabel,
                onPreviousMonthClick = onPreviousMonthClick,
                onNextMonthClick = onNextMonthClick,
                onPeriodClick = {},
            )
        }
        item {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                shape = MtShapes.card,
                color = MtColors.SurfaceCard.copy(alpha = 0.44f),
                border = BorderStroke(1.dp, MtColors.Stroke.copy(alpha = 0.42f)),
            ) {
                Column(
                    modifier = Modifier.padding(MtSpacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Surface(
                        modifier = Modifier.width(76.dp).height(76.dp),
                        shape = MtShapes.pill,
                        color = MtColors.Primary.copy(alpha = 0.26f),
                        content = {},
                    )
                    Text(
                        text = stringResource(R.string.budget_empty_title),
                        style = MtTypography.titleMedium,
                        color = MtColors.TextPrimary,
                        modifier = Modifier.padding(top = MtSpacing.lg),
                    )
                    Text(
                        text = stringResource(R.string.budget_empty_description),
                        style = MtTypography.bodyMedium,
                        color = MtColors.TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = MtSpacing.xs),
                    )
                    Surface(
                        onClick = onCreateBudgetClick,
                        shape = MtShapes.pill,
                        color = MtColors.Primary,
                        modifier = Modifier.padding(top = MtSpacing.xl),
                    ) {
                        Text(
                            text = stringResource(R.string.budget_create_budget),
                            style = MtTypography.button,
                            color = MtColors.TextPrimary,
                            modifier = Modifier.padding(horizontal = MtSpacing.xxl, vertical = MtSpacing.md),
                        )
                    }
                }
            }
        }
        item {
            CreateBudgetCard(onClick = onCreateBudgetClick)
        }
    }
}

@Composable
private fun LoadingBlock(
    widthFraction: Float,
    height: androidx.compose.ui.unit.Dp,
    alpha: Float,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(height)
            .clip(MtShapes.large)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(
                        MtColors.SurfaceCard.copy(alpha = alpha),
                        MtColors.Primary.copy(alpha = alpha * 0.5f),
                        MtColors.SurfaceCardAlt.copy(alpha = alpha),
                    ),
                ),
            ),
    )
}
