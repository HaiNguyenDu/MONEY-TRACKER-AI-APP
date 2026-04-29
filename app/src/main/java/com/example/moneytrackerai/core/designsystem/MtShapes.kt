package com.example.moneytrackerai.core.designsystem

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

object MtShapes {
    val small = RoundedCornerShape(8.dp)
    val medium = RoundedCornerShape(12.dp)
    val large = RoundedCornerShape(16.dp)
    val xLarge = RoundedCornerShape(24.dp)
    val card = RoundedCornerShape(24.dp)
    val transactionRow = RoundedCornerShape(20.dp)
    val pill: Shape = CircleShape

    val materialShapes = Shapes(
        extraSmall = small,
        small = small,
        medium = medium,
        large = large,
        extraLarge = xLarge,
    )
}
