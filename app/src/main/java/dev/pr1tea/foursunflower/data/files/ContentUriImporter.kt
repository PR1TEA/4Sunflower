// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.RejectReason
import dev.pr1tea.foursunflower.domain.repository.ImportRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * 把 Android 的 `content://` URI 轉成匯入管線的輸入。
 *
 * 這裡只負責「取得中介資料」與「開啟串流」，
 * 驗證、複製、去重、落地都在 [ImportRepository] 裡。
 *
 * URI 的讀取權限只在目前 Activity 的存活期間有效，所以呼叫端必須立即匯入，
 * 不能延後到 Worker 或下次啟動。
 */
class ContentUriImporter(
    context: Context,
    private val importRepository: ImportRepository,
) {

    private val appContext = context.applicationContext

    suspend fun isNoteFile(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        readMimeType(uri) == NoteFile.MIME ||
            ImportRules.extensionOf(readMetadata(uri).displayName ?: uri.lastPathSegment) == "4snote"
    }

    suspend fun import(uri: Uri): ImportResult = withContext(Dispatchers.IO) {
        val metadata = readMetadata(uri)
        val mimeType = readMimeType(uri)

        val stream = try {
            appContext.contentResolver.openInputStream(uri)
        } catch (e: SecurityException) {
            null
        } catch (e: IOException) {
            null
        } ?: return@withContext ImportResult.Rejected(RejectReason.UNREADABLE)

        importRepository.import(
            stream = stream,
            displayName = metadata.displayName,
            mimeType = mimeType,
            declaredSize = metadata.size,
        )
    }

    private fun readMimeType(uri: Uri): String? = try {
        appContext.contentResolver.getType(uri)
    } catch (e: RuntimeException) {
        null
    }

    private fun readMetadata(uri: Uri): Metadata {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        return try {
            appContext.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (!cursor.moveToFirst()) return@use null

                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                Metadata(
                    displayName = if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                        cursor.getString(nameIndex)
                    } else {
                        null
                    },
                    size = if (sizeIndex >= 0 && !cursor.isNull(sizeIndex)) {
                        cursor.getLong(sizeIndex)
                    } else {
                        null
                    },
                )
            } ?: Metadata(null, null)
        } catch (e: RuntimeException) {
            // 沒有 ContentProvider 的 URI（例如 file://）會丟例外
            Metadata(null, null)
        }
    }

    private data class Metadata(
        val displayName: String?,
        val size: Long?,
    )
}
