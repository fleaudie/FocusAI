package com.fleaudie.focusai.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.fleaudie.focusai.core.designsystem.R

private val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_bold, FontWeight.Bold),
)
private val Manrope = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_bold, FontWeight.Bold),
)
private fun style(
    size: Int, height: Int, weight: FontWeight, spacing: Float = 0f,
    family: FontFamily = Inter,
) = TextStyle(
    fontFamily = family, fontSize = size.sp, lineHeight = height.sp,
    fontWeight = weight, letterSpacing = spacing.sp,
)

val Typography = Typography(
    displayLarge = style(54, 64, FontWeight.Bold, -2f, Manrope),
    displayMedium = style(40, 48, FontWeight.Bold, -1.3f, Manrope),
    displaySmall = style(34, 42, FontWeight.Bold, -1f, Manrope),
    headlineLarge = style(30, 38, FontWeight.Bold, -0.9f, Manrope),
    headlineMedium = style(25, 32, FontWeight.Bold, -0.6f, Manrope),
    headlineSmall = style(22, 29, FontWeight.Bold, -0.4f, Manrope),
    titleLarge = style(19, 26, FontWeight.Bold, -0.3f, Manrope),
    titleMedium = style(15, 22, FontWeight.Bold, -0.15f),
    titleSmall = style(13, 19, FontWeight.Bold),
    bodyLarge = style(16, 24, FontWeight.Normal),
    bodyMedium = style(14, 21, FontWeight.Normal),
    bodySmall = style(12, 18, FontWeight.Normal),
    labelLarge = style(13, 19, FontWeight.Bold),
    labelMedium = style(12, 17, FontWeight.Bold),
    labelSmall = style(11, 16, FontWeight.Normal),
)
