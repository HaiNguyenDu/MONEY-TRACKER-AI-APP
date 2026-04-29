package com.example.moneytrackerai.feature.home.presentation.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtSpacing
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
