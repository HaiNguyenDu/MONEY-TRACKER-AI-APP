package com.example.moneytrackerai.feature.auth.presentation.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.component.AppButton
import com.example.moneytrackerai.core.designsystem.component.AppErrorView
import com.example.moneytrackerai.core.designsystem.component.AppLoading
import com.example.moneytrackerai.core.designsystem.component.AppTextField

@Composable
fun LoginScreen(
    uiState: LoginUiState,
    onEvent: (LoginUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold { contentPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(contentPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                text = "Sign in",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = "Money Tracker Ai",
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
            AppTextField(
                value = uiState.email,
                onValueChange = { onEvent(LoginUiEvent.EmailChanged(it)) },
                label = "Email",
                modifier = Modifier.fillMaxWidth(),
                keyboardType = KeyboardType.Email,
                isError = uiState.errorMessage != null,
            )
            AppTextField(
                value = uiState.password,
                onValueChange = { onEvent(LoginUiEvent.PasswordChanged(it)) },
                label = "Password",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
                keyboardType = KeyboardType.Password,
                visualTransformation = PasswordVisualTransformation(),
                isError = uiState.errorMessage != null,
            )
            if (uiState.errorMessage != null) {
                AppErrorView(
                    message = uiState.errorMessage,
                    modifier = Modifier.padding(top = 8.dp),
                )
            }
            AppButton(
                text = "Sign in",
                onClick = { onEvent(LoginUiEvent.SubmitClicked) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp),
                enabled = !uiState.isLoading,
            )
            if (uiState.isLoading) {
                AppLoading()
            }
        }
    }
}
