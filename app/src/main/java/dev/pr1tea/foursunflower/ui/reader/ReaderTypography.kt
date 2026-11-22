// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.isSpecified

/**
 * 依使用者的字級與行距設定，產生閱讀畫面專用的 [Typography]。
 *
 * 只縮放閱讀內容：AppBar、設定頁等介面維持原本大小。
 * 未指定 lineHeight 的樣式保持原狀，避免 [androidx.compose.ui.unit.TextUnit.Unspecified] 參與運算。
 */
fun Typography.scaledFor(fontScale: Float, lineHeightMultiplier: Float): Typography = Typography(
    displayLarge = displayLarge.scaled(fontScale, lineHeightMultiplier),
    displayMedium = displayMedium.scaled(fontScale, lineHeightMultiplier),
    displaySmall = displaySmall.scaled(fontScale, lineHeightMultiplier),
    headlineLarge = headlineLarge.scaled(fontScale, lineHeightMultiplier),
    headlineMedium = headlineMedium.scaled(fontScale, lineHeightMultiplier),
    headlineSmall = headlineSmall.scaled(fontScale, lineHeightMultiplier),
    titleLarge = titleLarge.scaled(fontScale, lineHeightMultiplier),
    titleMedium = titleMedium.scaled(fontScale, lineHeightMultiplier),
    titleSmall = titleSmall.scaled(fontScale, lineHeightMultiplier),
    bodyLarge = bodyLarge.scaled(fontScale, lineHeightMultiplier),
    bodyMedium = bodyMedium.scaled(fontScale, lineHeightMultiplier),
    bodySmall = bodySmall.scaled(fontScale, lineHeightMultiplier),
    labelLarge = labelLarge.scaled(fontScale, lineHeightMultiplier),
    labelMedium = labelMedium.scaled(fontScale, lineHeightMultiplier),
    labelSmall = labelSmall.scaled(fontScale, lineHeightMultiplier),
)

private fun TextStyle.scaled(fontScale: Float, lineHeightMultiplier: Float): TextStyle = copy(
    fontSize = if (fontSize.isSpecified) fontSize * fontScale else fontSize,
    lineHeight = if (lineHeight.isSpecified) {
        lineHeight * fontScale * lineHeightMultiplier
    } else {
        lineHeight
    },
)
