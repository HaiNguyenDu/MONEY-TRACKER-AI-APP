package com.example.moneytrackerai.feature.auth.presentation.signin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtSpacing
import com.example.moneytrackerai.core.designsystem.component.MtPrimaryButton
import com.example.moneytrackerai.core.designsystem.component.MtTextField
import com.example.moneytrackerai.feature.auth.presentation.component.AuthBottomSwitchText
import com.example.moneytrackerai.feature.auth.presentation.component.AuthDivider
import com.example.moneytrackerai.feature.auth.presentation.component.AuthFieldLabel
import com.example.moneytrackerai.feature.auth.presentation.component.AuthHeader
import com.example.moneytrackerai.feature.auth.presentation.component.AuthIcon
import com.example.moneytrackerai.feature.auth.presentation.component.AuthPasswordTextField
import com.example.moneytrackerai.feature.auth.presentation.component.GoogleAuthButton
import com.example.moneytrackerai.shared.component.BackgroundType
import com.example.moneytrackerai.shared.component.InlineErrorBanner
import com.example.moneytrackerai.shared.component.ScreenBackground
import com.example.moneytrackerai.shared.component.localizedMessage
import com.example.moneytrackerai.shared.component.localizedString

@Composable
fun SignInScreen(
    uiState: SignInUiState,
    onEvent: (SignInUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenBackground(modifier = modifier, backgroundType = BackgroundType.DEFAULT) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MtSpacing.xl, vertical = 56.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthHeader()
            Spacer(modifier = Modifier.height(MtSpacing.xl))
            Text(
                text = stringResource(R.string.auth_sign_in_title),
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.displayMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.auth_sign_in_subtitle),
                modifier = Modifier.padding(top = MtSpacing.xs),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(54.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AuthContentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                AuthFieldLabel(text = stringResource(R.string.auth_email_label))
                MtTextField(
                    value = uiState.email,
                    onValueChange = { onEvent(SignInUiEvent.EmailChanged(it)) },
                    placeholder = stringResource(R.string.auth_email_placeholder),
                    supportingText = uiState.emailError?.localizedString(),
                    isError = uiState.emailError != null,
                    keyboardType = KeyboardType.Email,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next,
                    ),
                    leadingIcon = {
                        AuthIcon(
                            iconResId = R.drawable.ic_auth_mail,
                            contentDescription = null,
                        )
                    },
                    textStyle = MoneyTrackerTypography.bodyMedium.copy(color = MtColors.White),
                )

                Spacer(modifier = Modifier.height(MtSpacing.sm))
                AuthFieldLabel(text = stringResource(R.string.auth_password_label))
                AuthPasswordTextField(
                    value = uiState.password,
                    onValueChange = { onEvent(SignInUiEvent.PasswordChanged(it)) },
                    placeholder = stringResource(R.string.auth_password_placeholder),
                    isPasswordVisible = uiState.isPasswordVisible,
                    onTogglePasswordVisibility = {
                        onEvent(SignInUiEvent.TogglePasswordVisibility)
                    },
                    errorText = uiState.passwordError?.localizedString(),
                )

                TextButton(
                    onClick = { onEvent(SignInUiEvent.ForgotPasswordClicked) },
                    modifier = Modifier.align(Alignment.End),
                ) {
                    Text(
                        text = stringResource(R.string.auth_forgot_password),
                        color = MtColors.SecondaryAccent,
                        style = MoneyTrackerTypography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    )
                }

                InlineErrorBanner(
                    message = uiState.generalError?.localizedMessage(),
                    modifier = Modifier.fillMaxWidth(),
                )

                MtPrimaryButton(
                    text = stringResource(R.string.auth_sign_in_button),
                    onClick = { onEvent(SignInUiEvent.SubmitClicked) },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !uiState.isLoading,
                    isLoading = uiState.isLoading,
                )
            }

            AuthDivider(
                text = stringResource(R.string.auth_or_continue_with),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AuthContentMaxWidth)
                    .padding(top = 52.dp),
            )
            GoogleAuthButton(
                text = stringResource(R.string.auth_continue_with_google),
                onClick = { onEvent(SignInUiEvent.GoogleAuthClicked) },
                modifier = Modifier
                    .widthIn(max = AuthContentMaxWidth)
                    .padding(top = MtSpacing.md),
                enabled = !uiState.isLoading,
            )
            AuthBottomSwitchText(
                prompt = stringResource(R.string.auth_dont_have_account),
                actionText = stringResource(R.string.auth_sign_up_button),
                onActionClick = { onEvent(SignInUiEvent.SignUpClicked) },
                modifier = Modifier.padding(top = MtSpacing.xs),
            )
        }
    }
}

private val AuthContentMaxWidth = 420.dp
