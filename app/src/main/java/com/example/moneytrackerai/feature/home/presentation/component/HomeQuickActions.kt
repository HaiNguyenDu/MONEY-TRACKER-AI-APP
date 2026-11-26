package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.feature.home.presentation.HomeQuickActionType
import com.example.moneytrackerai.feature.home.presentation.HomeQuickActionUiModel

@Composable
fun HomeQuickActions(
    actions: List<HomeQuickActionUiModel>,
    onActionClick: (HomeQuickActionType) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        actions.forEach { action ->
            QuickActionItem(
                action = action,
                onClick = { onActionClick(action.type) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QuickActionItem(
    action: HomeQuickActionUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tint by animateColorAsState(
        targetValue = when (action.type) {
            HomeQuickActionType.Expense -> MtColors.SecondaryAccent
            HomeQuickActionType.Income -> MtColors.Success
            HomeQuickActionType.ScanBill -> MtColors.Primary
            HomeQuickActionType.Report -> MtColors.AccentBlue
        },
        label = "quickActionTint",
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        androidx.compose.foundation.layout.Box(
            modifier = Modifier
                .size(46.dp)
                .clip(MtShapes.large)
                .background(MtColors.SurfaceCardAlt.copy(alpha = 0.88f))
                .border(1.dp, MtColors.Stroke.copy(alpha = 0.58f), MtShapes.large)
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(id = action.iconRes),
                contentDescription = labelFor(action.type),
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = labelFor(action.type),
            color = MtColors.TextPrimary,
            style = MtTypography.caption.copy(fontWeight = FontWeight.SemiBold),
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun labelFor(type: HomeQuickActionType): String {
    return when (type) {
        HomeQuickActionType.Expense -> stringResource(id = R.string.home_quick_expense)
        HomeQuickActionType.Income -> stringResource(id = R.string.home_quick_income)
        HomeQuickActionType.ScanBill -> stringResource(id = R.string.home_quick_scan_bill)
        HomeQuickActionType.Report -> stringResource(id = R.string.home_quick_report)
    }
}
