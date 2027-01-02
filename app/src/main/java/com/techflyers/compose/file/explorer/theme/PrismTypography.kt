package com.techflyers.compose.file.explorer.theme

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight

private val DefaultTypography = Typography()

/**
 * Shared Material 3 Expressive typography scale built on the system default font
 * so all supported scripts (including RTL and CJK) keep full glyph coverage
 * without bundling a custom typeface (see ADR-0001).
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
val PrismTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = FontFamily.Default),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = FontFamily.Default),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = FontFamily.Default),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = FontFamily.Default),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = FontFamily.Default),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = FontFamily.Default),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = FontFamily.Default),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = FontFamily.Default),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = FontFamily.Default),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = FontFamily.Default),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = FontFamily.Default),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = FontFamily.Default),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = FontFamily.Default),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = FontFamily.Default),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = FontFamily.Default),
    displayLargeEmphasized = DefaultTypography.displayLargeEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    displayMediumEmphasized = DefaultTypography.displayMediumEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    displaySmallEmphasized = DefaultTypography.displaySmallEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    headlineLargeEmphasized = DefaultTypography.headlineLargeEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    headlineMediumEmphasized = DefaultTypography.headlineMediumEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    headlineSmallEmphasized = DefaultTypography.headlineSmallEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    titleLargeEmphasized = DefaultTypography.titleLargeEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    titleMediumEmphasized = DefaultTypography.titleMediumEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
    ),
    titleSmallEmphasized = DefaultTypography.titleSmallEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
    ),
    bodyLargeEmphasized = DefaultTypography.bodyLargeEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    bodyMediumEmphasized = DefaultTypography.bodyMediumEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    bodySmallEmphasized = DefaultTypography.bodySmallEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
    ),
    labelLargeEmphasized = DefaultTypography.labelLargeEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
    ),
    labelMediumEmphasized = DefaultTypography.labelMediumEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
    ),
    labelSmallEmphasized = DefaultTypography.labelSmallEmphasized.copy(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
    ),
)
