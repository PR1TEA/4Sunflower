// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 文件。檔案本體存在 `filesDir/library/`，這裡只存中介資料。
 *
 * - [localFileName] 只存檔名（例如 `3f9a….md`），不存絕對路徑：
 *   `filesDir` 的絕對路徑在備份還原或換機後會改變，存相對檔名才耐用。
 * - [contentHash] 是內容的 SHA-256，唯一索引同時作為去重機制。
 * - [categoryId] 為 null 代表「未分類」。刪除分類時由外鍵設回 null。
 */
@Entity(
    tableName = "documents",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL,
        ),
    ],
    indices = [
        Index(value = ["contentHash"], unique = true),
        Index(value = ["categoryId"]),
        Index(value = ["lastOpenedAt"]),
    ],
)
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    /** 匯入時看到的原始檔名，僅用於顯示。 */
    val originalFileName: String,
    /** 書庫內的檔名（雜湊 + 副檔名）。 */
    val localFileName: String,
    /** SHA-256（小寫 hex）。 */
    val contentHash: String,
    val fileSize: Long,
    /** 匯入時間（epoch millis）。 */
    val importedAt: Long,
    /** 最後開啟時間（epoch millis）；null 表示從未開啟。 */
    val lastOpenedAt: Long? = null,
    val categoryId: Long? = null,
)
