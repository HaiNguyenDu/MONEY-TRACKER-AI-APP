package com.example.moneytrackerai.feature.auth.presentation.component

import androidx.annotation.DrawableRes
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.moneytrackerai.R
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.component.MtTextField

@Composable
fun AuthPasswordTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPasswordVisible: Boolean,
    onTogglePasswordVisibility: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    errorText: String? = null,
    imeAction: ImeAction = ImeAction.Done,
    @DrawableRes leadingIconResId: Int = R.drawable.ic_auth_lock,
) {
    MtTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = placeholder,
        modifier = modifier,
        label = label,
        supportingText = errorText,
        isError = errorText != null,
        keyboardType = KeyboardType.Password,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction,
        ),
        visualTransformation = if (isPasswordVisible) {
            VisualTransformation.None
        } else {
            PasswordVisualTransformation()
        },
        leadingIcon = {
            AuthIcon(
                iconResId = leadingIconResId,
                contentDescription = null,
            )
        },
        trailingIcon = {
            IconButton(onClick = onTogglePasswordVisibility) {
                AuthIcon(
                    iconResId = if (isPasswordVisible) {
                        R.drawable.ic_auth_eye
                    } else {
                        R.drawable.ic_auth_eye_off
                    },
                    contentDescription = if (isPasswordVisible) {
                        stringResource(R.string.cd_hide_password)
                    } else {
                        stringResource(R.string.cd_show_password)
                    },
                )
            }
        },
        textStyle = MoneyTrackerTypography.bodyMedium.copy(color = MtColors.White),
    )
}
