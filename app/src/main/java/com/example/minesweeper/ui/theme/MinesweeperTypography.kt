package com.example.minesweeper.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.example.minesweeper.R

private val productSans = FontFamily(Font(R.font.product_sans_medium, weight = FontWeight.Medium))

internal val MinesweeperTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = productSans),
        displayMedium = displayMedium.copy(fontFamily = productSans),
        displaySmall = displaySmall.copy(fontFamily = productSans),
        headlineLarge = headlineLarge.copy(fontFamily = productSans),
        headlineMedium = headlineMedium.copy(fontFamily = productSans),
        headlineSmall = headlineSmall.copy(fontFamily = productSans),
        titleLarge = titleLarge.copy(fontFamily = productSans),
        titleMedium = titleMedium.copy(fontFamily = productSans),
        titleSmall = titleSmall.copy(fontFamily = productSans),
        bodyLarge = bodyLarge.copy(fontFamily = productSans),
        bodyMedium = bodyMedium.copy(fontFamily = productSans),
        bodySmall = bodySmall.copy(fontFamily = productSans),
        labelLarge = labelLarge.copy(fontFamily = productSans),
        labelMedium = labelMedium.copy(fontFamily = productSans),
        labelSmall = labelSmall.copy(fontFamily = productSans)
    )
}
