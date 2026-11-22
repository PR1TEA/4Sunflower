// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import android.os.Bundle

/** onSaveInstanceState 中記錄「由外部開啟的文件 id」的 key。 */
internal const val STATE_INCOMING_DOCUMENT_ID = "incoming_document_id"

/** 代表「沒有外部文件」的哨兵值。 */
internal const val NO_DOCUMENT_ID = -1L

/**
 * 從 savedInstanceState 取回外部開啟的文件 id。
 *
 * 注意：`Bundle.getLong(key)` 在 key 不存在時會回傳 0，而不是 null，
 * 因此一定要帶入預設值，再用哨兵值過濾。否則 Activity 每次重建
 * （切換語言、旋轉螢幕、系統回收）都會誤以為要開啟 id = 0 的文件，
 * 導致「無法開啟這份文件」的錯誤畫面。
 */
internal fun readIncomingDocumentId(state: Bundle?): Long? =
    state?.getLong(STATE_INCOMING_DOCUMENT_ID, NO_DOCUMENT_ID)
        ?.takeIf { it != NO_DOCUMENT_ID }

/** 寫入外部開啟的文件 id；沒有文件時不寫入。 */
internal fun Bundle.putIncomingDocumentId(documentId: Long?) {
    if (documentId != null) {
        putLong(STATE_INCOMING_DOCUMENT_ID, documentId)
    }
}
