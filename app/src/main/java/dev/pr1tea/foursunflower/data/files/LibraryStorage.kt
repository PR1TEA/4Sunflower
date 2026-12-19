// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.UUID

/** 檔案超過上限。 */
class FileTooLargeException(limitBytes: Long) : IOException("file exceeds $limitBytes bytes")

/** 檔案是空的。 */
class EmptyFileException : IOException("file is empty")

/**
 * 已寫入暫存區的檔案。尚未決定最終檔名。
 */
class StagedFile internal constructor(
    val tempFile: File,
    /** SHA-256（小寫 hex）。 */
    val contentHash: String,
    val fileSize: Long,
)

/**
 * 書庫的檔案儲存。**唯一**能碰檔案系統的類別。
 *
 * 目錄結構：
 * ```
 * filesDir/library/
 * ├── <sha256>.md
 * ├── <sha256>.markdown
 * └── .tmp-<uuid>        ← 匯入中的暫存檔，啟動時會清掃
 * ```
 *
 * 設計重點：
 * - 目錄只在第一次匯入時建立（`stage` / `commit` 內才 `mkdirs`）
 * - 檔名永遠是內容雜湊，不使用使用者提供的名稱 → 不可能路徑穿越
 * - 寫入暫存檔 → 驗證 → 原子改名，失敗必定刪除暫存檔
 */
class LibraryStorage(
    private val rootDirectory: File,
    private val maxFileSizeBytes: Long = ImportRules.MAX_FILE_SIZE_BYTES,
) {

    fun directory(): File = rootDirectory

    /**
     * 由檔名組出實際路徑。只接受單純檔名，拒絕任何含路徑分隔的輸入。
     */
    fun resolve(localFileName: String): File {
        require(localFileName.isNotBlank()) { "empty file name" }
        require('/' !in localFileName && '\\' !in localFileName) { "file name must not contain separators" }
        require(localFileName != "." && localFileName != "..") { "invalid file name" }
        return File(rootDirectory, localFileName)
    }

    /**
     * 把來源串流複製到暫存檔，同時計算 SHA-256 與實際大小。
     *
     * 會關閉 [input]。失敗時暫存檔必定被刪除。
     *
     * @throws FileTooLargeException 超過上限
     * @throws EmptyFileException 檔案為空
     * @throws IOException 讀寫失敗
     */
    suspend fun stage(input: InputStream, zip: Boolean = false): StagedFile = withContext(Dispatchers.IO) {
        val limit = if (zip) ImportRules.MAX_ZIP_BYTES else maxFileSizeBytes
        ensureDirectory()
        val tempFile = File(rootDirectory, TEMP_PREFIX + UUID.randomUUID())
        val digest = MessageDigest.getInstance("SHA-256")
        var size = 0L

        try {
            tempFile.outputStream().buffered().use { output ->
                input.use { source ->
                    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                    while (true) {
                        val read = source.read(buffer)
                        if (read < 0) break
                        size += read
                        if (size > limit) throw FileTooLargeException(limit)
                        digest.update(buffer, 0, read)
                        output.write(buffer, 0, read)
                    }
                }
            }
            if (size == 0L) throw EmptyFileException()

            StagedFile(
                tempFile = tempFile,
                contentHash = digest.digest().toHexString(),
                fileSize = size,
            )
        } catch (t: Throwable) {
            tempFile.delete()
            throw t
        }
    }

    /**
     * 把暫存檔改名為 `<hash>.<extension>`。
     *
     * 若目標已存在（內容相同），直接丟棄暫存檔並回傳既有檔案。
     */
    suspend fun commit(staged: StagedFile, extension: String): File = withContext(Dispatchers.IO) {
        ensureDirectory()
        val target = resolve("${staged.contentHash}.${extension.trim().lowercase()}")

        if (target.exists()) {
            staged.tempFile.delete()
            return@withContext target
        }

        if (!staged.tempFile.renameTo(target)) {
            // 跨檔案系統或檔案系統不支援 rename 時的退路
            staged.tempFile.copyTo(target, overwrite = true)
            staged.tempFile.delete()
        }
        target
    }

    /** 以 UTF-8 讀回文件內容。 */
    suspend fun readText(localFileName: String): String = withContext(Dispatchers.IO) {
        resolve(localFileName).readText(Charsets.UTF_8)
    }

    suspend fun delete(localFileName: String): Boolean = withContext(Dispatchers.IO) {
        resolve(localFileName).delete()
    }

    /**
     * 清掃匯入中斷留下的暫存檔。應在 App 啟動時呼叫。
     *
     * @return 刪除的檔案數
     */
    suspend fun sweepTemporaryFiles(): Int = withContext(Dispatchers.IO) {
        if (!rootDirectory.isDirectory) return@withContext 0

        rootDirectory
            .listFiles { file -> file.isFile && file.name.startsWith(TEMP_PREFIX) }
            ?.count { it.delete() }
            ?: 0
    }

    private fun ensureDirectory() {
        if (!rootDirectory.isDirectory && !rootDirectory.mkdirs() && !rootDirectory.isDirectory) {
            throw IOException("cannot create library directory: ${rootDirectory.absolutePath}")
        }
    }

    companion object {
        const val DIRECTORY_NAME = "library"
        private const val TEMP_PREFIX = ".tmp-"

        /** 使用 App 私有的 `filesDir/library`。 */
        fun forContext(context: android.content.Context): LibraryStorage =
            LibraryStorage(File(context.filesDir, DIRECTORY_NAME))
    }
}

private fun ByteArray.toHexString(): String = buildString(size * 2) {
    for (byte in this@toHexString) {
        append(HEX_DIGITS[(byte.toInt() shr 4) and 0x0F])
        append(HEX_DIGITS[byte.toInt() and 0x0F])
    }
}

private const val HEX_DIGITS = "0123456789abcdef"
