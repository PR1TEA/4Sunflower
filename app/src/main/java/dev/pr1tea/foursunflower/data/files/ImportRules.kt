// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import dev.pr1tea.foursunflower.domain.model.RejectReason

/**
 * 匯入規則：全部是純函式，可在 JVM 上測試。
 *
 * 這裡只做「要不要接受」與「檔名怎麼呈現」的判斷；
 * 實際寫入磁碟的路徑永遠是雜湊檔名，不會用到使用者提供的名稱。
 */
object ImportRules {

    /** 單一檔案大小上限：10 MB。 */
    const val MAX_FILE_SIZE_BYTES: Long = 10L * 1024 * 1024
    const val MAX_ZIP_BYTES: Long = 64L * 1024 * 1024

    /** 檔名長度上限，避免資料庫塞入異常長的字串。 */
    const val MAX_FILE_NAME_LENGTH: Int = 255

    /** 允許的副檔名（小寫比對）。 */
    val MARKDOWN_EXTENSIONS = setOf("md", "markdown", "mdx")
    val ALLOWED_EXTENSIONS = MARKDOWN_EXTENSIONS + "zip"

    private val ZIP_MIME_TYPES = setOf("application/zip", "application/x-zip-compressed")
    private val MARKDOWN_MIME_TYPES: Set<String> = setOf("text/markdown", "text/x-markdown")

    fun isZip(fileName: String?, mimeType: String?): Boolean = when (extensionOf(fileName)) {
        "zip" -> true
        null -> mimeType?.trim()?.lowercase() in ZIP_MIME_TYPES
        else -> false
    }

    /**
     * 取出小寫副檔名；沒有把握時回傳 null。
     *
     * 只接受英數字組成的短副檔名，避免把奇怪的字串當成型別判斷依據。
     */
    fun extensionOf(fileName: String?): String? {
        val name = fileName?.trim().orEmpty()
        val dot = name.lastIndexOf('.')
        if (dot < 0 || dot == name.length - 1) return null
        val extension = name.substring(dot + 1).lowercase()
        return extension.takeIf { it.length in 1..10 && it.all(Char::isLetterOrDigit) }
    }

    fun normalizedExtension(fileName: String?): String? =
        extensionOf(fileName)?.takeIf { it in ALLOWED_EXTENSIONS }

    /**
     * 判斷來源是否可匯入；回傳 null 表示可以。
     *
     * 規則：
     * - 有副檔名時以副檔名為準（`notes.txt` 一律拒絕，即使 MIME 說是 markdown）
     * - 沒有副檔名時，只接受 Markdown 或 ZIP 的 MIME
     * - `text/plain` 本身不足以判定，必須有 `.md` 之類的副檔名
     */
    fun rejectReason(
        fileName: String?,
        mimeType: String?,
        declaredSize: Long?,
    ): RejectReason? {
        val zip = isZip(fileName, mimeType)
        val limit = if (zip) MAX_ZIP_BYTES else MAX_FILE_SIZE_BYTES
        if (declaredSize != null && declaredSize > limit) {
            return RejectReason.TOO_LARGE
        }

        val extension = extensionOf(fileName)
        if (extension != null) {
            return if (extension in ALLOWED_EXTENSIONS) null else RejectReason.UNSUPPORTED_TYPE
        }

        val mime = mimeType?.trim()?.lowercase()
        val looksLikeMarkdown = mime != null && mime in MARKDOWN_MIME_TYPES
        return if (zip || looksLikeMarkdown) null else RejectReason.UNSUPPORTED_TYPE
    }

    /**
     * 淨化「顯示用」檔名。
     *
     * 只保留最後一段、移除控制字元、限制長度；不會改變副檔名。
     * 注意：這個名稱**永遠不會**被當成磁碟路徑。
     */
    fun sanitizeDisplayName(raw: String?): String? {
        if (raw.isNullOrBlank()) return null

        val name = raw
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .filterNot { it.code < 0x20 || it.code == 0x7F }
            .trim()

        if (name.isEmpty() || name == "." || name == "..") return null

        return name.take(MAX_FILE_NAME_LENGTH).trim().ifEmpty { null }
    }

    /** 從檔名取標題：去掉最後一個副檔名。 */
    fun titleFromFileName(fileName: String?): String? {
        val sanitized = sanitizeDisplayName(fileName) ?: return null
        return sanitized.substringBeforeLast('.').trim().ifEmpty { null }
    }
}
