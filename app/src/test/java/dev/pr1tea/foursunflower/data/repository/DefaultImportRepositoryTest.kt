// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import dev.pr1tea.foursunflower.data.files.ImportRules
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.local.relation.DocumentWithTags
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.RejectReason
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class DefaultImportRepositoryTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private lateinit var storage: LibraryStorage
    private lateinit var dao: FakeDocumentDao
    private lateinit var repository: DefaultImportRepository

    private fun archive(vararg entries: Pair<String, String>): ByteArray {
        val data = ByteArrayOutputStream()
        ZipOutputStream(data).use { zip ->
            for ((name, body) in entries) {
                zip.putNextEntry(ZipEntry(name))
                zip.write(body.toByteArray())
            }
        }
        return data.toByteArray()
    }

    @Test
    fun articleWithoutMetadataUsesHeadingAndKeepsOriginalBytes() = runBlocking {
        setUp()
        val bytes = archive("readme.MD" to "# 文档\n\n![图片](./images/图片.jpg)", "images/图片.jpg" to "image")
        val result = repository.import(bytes.inputStream(), null, "application/zip") as ImportResult.Imported
        val row = dao.documents.single()
        assertEquals("文档", row.title)
        val file = storage.resolve(row.localFileName)
        assertTrue(bytes.contentEquals(file.readBytes()))
        val documents = DocumentRepository(dao, storage)
        assertEquals(file, documents.openDocument(result.documentId)?.imageArchive)
        documents.deleteDocument(result.documentId)
        assertFalse(file.exists())
    }

    @Test
    fun invalidArticlesLeaveNoRowsOrFiles() = runBlocking {
        setUp()
        val body = "text.md" to "# Note"
        for (bytes in listOf(
            "not a zip".toByteArray(), archive("a.jpg" to "no article"),
            archive(body, "other.mdx" to "ambiguous"), archive(body, "../escape.jpg" to "bad"),
            archive(body, "/absolute.png" to "bad"), archive(body, "manifest.json" to "{}"),
            archive(body, "foursunflower.db" to "bad"), archive("empty.md" to "  "),
            archive(body, "metadata.json" to "x".repeat(65_537)),
        )) {
            assertEquals(ImportResult.Rejected(RejectReason.INVALID_ARTICLE), repository.import(bytes.inputStream(), "a.zip", null))
        }
        assertTrue(dao.documents.isEmpty())
        assertTrue(storage.directory().listFiles().orEmpty().isEmpty())
    }

    private fun setUp(maxBytes: Long = ImportRules.MAX_FILE_SIZE_BYTES) {
        storage = LibraryStorage(File(temporaryFolder.root, LibraryStorage.DIRECTORY_NAME), maxBytes)
        dao = FakeDocumentDao()
        repository = DefaultImportRepository(
            storage = storage,
            documentDao = dao,
            fallbackTitle = "未命名文件",
            clock = { 1_000L },
        )
    }

    private fun import(
        content: String,
        displayName: String?,
        mimeType: String? = null,
        declaredSize: Long? = null,
    ): ImportResult = runBlocking {
        repository.import(
            stream = ByteArrayInputStream(content.toByteArray(Charsets.UTF_8)),
            displayName = displayName,
            mimeType = mimeType,
            declaredSize = declaredSize,
        )
    }

    @Test
    fun `匯入會落地檔案並寫入資料列`() {
        setUp()
        val content = "# 我的標題\n\n段落內容。"

        val result = import(content, "筆記.md", "text/markdown")

        assertTrue(result is ImportResult.Imported)
        val row = dao.documents.single()
        assertEquals("我的標題", row.title)
        assertEquals("筆記.md", row.originalFileName)
        assertEquals(1_000L, row.importedAt)
        assertEquals(64, row.contentHash.length)
        assertTrue(row.localFileName.endsWith(".md"))
        assertEquals(content, runBlocking { storage.readText(row.localFileName) })
    }

    @Test
    fun `相同內容第二次匯入視為重複且不新增資料列`() {
        setUp()
        val first = import("# 標題\n\n內容", "a.md") as ImportResult.Imported
        val second = import("# 標題\n\n內容", "b.md")

        assertTrue(second is ImportResult.Duplicate)
        assertEquals(first.documentId, (second as ImportResult.Duplicate).documentId)
        assertEquals(1, dao.documents.size)
        assertEquals("同內容只留一份檔案", 1, storage.directory().listFiles()?.count { it.isFile })
    }

    @Test
    fun `非 Markdown 副檔名會被拒絕且不建立目錄`() {
        setUp()

        val result = import("plain text", "note.txt", "text/plain")

        assertTrue(result is ImportResult.Rejected)
        assertEquals(RejectReason.UNSUPPORTED_TYPE, (result as ImportResult.Rejected).reason)
        assertFalse("驗證失敗時不應建立 library 目錄", storage.directory().exists())
    }

    @Test
    fun `空檔案會被拒絕`() {
        setUp()

        val result = import("", "empty.md")

        assertEquals(RejectReason.EMPTY_FILE, (result as ImportResult.Rejected).reason)
        assertEquals(0, dao.documents.size)
    }

    @Test
    fun `超過大小上限會被拒絕`() {
        setUp(maxBytes = 16)

        val result = import("x".repeat(32), "big.md")

        assertEquals(RejectReason.TOO_LARGE, (result as ImportResult.Rejected).reason)
        assertEquals(0, dao.documents.size)
        assertTrue("暫存檔需被清理", storage.directory().listFiles().isNullOrEmpty())
    }

    @Test
    fun `沒有標題時改用檔名`() {
        setUp()

        val result = import("只有內文，沒有標題。", "我的筆記.md")

        assertTrue(result is ImportResult.Imported)
        assertEquals("我的筆記", dao.documents.single().title)
    }

    @Test
    fun `沒有標題也沒有檔名時使用預設標題`() {
        setUp()

        val result = import("只有內文。", displayName = null, mimeType = "text/markdown")

        assertTrue(result is ImportResult.Imported)
        assertEquals("未命名文件", dao.documents.single().title)
        assertEquals("", dao.documents.single().originalFileName)
    }

    @Test
    fun `惡意的顯示檔名會被淨化且不影響實際路徑`() {
        setUp()

        val result = import("# 標題", "../../evil.md")

        assertTrue(result is ImportResult.Imported)
        val row = dao.documents.single()
        assertEquals("evil.md", row.originalFileName)
        assertFalse(row.localFileName.contains(".."))
        assertFalse(row.localFileName.contains("/"))
        assertTrue("檔案應落在書庫目錄內", storage.resolve(row.localFileName).exists())
    }

    @Test
    fun `支援 markdown 與 mdx`() {
        setUp()

        val markdown = import("# 一", "a.markdown")
        val mdx = import("# 二", "b.mdx")

        assertTrue(markdown is ImportResult.Imported)
        assertTrue(mdx is ImportResult.Imported)
        assertEquals(2, dao.documents.size)
        assertTrue(dao.documents.map { it.localFileName }.any { it.endsWith(".markdown") })
        assertTrue(dao.documents.map { it.localFileName }.any { it.endsWith(".mdx") })
    }

    @Test
    fun `中文內容以 UTF-8 保存`() {
        setUp()
        val content = "# 太陽花\n\n台灣的太陽花，段落內容。「引號」、破折號——"

        val result = import(content, "中文檔名.md")

        assertTrue(result is ImportResult.Imported)
        val row = dao.documents.single()
        assertEquals("太陽花", row.title)
        assertEquals("中文檔名.md", row.originalFileName)
        assertEquals(content, runBlocking { storage.readText(row.localFileName) })
    }
}

/**
 * 只實作匯入流程會用到的資料庫操作，其餘一律不支援。
 */
private class FakeDocumentDao : DocumentDao {

    val documents = mutableListOf<DocumentEntity>()
    private var nextId = 1L

    override suspend fun categoryId(name: String): Long? = error("Requires Room")
    override suspend fun tagId(name: String): Long? = error("Requires Room")
    override suspend fun insertCategory(category: CategoryEntity): Long = error("Requires Room")
    override suspend fun insertTag(tag: TagEntity): Long = error("Requires Room")
    override suspend fun insertLink(link: DocumentTagCrossRef): Unit = error("Requires Room")

    override suspend fun insert(document: DocumentEntity): Long {
        val id = nextId++
        documents += document.copy(id = id)
        return id
    }

    override suspend fun update(document: DocumentEntity) {
        val index = documents.indexOfFirst { it.id == document.id }
        if (index >= 0) documents[index] = document
    }

    override suspend fun deleteById(documentId: Long) {
        documents.removeAll { it.id == documentId }
    }

    override suspend fun detachTags(documentId: Long) = Unit

    override suspend fun findById(documentId: Long): DocumentEntity? =
        documents.firstOrNull { it.id == documentId }

    override suspend fun findByHash(contentHash: String): DocumentEntity? =
        documents.firstOrNull { it.contentHash == contentHash }

    override fun observeById(documentId: Long): Flow<DocumentWithTags?> = flowOf(null)

    override fun observeFiltered(
        categoryId: Long?,
        uncategorizedOnly: Boolean,
        tagId: Long?,
        query: String,
    ): Flow<List<DocumentWithTags>> = flowOf(emptyList())

    override fun observeRecent(limit: Int): Flow<List<DocumentWithTags>> = flowOf(emptyList())

    override suspend fun markOpened(documentId: Long, timestamp: Long) = Unit

    override suspend fun setCategory(documentId: Long, categoryId: Long?) = Unit

    override fun observeCount(): Flow<Int> = flowOf(documents.size)

    override fun observeUncategorizedCount(): Flow<Int> =
        flowOf(documents.count { it.categoryId == null })

    override suspend fun allLocalFileNames(): List<String> = documents.map { it.localFileName }
}
