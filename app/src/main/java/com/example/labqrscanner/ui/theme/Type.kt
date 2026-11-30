package com.example.labqrscanner.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.unit.sp

/**
 * Running text uses the "paragraph" strategy, which lets Android balance a whole
 * paragraph at once instead of greedily filling each line, plus automatic
 * hyphenation. Together they avoid the ragged edges and lonely last words that
 * the default greedy breaking produces in narrow dialogs and list rows.
 */
private val proseBreaking = TextStyle(
    lineBreak = LineBreak.Paragraph,
    hyphens = Hyphens.Auto
)

/** IDs and labels must never be hyphenated or balanced - they break at the edge only. */
val IdTextStyle = TextStyle(
    fontFamily = FontFamily.Monospace,
    fontWeight = FontWeight.Medium,
    fontSize = 17.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.4.sp,
    lineBreak = LineBreak.Simple,
    hyphens = Hyphens.None
)

private val base = Typography()

val Typography = Typography(
    displayLarge = base.displayLarge,
    displayMedium = base.displayMedium,
    displaySmall = base.displaySmall,
    headlineLarge = base.headlineLarge,
    headlineMedium = base.headlineMedium,
    headlineSmall = base.headlineSmall,
    titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold),
    titleMedium = base.titleMedium.merge(proseBreaking),
    titleSmall = base.titleSmall.merge(proseBreaking),
    bodyLarge = base.bodyLarge.merge(proseBreaking).copy(lineHeight = 26.sp),
    bodyMedium = base.bodyMedium.merge(proseBreaking).copy(lineHeight = 22.sp),
    bodySmall = base.bodySmall.merge(proseBreaking).copy(lineHeight = 18.sp),
    labelLarge = base.labelLarge,
    labelMedium = base.labelMedium,
    labelSmall = base.labelSmall
)
