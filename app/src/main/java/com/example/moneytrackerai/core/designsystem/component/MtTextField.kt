package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.moneytrackerai.core.designsystem.MoneyTrackerTypography
import com.example.moneytrackerai.core.designsystem.MtColors
import com.example.moneytrackerai.core.designsystem.MtShapes
import com.example.moneytrackerai.core.designsystem.MtSpacing

@Composable
fun MtTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    label: String? = null,
    supportingText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = keyboardType,
        imeAction = ImeAction.Default,
    ),
    visualTransformation: VisualTransformation = VisualTransformation.None,
    shape: Shape = MtShapes.large,
    minHeight: Dp = 64.dp,
    textStyle: TextStyle = MoneyTrackerTypography.bodySmall,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(MtSpacing.xs),
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight),
            enabled = enabled,
            label = label?.let { { Text(text = it,modifier = Modifier.background(MtColors.Transparent), style = textStyle) } },
            textStyle = textStyle,
            placeholder = {
                Text(
                    text = placeholder,
                    color = MtColors.TextSecondary,
                    style = textStyle.copy(color = MtColors.TextSecondary),
                )
            },
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            isError = isError,
            singleLine = singleLine,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            shape = shape,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = MtColors.TextPrimary,
                unfocusedTextColor = MtColors.TextPrimary,
                disabledTextColor = MtColors.TextMuted,
                focusedContainerColor = MtColors.SurfaceCardAlt,
                unfocusedContainerColor = MtColors.SurfaceCardAlt,
                disabledContainerColor = MtColors.Muted,
                errorContainerColor = MtColors.SurfaceCardAlt,
                cursorColor = MtColors.Primary,
                focusedBorderColor = MtColors.Primary,
                unfocusedBorderColor = MtColors.Stroke,
                disabledBorderColor = MtColors.Stroke,
                errorBorderColor = MtColors.Danger,
                focusedLabelColor = MtColors.Primary,
                unfocusedLabelColor = MtColors.TextSecondary,
                errorLabelColor = MtColors.Danger,
            )
        )
        if (supportingText != null) {
            Text(
                text = supportingText,
                color = if (isError) MtColors.Danger else MtColors.TextMuted,
                style = MoneyTrackerTypography.caption,
            )
        }
    }
}

@Composable
fun MtSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
) {
    MtTextField(
        value = query,
        onValueChange = onQueryChange,
        placeholder = placeholder,
        modifier = modifier,
        enabled = enabled,
        singleLine = true,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
    )
}
