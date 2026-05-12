package com.example.moneytrackerai.feature.profile.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Feedback
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Password
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallet
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Numbers
import androidx.compose.material.icons.rounded.Publish
import androidx.compose.material.icons.rounded.StarRate
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtOutlinedButton
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.feature.profile.domain.model.AppLanguage
import com.example.moneytrackerai.feature.profile.presentation.component.DeleteAccountConfirmDialog
import com.example.moneytrackerai.feature.profile.presentation.component.LanguagePickerBottomSheet
import com.example.moneytrackerai.feature.profile.presentation.component.LogoutConfirmDialog
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileHeader
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileSectionCard
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileSectionTitle
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileSettingRow
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileToggleRow
import com.example.moneytrackerai.feature.profile.presentation.component.ProfileUserCard
import com.example.moneytrackerai.core.designsystem.MtTypography
import androidx.compose.material3.Text
import androidx.compose.ui.graphics.Color

@Composable
fun ProfileScreen(
    uiState: ProfileUiState,
    onEvent: (ProfileUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ProfileBackground),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(MtSpacing.lg),
            contentPadding = PaddingValues(
                start = MtSpacing.xl,
                end = MtSpacing.xl,
                top = MtSpacing.lg,
                bottom = 124.dp,
            ),
        ) {
            item {
                ProfileHeader(
                    onHeaderActionClick = { onEvent(ProfileUiEvent.OnHeaderActionClick) },
                )
            }
            item {
                ProfileUserCard(
                    userName = uiState.userName,
                    email = uiState.email,
                    initials = uiState.initials,
                    planLabel = uiState.planLabel,
                    onEditProfileClick = { onEvent(ProfileUiEvent.OnEditProfileClick) },
                    onUpgradePlanClick = { onEvent(ProfileUiEvent.OnUpgradePlanClick) },
                )
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_money_management)) }
            item {
                ProfileSectionCard {
                    ProfileSettingRow(
                        icon = Icons.Rounded.Wallet,
                        title = stringResource(id = R.string.profile_my_wallets),
                        subtitle = stringResource(id = R.string.profile_my_wallets_subtitle),
                        onClick = { onEvent(ProfileUiEvent.OnMyWalletsClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.CreditCard,
                        title = stringResource(id = R.string.profile_default_wallet),
                        value = uiState.defaultWalletName,
                        onClick = { onEvent(ProfileUiEvent.OnDefaultWalletClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Publish,
                        title = stringResource(id = R.string.profile_default_currency),
                        value = uiState.currencyLabel,
                        onClick = { onEvent(ProfileUiEvent.OnDefaultCurrencyClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.WarningAmber,
                        title = stringResource(id = R.string.profile_budget_warning),
                        subtitle = uiState.budgetWarningLabel,
                        onClick = { onEvent(ProfileUiEvent.OnBudgetWarningClick) },
                        isLast = true,
                    )
                }
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_preferences)) }
            item {
                ProfileSectionCard {
                    ProfileSettingRow(
                        icon = Icons.Rounded.Language,
                        title = stringResource(id = R.string.profile_language),
                        value = uiState.language.displayLabel(),
                        onClick = { onEvent(ProfileUiEvent.OnLanguageClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.DarkMode,
                        title = stringResource(id = R.string.profile_theme),
                        value = uiState.themeLabel,
                        onClick = { onEvent(ProfileUiEvent.OnThemeClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Event,
                        title = stringResource(id = R.string.profile_date_format),
                        value = uiState.dateFormatLabel,
                        onClick = { onEvent(ProfileUiEvent.OnDateFormatClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Numbers,
                        title = stringResource(id = R.string.profile_number_format),
                        value = uiState.numberFormatLabel,
                        onClick = { onEvent(ProfileUiEvent.OnNumberFormatClick) },
                        isLast = true,
                    )
                }
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_ai_features)) }
            item {
                ProfileSectionCard {
                    ProfileToggleRow(
                        icon = Icons.Rounded.ReceiptLong,
                        title = stringResource(id = R.string.profile_ai_bill_scan),
                        subtitle = stringResource(id = R.string.profile_ai_bill_scan_subtitle),
                        checked = uiState.aiBillScanEnabled,
                        onCheckedChange = { onEvent(ProfileUiEvent.OnAiBillScanChanged(it)) },
                    )
                    ProfileToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(id = R.string.profile_ai_category_suggestions),
                        subtitle = stringResource(id = R.string.profile_ai_category_suggestions_subtitle),
                        checked = uiState.aiCategorySuggestionsEnabled,
                        onCheckedChange = { onEvent(ProfileUiEvent.OnAiCategorySuggestionsChanged(it)) },
                    )
                    ProfileToggleRow(
                        icon = Icons.Rounded.SmartToy,
                        title = stringResource(id = R.string.profile_smart_spending_insights),
                        subtitle = stringResource(id = R.string.profile_smart_spending_insights_subtitle),
                        checked = uiState.smartSpendingInsightsEnabled,
                        onCheckedChange = { onEvent(ProfileUiEvent.OnSmartSpendingInsightsChanged(it)) },
                        isLast = true,
                    )
                }
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_security)) }
            item {
                ProfileSectionCard {
                    ProfileToggleRow(
                        icon = Icons.Rounded.Fingerprint,
                        title = stringResource(id = R.string.profile_biometric_login),
                        subtitle = stringResource(id = R.string.profile_biometric_login_subtitle),
                        checked = uiState.biometricLoginEnabled,
                        onCheckedChange = { onEvent(ProfileUiEvent.OnBiometricLoginChanged(it)) },
                    )
                    ProfileToggleRow(
                        icon = Icons.Rounded.Lock,
                        title = stringResource(id = R.string.profile_app_lock),
                        subtitle = stringResource(id = R.string.profile_app_lock_subtitle),
                        checked = uiState.appLockEnabled,
                        onCheckedChange = { onEvent(ProfileUiEvent.OnAppLockChanged(it)) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Password,
                        title = stringResource(id = R.string.profile_change_password),
                        onClick = { onEvent(ProfileUiEvent.OnChangePasswordClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Security,
                        title = stringResource(id = R.string.profile_manage_sessions),
                        onClick = { onEvent(ProfileUiEvent.OnManageSessionsClick) },
                        isLast = true,
                    )
                }
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_data_privacy)) }
            item {
                ProfileSectionCard {
                    ProfileSettingRow(
                        icon = Icons.Rounded.Publish,
                        title = stringResource(id = R.string.profile_export_data),
                        onClick = { onEvent(ProfileUiEvent.OnExportDataClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Policy,
                        title = stringResource(id = R.string.profile_privacy_policy),
                        onClick = { onEvent(ProfileUiEvent.OnPrivacyPolicyClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Gavel,
                        title = stringResource(id = R.string.profile_terms_of_service),
                        onClick = { onEvent(ProfileUiEvent.OnTermsClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = stringResource(id = R.string.profile_clear_cache),
                        subtitle = uiState.cacheSizeText,
                        onClick = { onEvent(ProfileUiEvent.OnClearCacheClick) },
                        isLast = true,
                    )
                }
            }
            item { ProfileSectionTitle(title = stringResource(id = R.string.profile_support_about)) }
            item {
                ProfileSectionCard {
                    ProfileSettingRow(
                        icon = Icons.Rounded.HelpOutline,
                        title = stringResource(id = R.string.profile_help_center),
                        onClick = { onEvent(ProfileUiEvent.OnHelpCenterClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Feedback,
                        title = stringResource(id = R.string.profile_send_feedback),
                        onClick = { onEvent(ProfileUiEvent.OnSendFeedbackClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.StarRate,
                        title = stringResource(id = R.string.profile_rate_app),
                        onClick = { onEvent(ProfileUiEvent.OnRateAppClick) },
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Tune,
                        title = stringResource(id = R.string.profile_app_version),
                        value = uiState.appVersion,
                        onClick = {},
                        showChevron = false,
                    )
                    ProfileSettingRow(
                        icon = Icons.Rounded.Shield,
                        title = stringResource(id = R.string.profile_app_name),
                        onClick = {},
                        showChevron = false,
                        isLast = true,
                    )
                }
            }
            item {
                MtPrimaryButton(
                    text = stringResource(id = R.string.profile_log_out),
                    onClick = { onEvent(ProfileUiEvent.OnLogoutClick) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            item {
                MtOutlinedButton(
                    text = stringResource(id = R.string.profile_delete_account),
                    onClick = { onEvent(ProfileUiEvent.OnDeleteAccountClick) },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        LanguagePickerBottomSheet(
            visible = uiState.isLanguageSheetVisible,
            selectedLanguage = uiState.language,
            title = stringResource(id = R.string.profile_select_language),
            subtitle = stringResource(id = R.string.profile_select_language_subtitle),
            cancelText = stringResource(id = R.string.common_cancel),
            applyText = stringResource(id = R.string.common_apply),
            englishLabel = stringResource(id = R.string.profile_language_english),
            englishSubtitle = stringResource(id = R.string.profile_language_english_subtitle),
            vietnameseLabel = stringResource(id = R.string.profile_language_vietnamese),
            vietnameseSubtitle = stringResource(id = R.string.profile_language_vietnamese_subtitle),
            onDismissRequest = { onEvent(ProfileUiEvent.OnLanguagePickerDismiss) },
            onApply = { onEvent(ProfileUiEvent.OnLanguageApplied(it)) },
        )

        LogoutConfirmDialog(
            visible = uiState.showLogoutDialog,
            title = stringResource(id = R.string.profile_logout_title),
            message = stringResource(id = R.string.profile_logout_message),
            cancelText = stringResource(id = R.string.common_cancel),
            confirmText = stringResource(id = R.string.profile_log_out),
            onDismissRequest = { onEvent(ProfileUiEvent.OnDismissLogoutDialog) },
            onConfirmClick = { onEvent(ProfileUiEvent.OnConfirmLogout) },
        )

        DeleteAccountConfirmDialog(
            visible = uiState.showDeleteAccountDialog,
            title = stringResource(id = R.string.profile_delete_account_title),
            message = stringResource(id = R.string.profile_delete_account_message),
            cancelText = stringResource(id = R.string.common_cancel),
            confirmText = stringResource(id = R.string.profile_delete_account_confirm),
            onDismissRequest = { onEvent(ProfileUiEvent.OnDismissDeleteAccountDialog) },
            onConfirmClick = { onEvent(ProfileUiEvent.OnConfirmDeleteAccount) },
        )
    }
}

private fun AppLanguage.displayLabel(): String {
    return when (this) {
        AppLanguage.English -> "English"
        AppLanguage.Vietnamese -> "Tiếng Việt"
    }
}

private val ProfileBackground = Brush.verticalGradient(
    colors = listOf(
        Color(0xFFC6B3E4),
        MtColors.SurfaceCard.copy(alpha = 0.92f),
        MtColors.Background,
    ),
)
