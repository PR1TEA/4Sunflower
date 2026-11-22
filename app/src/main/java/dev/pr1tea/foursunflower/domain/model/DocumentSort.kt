// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

import java.text.Collator

/**
 * 書庫列表的排序方式。
 */
enum class DocumentSort {
    /** 最近閱讀優先，沒讀過的依匯入時間。 */
    Recent,

    /** 最近匯入優先。 */
    Imported,

    /** 依標題排序（使用 Collator，中文也能正確比較）。 */
    Title,
}

/**
 * 依 [sort] 排序文件清單。
 *
 * 排序放在 Repository 而不是 SQL，是因為清單規模小（書庫）、
 * 而且可以純粹用 JVM 測試；`Recent` 直接沿用資料庫查詢的順序。
 */
fun sortDocuments(
    documents: List<Document>,
    sort: DocumentSort,
    collator: Collator = Collator.getInstance(),
): List<Document> = when (sort) {
    DocumentSort.Recent -> documents
    DocumentSort.Imported -> documents.sortedByDescending { it.importedAt }
    DocumentSort.Title -> documents.sortedWith(compareBy(collator) { it.title })
}
