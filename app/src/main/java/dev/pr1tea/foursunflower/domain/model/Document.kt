// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

/**
 * 書庫中的一份文件（中介資料）。
 *
 * 檔案本體的路徑不在這裡：由 `LibraryStorage` 以 [localFileName] 組合而成。
 * [category] 為 null 代表未分類。
 */
data class Document(
    val id: Long,
    val title: String,
    val originalFileName: String,
    val localFileName: String,
    val contentHash: String,
    val fileSize: Long,
    val importedAt: Long,
    val lastOpenedAt: Long?,
    val category: Category?,
    val tags: List<Tag>,
)

/**
 * 首頁的篩選條件。三者可任意組合。
 */
data class DocumentFilter(
    val categoryId: Long? = null,
    val tagId: Long? = null,
    val query: String = "",
    val uncategorizedOnly: Boolean = false,
)
