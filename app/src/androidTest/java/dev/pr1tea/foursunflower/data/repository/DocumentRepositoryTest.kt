// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.markdown.model.Block
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

/**
 * DocumentRepository 的行為測試：讀檔解析、記錄開啟時間、刪除文件。
 *
 * 使用 cacheDir 下的獨立目錄，不影響真正的書庫。
 */
@RunWith(AndroidJUnit4::class)
class DocumentRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var storage: LibraryStorage
    private lateinit var repository: DocumentRepository
    private lateinit var storageDir: File

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        storageDir = File(context.cacheDir, "test-library-${System.nanoTime()}")
        storage = LibraryStorage(storageDir)
        repository = DocumentRepository(
            documentDao = database.documentDao(),
            storage = storage,
            clock = { FIXED_NOW },
        )
    }

    @After
    fun tearDown() {
        database.close()
        storageDir.deleteRecursively()
    }

    @Test
    fun openDocumentParsesMarkdownAndMarksOpened() = runBlocking {
        val documentId = insertDocumentWithFile(
            title = "標題",
            hash = "hash-open",
            content = "# 標題\n\n段落內容。\n\n## 小節\n\n- 項目",
        )

        val document = repository.openDocument(documentId)

        assertNotNull(document)
        assertEquals("標題", document!!.title)
        assertTrue(document.blocks[0] is Block.Heading)
        assertTrue(document.blocks.any { it is Block.BulletList })

        val stored = database.documentDao().findById(documentId)
        assertEquals(FIXED_NOW, stored?.lastOpenedAt)
    }

    @Test
    fun openDocumentReturnsNullWhenFileMissing() = runBlocking {
        val documentId = database.documentDao().insert(
            DocumentEntity(
                title = "不存在",
                originalFileName = "不存在.md",
                localFileName = "missing.md",
                contentHash = "hash-missing",
                fileSize = 10,
                importedAt = 1_000,
            ),
        )

        assertNull(repository.openDocument(documentId))
    }

    @Test
    fun deleteDocumentRemovesRowAndFile() = runBlocking {
        val documentId = insertDocumentWithFile(
            title = "要刪除的",
            hash = "hash-delete",
            content = "# 再見",
        )
        val file = storage.resolve("hash-delete.md")
        assertTrue(file.exists())

        repository.deleteDocument(documentId)

        assertNull(database.documentDao().findById(documentId))
        assertFalse("書庫檔案應被刪除", file.exists())
    }

    private suspend fun insertDocumentWithFile(
        title: String,
        hash: String,
        content: String,
    ): Long {
        storageDir.mkdirs()
        File(storageDir, "$hash.md").writeText(content, Charsets.UTF_8)
        return database.documentDao().insert(
            DocumentEntity(
                title = title,
                originalFileName = "$title.md",
                localFileName = "$hash.md",
                contentHash = hash,
                fileSize = content.toByteArray().size.toLong(),
                importedAt = 1_000,
            ),
        )
    }

    private companion object {
        const val FIXED_NOW = 42_000L
    }
}
