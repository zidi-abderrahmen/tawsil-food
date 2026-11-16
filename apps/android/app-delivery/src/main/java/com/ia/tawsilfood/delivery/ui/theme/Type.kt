@file:OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)

package com.ia.tawsilfood.delivery.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ia.tawsilfood.delivery.R

// Inter variable font (bundled, OFL license). Each entry instantiates the
// variable `wght` axis, mirroring the Web's Inter usage (750-weight headings).
val InterFontFamily = FontFamily(
    Font(
        R.font.inter,
        FontWeight.Normal,
        variationSettings = FontVariation.Settings(FontVariation.weight(400)),
    ),
    Font(
        R.font.inter,
        FontWeight.Medium,
        variationSettings = FontVariation.Settings(FontVariation.weight(500)),
    ),
    Font(
        R.font.inter,
        FontWeight.SemiBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(600)),
    ),
    Font(
        R.font.inter,
        FontWeight.Bold,
        variationSettings = FontVariation.Settings(FontVariation.weight(700)),
    ),
    Font(
        R.font.inter,
        FontWeight(750),
        variationSettings = FontVariation.Settings(FontVariation.weight(750)),
    ),
    Font(
        R.font.inter,
        FontWeight.ExtraBold,
        variationSettings = FontVariation.Settings(FontVariation.weight(800)),
    ),
)

// Mirrors the Web type scale: tight-tracked 750-weight headings, 15px body,
// 700-weight labels and buttons.
private fun style(
    fontSize: androidx.compose.ui.unit.TextUnit,
    fontWeight: FontWeight,
    letterSpacing: androidx.compose.ui.unit.TextUnit,
    lineHeight: androidx.compose.ui.unit.TextUnit,
) = TextStyle(
    fontSize = fontSize,
    fontWeight = fontWeight,
    letterSpacing = letterSpacing,
    lineHeight = lineHeight,
    fontFamily = InterFontFamily,
)

val TawsilTypography = Typography(
    displayLarge = style(44.sp, FontWeight(750), (-1.6).sp, 48.sp),
    displayMedium = style(36.sp, FontWeight(750), (-1.3).sp, 42.sp),
    displaySmall = style(30.sp, FontWeight(750), (-1.1).sp, 36.sp),
    headlineLarge = style(32.sp, FontWeight(750), (-1.2).sp, 38.sp),
    headlineMedium = style(28.sp, FontWeight(750), (-1.0).sp, 34.sp),
    headlineSmall = style(24.sp, FontWeight(750), (-0.8).sp, 30.sp),
    titleLarge = style(20.sp, FontWeight(700), (-0.4).sp, 26.sp),
    titleMedium = style(16.sp, FontWeight(600), 0.1.sp, 22.sp),
    titleSmall = style(14.sp, FontWeight(600), 0.1.sp, 20.sp),
    bodyLarge = style(16.sp, FontWeight(400), 0.15.sp, 24.sp),
    bodyMedium = style(15.sp, FontWeight(400), 0.1.sp, 22.sp),
    bodySmall = style(13.sp, FontWeight(400), 0.1.sp, 18.sp),
    labelLarge = style(14.sp, FontWeight(700), 0.1.sp, 20.sp),
    labelMedium = style(12.sp, FontWeight(600), 0.2.sp, 16.sp),
    labelSmall = style(11.sp, FontWeight(800), 1.2.sp, 14.sp),
)
