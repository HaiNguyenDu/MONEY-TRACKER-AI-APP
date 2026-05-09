package com.example.moneytrackerai.feature.wallet.presentation.add

import androidx.compose.runtime.Composable
import com.example.moneytrackerai.core.common.notification.AppNotification
import com.example.moneytrackerai.feature.wallet.presentation.add_edit.AddEditWalletRoute
import com.example.moneytrackerai.feature.wallet.presentation.add_edit.WalletFormMode

@Composable
fun AddWalletRoute(
    onNavigateBack: () -> Unit,
    onNavigateToMain: () -> Unit,
    onShowNotification: (AppNotification) -> Unit,
) {
    AddEditWalletRoute(
        mode = WalletFormMode.Add,
        onBackClick = onNavigateBack,
        onWalletSaved = onNavigateBack,
        onWalletDeleted = onNavigateBack,
        onFirstWalletCreated = onNavigateToMain,
        onShowNotification = onShowNotification,
    )
}
