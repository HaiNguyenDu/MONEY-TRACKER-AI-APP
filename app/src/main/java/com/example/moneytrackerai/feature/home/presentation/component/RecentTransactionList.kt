package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.MtTypography
import com.example.moneytrackerai.core.designsystem.component.MtTransactionRow
import com.example.moneytrackerai.feature.home.presentation.HomeTransactionUiModel

@Composable
fun RecentTransactionList(
    transactions: List<HomeTransactionUiModel>,
    onSeeAllClick: () -> Unit,
    onTransactionClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
    ) {
        HomeSectionHeader(
            title = stringResource(id = R.string.home_recent_transactions),
            actionLabel = stringResource(id = R.string.home_see_all),
            onActionClick = onSeeAllClick,
        )
        Column(
            modifier = Modifier.padding(horizontal = MtSpacing.xl),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.sm),
        ) {
            if (transactions.isEmpty()) {
                HomeTransactionEmptyCard()
            } else {
                transactions.forEach { transaction ->
                    MtTransactionRow(
                        title = transaction.title,
                        subtitle = transaction.subtitle,
                        amount = transaction.amount,
                        isIncome = transaction.isIncome,
                        categoryIconKey = transaction.categoryIconKey,
                        onClick = { onTransactionClick(transaction.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeTransactionEmptyCard() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MtShapes.card)
            .background(MtColors.SurfaceCard.copy(alpha = 0.82f))
            .border(1.dp, MtColors.Stroke, MtShapes.card)
            .padding(MtSpacing.lg),
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        Text(
            text = stringResource(id = R.string.transaction_empty_title),
            color = MtColors.TextPrimary,
            style = MtTypography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = stringResource(id = R.string.transaction_empty_description),
            color = MtColors.TextSecondary,
            style = MtTypography.bodyMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
