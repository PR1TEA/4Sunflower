// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.repository

import dev.pr1tea.foursunflower.domain.model.ImportResult
import java.io.InputStream

/**
 * 匯入管線的介面。
 *
 * 刻意只接受 InputStream 與中介資料，不涉及 `Uri` / `ContentResolver`，
 * 因此整個管線可以在 JVM 上測試。Android 的 URI 解析由 `ContentUriImporter` 負責。
 *
 * 實作必須負責關閉傳入的 [stream]。
 */
interface ImportRepository {

    suspend fun import(
        stream: InputStream,
        displayName: String?,
        mimeType: String?,
        declaredSize: Long? = null,
    ): ImportResult
}
