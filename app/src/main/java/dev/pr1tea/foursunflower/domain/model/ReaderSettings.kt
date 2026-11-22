// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

/**
 * 閱讀字級。`scale` 是相對於主題預設字級的倍率。
 */
enum class ReaderFontSize(val scale: Float) {
    Small(0.85f),
    Normal(1f),
    Large(1.15f),
    ExtraLarge(1.3f),
}

/**
 * 閱讀行距。`multiplier` 是相對於該字級預設行高的倍率。
 */
enum class ReaderLineSpacing(val multiplier: Float) {
    Compact(1f),
    Normal(1.25f),
    Relaxed(1.5f),
}
