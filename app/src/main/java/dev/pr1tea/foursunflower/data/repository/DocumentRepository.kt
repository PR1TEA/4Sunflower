// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.data.local.toDomain
import dev.pr1tea.foursunflower.domain.model.Document
import dev.pr1tea.foursunflower.domain.model.DocumentFilter
import dev.pr1tea.foursunflower.domain.model.DocumentSort
import dev.pr1tea.foursunflower.domain.model.ReaderDocument
import dev.pr1tea.foursunflower.domain.model.sortDocuments
import dev.pr1tea.foursunflower.markdown.DefaultMarkdownParser
import dev.pr1tea.foursunflower.markdown.MarkdownParser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.io.IOException

/**
 * 書庫的讀取端：資料庫中介資料 + 書庫檔案的實際內容。
 *
 * 只做「列出」與「打開」，寫入相關的操作由 `DefaultImportRepository` 負責。
 */
class DocumentRepository(
    private val documentDao: DocumentDao,
    private val storage: LibraryStorage,
    private val parser: MarkdownParser = DefaultMarkdownParser,
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun observeDocuments(
        filter: DocumentFilter,
        sort: DocumentSort = DocumentSort.Recent,
    ): Flow<List<Document>> =
        documentDao
            .observeFiltered(
                categoryId = filter.categoryId,
                uncategorizedOnly = filter.uncategorizedOnly,
                tagId = filter.tagId,
                query = filter.query,
            )
            .map { rows -> sortDocuments(rows.map { it.toDomain() }, sort) }

    fun observeDocument(documentId: Long): Flow<Document?> =
        documentDao.observeById(documentId).map { it?.toDomain() }

    fun observeRecent(limit: Int): Flow<List<Document>> =
        documentDao.observeRecent(limit).map { rows -> rows.map { it.toDomain() } }

    fun observeDocumentCount(): Flow<Int> = documentDao.observeCount()

    /**
     * 讀取文件內容並解析成 AST，同時記錄最後開啟時間。
     *
     * @return 檔案不存在或無法讀取時回傳 null
     */
    suspend fun openDocument(documentId: Long): ReaderDocument? {
        val entity = documentDao.findById(documentId) ?: return null

        val text = try {
            storage.readText(entity.localFileName)
        } catch (e: IOException) {
            return null
        } catch (e: IllegalArgumentException) {
            return null
        }

        val blocks = parser.parse(text)
        documentDao.markOpened(documentId, clock())
        return ReaderDocument(id = entity.id, title = entity.title, blocks = blocks)
    }

    /** 刪除文件：先清資料庫與標籤關聯，再刪檔案。 */
    suspend fun deleteDocument(documentId: Long) {
        val entity = documentDao.findById(documentId) ?: return
        documentDao.deleteWithLinks(documentId)
        runCatching { storage.delete(entity.localFileName) }
    }
}
