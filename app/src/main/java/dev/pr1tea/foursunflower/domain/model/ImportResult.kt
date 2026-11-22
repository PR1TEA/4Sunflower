// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

/**
 * 匯入結果。
 */
sealed interface ImportResult {

    /** 成功匯入，[documentId] 是新資料列的 id。 */
    data class Imported(val documentId: Long) : ImportResult

    /** 內容已存在（SHA-256 相同），[documentId] 是既有文件。 */
    data class Duplicate(val documentId: Long) : ImportResult

    /** 被拒絕，[reason] 說明原因。 */
    data class Rejected(val reason: RejectReason) : ImportResult
}

enum class RejectReason {
    /** 不是 .md / .markdown / .mdx，也不是 Markdown MIME。 */
    UNSUPPORTED_TYPE,

    /** 檔案大小為 0。 */
    EMPTY_FILE,

    /** 超過大小上限。 */
    TOO_LARGE,

    /** 無法讀取來源（權限、IO 錯誤）。 */
    UNREADABLE,

    /** 寫入書庫失敗。 */
    STORAGE_FAILED,
}
