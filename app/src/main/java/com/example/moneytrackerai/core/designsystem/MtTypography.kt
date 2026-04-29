package com.example.moneytrackerai.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.material3.Typography
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class MoneyTrackerTextStyles(
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val heading1: TextStyle,
    val heading2: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val bodySmall: TextStyle,
    val caption: TextStyle,
    val smallCaption: TextStyle,
    val button: TextStyle,
)

private val MoneyTrackerPlatformTextStyle = PlatformTextStyle(
    includeFontPadding = true,
)

val MoneyTrackerTypography = MoneyTrackerTextStyles(
    displayLarge = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 40.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    displayMedium = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 36.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    heading1 = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    heading2 = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    titleLarge = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    titleMedium = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    bodyLarge = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Normal,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    bodyMedium = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 14.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    bodySmall = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 12.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
        color = MtColors.TextSecondary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    caption = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Light,
        color = MtColors.TextSecondary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    smallCaption = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = MtColors.TextMuted,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
    button = TextStyle(
        fontFamily = NimbusSans,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Bold,
        color = MtColors.TextPrimary,
        platformStyle = MoneyTrackerPlatformTextStyle,
    ),
)

val MoneyTrackerMaterialTypography = Typography(
    displayLarge = MoneyTrackerTypography.displayLarge,
    displayMedium = MoneyTrackerTypography.displayMedium,
    headlineLarge = MoneyTrackerTypography.heading1,
    headlineMedium = MoneyTrackerTypography.heading2,
    titleLarge = MoneyTrackerTypography.titleLarge,
    titleMedium = MoneyTrackerTypography.titleMedium,
    bodyLarge = MoneyTrackerTypography.bodyLarge,
    bodyMedium = MoneyTrackerTypography.bodyMedium,
    bodySmall = MoneyTrackerTypography.bodySmall,
    labelLarge = MoneyTrackerTypography.button,
    labelMedium = MoneyTrackerTypography.caption,
    labelSmall = MoneyTrackerTypography.smallCaption,
)

object MtTypography {
    val displayLarge = MoneyTrackerTypography.displayLarge
    val displayMedium = MoneyTrackerTypography.displayMedium
    val heading1 = MoneyTrackerTypography.heading1
    val heading2 = MoneyTrackerTypography.heading2
    val titleLarge = MoneyTrackerTypography.titleLarge
    val titleMedium = MoneyTrackerTypography.titleMedium
    val bodyLarge = MoneyTrackerTypography.bodyLarge
    val bodyMedium = MoneyTrackerTypography.bodyMedium
    val bodySmall = MoneyTrackerTypography.bodySmall
    val caption = MoneyTrackerTypography.caption
    val smallCaption = MoneyTrackerTypography.smallCaption
    val button = MoneyTrackerTypography.button

    val materialTypography = MoneyTrackerMaterialTypography
}
