// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.backup

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** 備份／還原的結果。 */
sealed interface BackupResult {
    data object Success : BackupResult
    data class Failure(val reason: FailureReason) : BackupResult
}

enum class FailureReason {
    /** 讀寫失敗。 */
    IO,

    /** 不是有效的備份檔。 */
    INVALID_ARCHIVE,

    /** 備份檔格式或資料庫版本不相容。 */
    UNSUPPORTED_VERSION,
}

/**
 * 書庫備份：把資料庫與所有文件副本打包成一個 zip，或從 zip 還原。
 *
 * 備份內容：
 * ```
 * manifest.json          格式版本、資料庫版本、匯出時間、文件數
 * foursunflower.db       Room 資料庫（匯出前會先 checkpoint WAL）
 * library/<檔名>         每份文件的副本
 * ```
 *
 * 還原採「整批取代」：先驗證、再把檔案搬進去，最後才替換資料庫。
 * 資料庫在替換前必須關閉，因此呼叫端要在成功後重建 AppGraph 並重新建立 Activity。
 */
class LibraryBackupManager(
    context: Context,
    private val database: AppDatabase,
    private val databaseFile: File,
    private val storage: LibraryStorage,
) {

    private val appContext = context.applicationContext

    // ---------------------------------------------------------------- export

    suspend fun export(output: OutputStream): BackupResult = withContext(Dispatchers.IO) {
        try {
            // 把 WAL 內容併回主檔，否則備份到的資料庫會缺少最近的寫入
            database.openHelper.writableDatabase
                .query("PRAGMA wal_checkpoint(TRUNCATE)")
                .use { it.moveToFirst() }

            val fileNames = database.documentDao().allLocalFileNames()

            ZipOutputStream(output.buffered()).use { zip ->
                zip.putNextEntry(ZipEntry(MANIFEST_ENTRY))
                zip.write(manifestJson(fileNames.size).toByteArray(Charsets.UTF_8))
                zip.closeEntry()

                zip.putNextEntry(ZipEntry(DATABASE_ENTRY))
                databaseFile.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()

                fileNames.forEach { fileName ->
                    val file = runCatching { storage.resolve(fileName) }.getOrNull()
                    if (file != null && file.isFile) {
                        zip.putNextEntry(ZipEntry(LIBRARY_PREFIX + fileName))
                        file.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }
            BackupResult.Success
        } catch (e: Exception) {
            BackupResult.Failure(FailureReason.IO)
        }
    }

    // --------------------------------------------------------------- restore

    suspend fun restore(input: InputStream): BackupResult = withContext(Dispatchers.IO) {
        val stagingDir = File(appContext.cacheDir, "restore-${System.nanoTime()}")
        try {
            if (!extractSafely(input, stagingDir)) {
                return@withContext BackupResult.Failure(FailureReason.INVALID_ARCHIVE)
            }

            val manifest = readManifest(stagingDir)
                ?: return@withContext BackupResult.Failure(FailureReason.INVALID_ARCHIVE)

            if (manifest.optInt(KEY_FORMAT, -1) != FORMAT_VERSION ||
                manifest.optInt(KEY_DB_VERSION, -1) != AppDatabase.VERSION
            ) {
                return@withContext BackupResult.Failure(FailureReason.UNSUPPORTED_VERSION)
            }

            val backedUpDatabase = File(stagingDir, DATABASE_ENTRY)
            if (!backedUpDatabase.isFile || !isCompatibleDatabase(backedUpDatabase)) {
                return@withContext BackupResult.Failure(FailureReason.UNSUPPORTED_VERSION)
            }

            // 先把文件副本搬進書庫（舊的檔案留著，不會造成資料遺失）
            val libraryDir = storage.directory()
            if (!libraryDir.exists() && !libraryDir.mkdirs()) {
                return@withContext BackupResult.Failure(FailureReason.IO)
            }
            File(stagingDir, LIBRARY_DIRECTORY).listFiles()?.forEach { file ->
                if (file.isFile) file.copyTo(File(libraryDir, file.name), overwrite = true)
            }

            // 資料庫最後替換：先關閉連線，再以 rename 原子換檔
            database.close()
            val stagingDatabase = File(databaseFile.parentFile, "${databaseFile.name}.restore")
            backedUpDatabase.copyTo(stagingDatabase, overwrite = true)
            if (!stagingDatabase.renameTo(databaseFile)) {
                stagingDatabase.delete()
                return@withContext BackupResult.Failure(FailureReason.IO)
            }
            File("${databaseFile.path}-wal").delete()
            File("${databaseFile.path}-shm").delete()

            BackupResult.Success
        } catch (e: Exception) {
            BackupResult.Failure(FailureReason.IO)
        } finally {
            stagingDir.deleteRecursively()
        }
    }

    // --------------------------------------------------------------- helpers

    private fun manifestJson(documentCount: Int): String = JSONObject().apply {
        put(KEY_FORMAT, FORMAT_VERSION)
        put(KEY_DB_VERSION, AppDatabase.VERSION)
        put(KEY_EXPORTED_AT, System.currentTimeMillis())
        put(KEY_DOCUMENT_COUNT, documentCount)
    }.toString()

    private fun manifestFile(dir: File): File = File(dir, MANIFEST_ENTRY)

    private fun readManifest(dir: File): JSONObject? = runCatching {
        JSONObject(manifestFile(dir).readText(Charsets.UTF_8))
    }.getOrNull()

    /**
     * 解壓到暫存目錄，只接受備份格式中定義的路徑。
     *
     * 額外檢查：拒絕 `..` 路徑穿越、限制項目數與總大小，避免惡意壓縮檔。
     */
    private fun extractSafely(input: InputStream, targetDir: File): Boolean {
        if (!targetDir.mkdirs()) return false

        var totalBytes = 0L
        var entries = 0

        ZipInputStream(input.buffered()).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                entries++
                if (entries > MAX_ENTRIES) return false

                val name = entry.name
                if (!isAllowedEntry(name)) continue

                val output = File(targetDir, name)
                val canonical = output.canonicalFile
                if (!canonical.path.startsWith(targetDir.canonicalPath + File.separator)) {
                    return false
                }
                canonical.parentFile?.mkdirs()

                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                canonical.outputStream().use { out ->
                    while (true) {
                        val read = zip.read(buffer)
                        if (read < 0) break
                        totalBytes += read
                        if (totalBytes > MAX_TOTAL_BYTES) return false
                        out.write(buffer, 0, read)
                    }
                }
                zip.closeEntry()
            }
        }
        return manifestFile(targetDir).isFile && File(targetDir, DATABASE_ENTRY).isFile
    }

    private fun isAllowedEntry(name: String): Boolean = when {
        name == MANIFEST_ENTRY || name == DATABASE_ENTRY -> true
        name.startsWith(LIBRARY_PREFIX) -> {
            val fileName = name.removePrefix(LIBRARY_PREFIX)
            fileName.isNotEmpty() && '/' !in fileName && '\\' !in fileName &&
                fileName != "." && fileName != ".."
        }

        else -> false
    }

    /** 確認備份內的資料庫是同一版 schema。 */
    private fun isCompatibleDatabase(file: File): Boolean = runCatching {
        SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY).use { db ->
            db.version == AppDatabase.VERSION
        }
    }.getOrDefault(false)

    private companion object {
        const val MANIFEST_ENTRY = "manifest.json"
        const val DATABASE_ENTRY = "foursunflower.db"
        const val LIBRARY_PREFIX = "library/"
        const val LIBRARY_DIRECTORY = "library"

        const val KEY_FORMAT = "format"
        const val KEY_DB_VERSION = "dbVersion"
        const val KEY_EXPORTED_AT = "exportedAt"
        const val KEY_DOCUMENT_COUNT = "documentCount"

        const val FORMAT_VERSION = 1
        const val MAX_ENTRIES = 10_000
        const val MAX_TOTAL_BYTES = 512L * 1024 * 1024
    }
}
