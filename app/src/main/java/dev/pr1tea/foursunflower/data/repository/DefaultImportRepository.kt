// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import dev.pr1tea.foursunflower.data.files.EmptyFileException
import dev.pr1tea.foursunflower.data.files.FileTooLargeException
import dev.pr1tea.foursunflower.data.files.ImportRules
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.RejectReason
import dev.pr1tea.foursunflower.domain.repository.ImportRepository
import dev.pr1tea.foursunflower.markdown.DefaultMarkdownParser
import dev.pr1tea.foursunflower.markdown.MarkdownParser
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.plainText
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.io.IOException
import java.io.InputStream

/**
 * 匯入管線的實作。
 *
 * 流程：
 * 1. 以 [ImportRules] 驗證副檔名 / MIME / 大小
 * 2. 串流複製到暫存檔並計算 SHA-256（[LibraryStorage.stage]）
 * 3. 以 contentHash 去重，命中就丟棄暫存檔
 * 4. 原子改名為 `<hash>.<ext>`（[LibraryStorage.commit]）
 * 5. 從檔案內容取第一個標題，否則用檔名，再否則用 [fallbackTitle]
 * 6. 寫入資料庫；失敗則刪除剛落地的檔案
 *
 * 整個過程以 [mutex] 序列化，避免兩個來源同時匯入同一份內容。
 */
class DefaultImportRepository(
    private val storage: LibraryStorage,
    private val documentDao: DocumentDao,
    private val fallbackTitle: String,
    private val parser: MarkdownParser = DefaultMarkdownParser,
    private val clock: () -> Long = System::currentTimeMillis,
) : ImportRepository {

    private val mutex = Mutex()

    override suspend fun import(
        stream: InputStream,
        displayName: String?,
        mimeType: String?,
        declaredSize: Long?,
    ): ImportResult = mutex.withLock {
        rejectBeforeStaging(displayName, mimeType, declaredSize)
            ?: runPipeline(stream, displayName)
    }

    private fun rejectBeforeStaging(
        displayName: String?,
        mimeType: String?,
        declaredSize: Long?,
    ): ImportResult.Rejected? = ImportRules
        .rejectReason(displayName, mimeType, declaredSize)
        ?.let(ImportResult::Rejected)

    private suspend fun runPipeline(stream: InputStream, displayName: String?): ImportResult {
        val staged = try {
            storage.stage(stream)
        } catch (e: FileTooLargeException) {
            return ImportResult.Rejected(RejectReason.TOO_LARGE)
        } catch (e: EmptyFileException) {
            return ImportResult.Rejected(RejectReason.EMPTY_FILE)
        } catch (e: IOException) {
            return ImportResult.Rejected(RejectReason.UNREADABLE)
        }

        documentDao.findByHash(staged.contentHash)?.let { existing ->
            staged.tempFile.delete()
            return ImportResult.Duplicate(existing.id)
        }

        val extension = ImportRules.normalizedExtension(displayName) ?: DEFAULT_EXTENSION
        val storedFile = try {
            storage.commit(staged, extension)
        } catch (e: IOException) {
            staged.tempFile.delete()
            return ImportResult.Rejected(RejectReason.STORAGE_FAILED)
        }

        val entity = DocumentEntity(
            title = resolveTitle(storedFile.name, displayName),
            originalFileName = ImportRules.sanitizeDisplayName(displayName).orEmpty(),
            localFileName = storedFile.name,
            contentHash = staged.contentHash,
            fileSize = staged.fileSize,
            importedAt = clock(),
            lastOpenedAt = null,
            categoryId = null,
        )

        return try {
            ImportResult.Imported(documentDao.insert(entity))
        } catch (e: Exception) {
            // 寫入資料庫失敗：把剛落地的檔案刪掉，避免留下孤兒檔
            storedFile.delete()
            // 若其實是併發造成的唯一索引衝突，視為重複而非失敗
            documentDao.findByHash(staged.contentHash)
                ?.let { existing -> ImportResult.Duplicate(existing.id) }
                ?: ImportResult.Rejected(RejectReason.STORAGE_FAILED)
        }
    }

    /**
     * 標題優先序：文件內第一個 `#` 標題 → 原始檔名 → 預設文字。
     */
    private suspend fun resolveTitle(localFileName: String, displayName: String?): String {
        val heading = runCatching {
            parser.parse(storage.readText(localFileName))
                .filterIsInstance<Block.Heading>()
                .firstOrNull()
                ?.inlines
                ?.plainText()
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
        }.getOrNull()

        return heading ?: ImportRules.titleFromFileName(displayName) ?: fallbackTitle
    }

    private companion object {
        const val DEFAULT_EXTENSION = "md"
    }
}
