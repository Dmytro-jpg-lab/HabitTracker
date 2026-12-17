package com.example.habittracker.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.habittracker.R

/** Písmo aplikace: Inter (licence SIL OFL, viz docs/Inter-OFL.txt) – vzhledově blízké systémovému písmu Apple. */
val AppFont: FontFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

private fun style(size: Int, weight: FontWeight, line: Int, spacing: Double = 0.0) = TextStyle(
    fontFamily = AppFont,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = spacing.sp
)

// Velké tučné nadpisy a menší řádkování – styl blízký iOS
val Typography = Typography(
    displaySmall = style(34, FontWeight.Bold, 40, -0.5),
    headlineLarge = style(30, FontWeight.Bold, 36, -0.4),
    headlineMedium = style(26, FontWeight.Bold, 32, -0.3),
    headlineSmall = style(22, FontWeight.Bold, 28, -0.2),
    titleLarge = style(20, FontWeight.SemiBold, 26, -0.2),
    titleMedium = style(17, FontWeight.SemiBold, 22, -0.1),
    titleSmall = style(15, FontWeight.SemiBold, 20),
    bodyLarge = style(17, FontWeight.Normal, 22),
    bodyMedium = style(15, FontWeight.Normal, 20),
    bodySmall = style(13, FontWeight.Normal, 18),
    labelLarge = style(15, FontWeight.SemiBold, 20),
    labelMedium = style(12, FontWeight.Medium, 16),
    labelSmall = style(11, FontWeight.Medium, 14, 0.2)
)
