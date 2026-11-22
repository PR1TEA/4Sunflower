// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

/**
 * 分類。`documentCount` 只在列表查詢時才有意義，其餘情況為 0。
 */
data class Category(
    val id: Long,
    val name: String,
    val colorArgb: Long,
    val sortOrder: Int,
    val documentCount: Int = 0,
)

/**
 * 標籤。
 */
data class Tag(
    val id: Long,
    val name: String,
    val colorArgb: Long,
    val documentCount: Int = 0,
)
