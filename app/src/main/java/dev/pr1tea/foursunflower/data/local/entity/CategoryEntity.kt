// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 分類。分類是邏輯資料，不對應磁碟上的資料夾。
 *
 * 名稱唯一，避免使用者建立兩個同名分類後無法分辨。
 */
@Entity(
    tableName = "categories",
    indices = [Index(value = ["name"], unique = true)],
)
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    /** ARGB 色值，例如 0xFF8A6A3B。 */
    val color: Long,
    val sortOrder: Int = 0,
)
