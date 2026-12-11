package com.morozco.core.ui.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// The plan proposes Plus Jakarta Sans but that decision is still open (REDESIGN_PLAN.md §7), so the
// system font is used for now. Bundling the font later only means changing this one value.
private val GiphiertoFontFamily: FontFamily = FontFamily.Default

private fun style(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    letterSpacing: Double = 0.0,
) = TextStyle(
    fontFamily = GiphiertoFontFamily,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = letterSpacing.sp,
)

/**
 * Type scale from the mocks. Where each role is used:
 * - displaySmall: category hero title
 * - headlineLarge: large screen titles (Explore, Saved)
 * - headlineMedium: wordmark
 * - headlineSmall: detail title, empty/error state title
 * - titleLarge: top bar titles (Settings), feed titles ("Trending now")
 * - titleMedium: section headers ("Trending searches")
 * - titleSmall: button labels
 * - bodyLarge / bodyMedium / bodySmall: running text, list rows, supporting text
 * - labelLarge: chips
 * - labelMedium: navigation bar labels
 * - labelSmall: badges and overlines ("LIVE", "PG-13", "APPEARANCE")
 */
val GiphiertoTypography =
    Typography(
        displaySmall = style(size = 36, lineHeight = 44, weight = FontWeight.ExtraBold, letterSpacing = -0.8),
        headlineLarge = style(size = 32, lineHeight = 40, weight = FontWeight.ExtraBold, letterSpacing = -0.5),
        headlineMedium = style(size = 28, lineHeight = 36, weight = FontWeight.ExtraBold, letterSpacing = -0.8),
        headlineSmall = style(size = 22, lineHeight = 28, weight = FontWeight.ExtraBold, letterSpacing = -0.4),
        titleLarge = style(size = 22, lineHeight = 28, weight = FontWeight.Bold, letterSpacing = -0.3),
        titleMedium = style(size = 16, lineHeight = 24, weight = FontWeight.Bold),
        titleSmall = style(size = 15, lineHeight = 20, weight = FontWeight.Bold),
        bodyLarge = style(size = 16, lineHeight = 24, weight = FontWeight.Normal),
        bodyMedium = style(size = 14, lineHeight = 20, weight = FontWeight.Normal),
        bodySmall = style(size = 12, lineHeight = 16, weight = FontWeight.Normal),
        labelLarge = style(size = 13, lineHeight = 18, weight = FontWeight.SemiBold),
        labelMedium = style(size = 12, lineHeight = 16, weight = FontWeight.SemiBold),
        labelSmall = style(size = 11, lineHeight = 16, weight = FontWeight.ExtraBold, letterSpacing = 1.0),
    )
