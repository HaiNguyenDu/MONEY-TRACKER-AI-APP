package com.example.moneytrackerai.feature.auth.presentation.signup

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
import com.example.moneytrackerai.feature.auth.presentation.component.AuthScreenBackground
import com.example.moneytrackerai.feature.auth.presentation.component.GoogleAuthButton
import com.example.moneytrackerai.feature.auth.presentation.signin.SignInUiEvent
import com.example.moneytrackerai.shared.component.BackgroundType
import com.example.moneytrackerai.shared.component.ScreenBackground

@Composable
fun SignUpScreen(
    uiState: SignUpUiState,
    onEvent: (SignUpUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    ScreenBackground(modifier = modifier, backgroundType = BackgroundType.STAR) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = MtSpacing.xl, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AuthHeader()
            Spacer(modifier = Modifier.height(MtSpacing.xl))
            Text(
                text = "Create Account",
                color = MtColors.TextPrimary,
                style = MoneyTrackerTypography.displayMedium,
                textAlign = TextAlign.Center,
            )
            Text(
                text = "Start tracking smarter with AI",
                modifier = Modifier.padding(top = MtSpacing.sm),
                color = MtColors.TextSecondary,
                style = MoneyTrackerTypography.bodyLarge,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(54.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AuthContentMaxWidth),
                verticalArrangement = Arrangement.spacedBy(MtSpacing.md),
            ) {
                AuthFieldLabel(text = "Full Name")
                MtTextField(
                    value = uiState.fullName,
                    onValueChange = { onEvent(SignUpUiEvent.FullNameChanged(it)) },
                    placeholder = "e.g. Sarah Jenkins",
                    supportingText = uiState.fullNameError,
                    isError = uiState.fullNameError != null,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                    leadingIcon = {
                        AuthIcon(
                            iconResId = R.drawable.ic_auth_person,
                            contentDescription = null,
                        )
                    },
                    textStyle = MoneyTrackerTypography.bodyLarge,
                )

                Spacer(modifier = Modifier.height(MtSpacing.sm))
                AuthFieldLabel(text = "Email Address")
                MtTextField(
                    value = uiState.email,
                    onValueChange = { onEvent(SignUpUiEvent.EmailChanged(it)) },
                    placeholder = "Enter your email",
                    supportingText = uiState.emailError,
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
                    textStyle = MoneyTrackerTypography.bodyLarge,
                )

                Spacer(modifier = Modifier.height(MtSpacing.sm))
                AuthFieldLabel(text = "Password")
                AuthPasswordTextField(
                    value = uiState.password,
                    onValueChange = { onEvent(SignUpUiEvent.PasswordChanged(it)) },
                    placeholder = "Create a password",
                    isPasswordVisible = uiState.isPasswordVisible,
                    onTogglePasswordVisibility = {
                        onEvent(SignUpUiEvent.TogglePasswordVisibility)
                    },
                    errorText = uiState.passwordError,
                    imeAction = ImeAction.Done,
                )

                Spacer(modifier = Modifier.height(MtSpacing.xs))

                TextButton(
                    onClick = { onEvent(SignUpUiEvent.SubmitClicked) },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                ) {
                    Text(
                        text = "Sign Up",
                        color = MtColors.White,
                        style = MoneyTrackerTypography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    )
                }
            }

            AuthDivider(
                text = "OR SIGN UP WITH",
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = AuthContentMaxWidth)
                    .padding(top = 52.dp),
            )
            GoogleAuthButton(
                text = "Sign up with Google",
                onClick = { onEvent(SignUpUiEvent.GoogleAuthClicked) },
                modifier = Modifier
                    .widthIn(max = AuthContentMaxWidth)
                    .padding(top = MtSpacing.md),
                enabled = !uiState.isLoading,
            )
            AuthBottomSwitchText(
                prompt = "Already have an account?",
                actionText = "Sign In",
                onActionClick = { onEvent(SignUpUiEvent.SignInClicked) },
                modifier = Modifier.padding(top = MtSpacing.xs),
            )
        }
    }
}

private val AuthContentMaxWidth = 420.dp
