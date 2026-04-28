package com.example.moneytrackerai.core.designsystem

import android.app.Activity
import android.graphics.Color
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val MtDarkColorScheme = darkColorScheme(
    primary = MtColors.Primary,
    onPrimary = MtColors.TextPrimary,
    secondary = MtColors.SecondaryAccent,
    onSecondary = MtColors.TextPrimary,
    tertiary = MtColors.AccentBlue,
    onTertiary = MtColors.TextPrimary,
    background = MtColors.Background,
    onBackground = MtColors.TextPrimary,
    surface = MtColors.SurfaceCardAlt,
    onSurface = MtColors.TextPrimary,
    surfaceVariant = MtColors.SurfaceCard,
    onSurfaceVariant = MtColors.TextSecondary,
    error = MtColors.Danger,
    onError = MtColors.TextPrimary,
    outline = MtColors.Stroke,
)

@Composable
fun MtTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = MtColors.Transparent.toArgb()
            window.navigationBarColor = MtColors.Transparent.toArgb()

            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }
    MaterialTheme(
        colorScheme = MtDarkColorScheme,
        typography = MoneyTrackerMaterialTypography,
        shapes = MtShapes.materialShapes,
        content = content,
    )
}
