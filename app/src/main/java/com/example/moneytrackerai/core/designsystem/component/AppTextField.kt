package com.example.moneytrackerai.core.designsystem.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    visualTransformation: VisualTransformation = VisualTransformation.None,
) {
    MtTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = label,
        modifier = modifier,
        label = label,
        isError = isError,
        singleLine = singleLine,
        keyboardType = keyboardType,
        visualTransformation = visualTransformation,
    )
}
