// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local

import android.database.sqlite.SQLiteConstraintException
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Room 資料層的行為測試（in-memory database）。
 *
 * 對應規格中的：
 * - 分類 / 標籤能持久保存
 * - 刪除分類不會刪除文章（文章回到未分類）
 * - 刪除標籤不會刪除文章
 */
@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {

    private lateinit var database: AppDatabase

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun insertAndReadDocument() = runBlocking {
        val id = database.documentDao().insert(document("第一篇文章", "hash-1"))

        val stored = database.documentDao().findById(id)
        assertNotNull(stored)
        assertEquals("第一篇文章", stored!!.title)
        assertEquals("hash-1", stored.contentHash)
        assertNull(stored.categoryId)
        assertNull(stored.lastOpenedAt)
    }

    @Test
    fun contentHashIsUnique() = runBlocking {
        database.documentDao().insert(document("原文", "same-hash"))

        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { database.documentDao().insert(document("重複", "same-hash")) }
        }
        assertEquals(1, database.documentDao().observeCount().first())
    }

    @Test
    fun deletingCategoryKeepsDocumentsAndClearsCategory() = runBlocking {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val documentId = database.documentDao().insert(document("文件", "hash-a", categoryId = categoryId))

        database.categoryDao().deleteAndUncategorize(categoryId)

        val stored = database.documentDao().findById(documentId)
        assertNotNull(stored)
        assertNull("文章應回到未分類", stored!!.categoryId)
        assertNull(database.categoryDao().findById(categoryId))
    }

    @Test
    fun duplicateCategoryNameIsRejected() = runBlocking<Unit> {
        database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))

        assertThrows(SQLiteConstraintException::class.java) {
            runBlocking { database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR)) }
        }
    }

    @Test
    fun assigningCategoryMovesDocumentBetweenFilters() = runBlocking {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val documentId = database.documentDao().insert(document("文件", "hash-move"))

        database.documentDao().setCategory(documentId, categoryId)
        assertEquals(1, database.documentDao().observeFiltered(categoryId, false, null, "").first().size)
        assertEquals(0, database.documentDao().observeFiltered(null, true, null, "").first().size)

        database.documentDao().setCategory(documentId, null)
        assertEquals(1, database.documentDao().observeFiltered(null, true, null, "").first().size)
        assertEquals(0, database.documentDao().observeFiltered(categoryId, false, null, "").first().size)
    }

    @Test
    fun deletingTagKeepsDocumentsAndRemovesLink() = runBlocking {
        val tagId = database.tagDao().insert(TagEntity(name = "教學", color = COLOR))
        val documentId = database.documentDao().insert(document("文件", "hash-b"))
        database.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagId))

        database.tagDao().deleteAndDetach(tagId)

        assertNotNull("文章不應被刪除", database.documentDao().findById(documentId))
        assertTrue(database.tagDao().tagIdsOf(documentId).isEmpty())
        assertNull(database.tagDao().findById(tagId))
    }

    @Test
    fun deletingDocumentRemovesItsTagLinks() = runBlocking {
        val tagId = database.tagDao().insert(TagEntity(name = "教學", color = COLOR))
        val documentId = database.documentDao().insert(document("文件", "hash-d"))
        database.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagId))

        database.documentDao().deleteWithLinks(documentId)

        assertNull(database.documentDao().findById(documentId))
        assertTrue(database.tagDao().tagIdsOf(documentId).isEmpty())
        assertNotNull("標籤本身不應被刪除", database.tagDao().findById(tagId))
    }

    @Test
    fun documentCanHaveMultipleTags() = runBlocking {
        val tagA = database.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))
        val tagB = database.tagDao().insert(TagEntity(name = "教學", color = COLOR))
        val documentId = database.documentDao().insert(document("文件", "hash-multi-tag"))

        database.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagA))
        database.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagB))

        assertEquals(2, database.tagDao().tagIdsOf(documentId).size)
        assertEquals(1, database.documentDao().observeFiltered(null, false, tagA, "").first().size)
        assertEquals(1, database.documentDao().observeFiltered(null, false, tagB, "").first().size)
    }

    @Test
    fun filterCombinesCategoryTagAndQuery() = runBlocking {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val tagId = database.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))
        val target = database.documentDao().insert(
            document("Kotlin 指南", "hash-c1", categoryId = categoryId),
        )
        database.documentDao().insert(document("Java 指南", "hash-c2", categoryId = categoryId))
        database.tagDao().attach(DocumentTagCrossRef(documentId = target, tagId = tagId))

        assertEquals(1, database.documentDao().observeFiltered(categoryId, false, tagId, "Kotlin").first().size)
        assertEquals(0, database.documentDao().observeFiltered(categoryId, false, tagId, "Java").first().size)
    }

    @Test
    fun filterByCategoryTagAndQuery() = runBlocking {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val tagId = database.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))

        val techDoc = database.documentDao().insert(document("技術文件", "hash-tech", categoryId = categoryId))
        val looseDoc = database.documentDao().insert(document("隨手筆記", "hash-loose"))
        database.tagDao().attach(DocumentTagCrossRef(documentId = techDoc, tagId = tagId))

        val dao = database.documentDao()

        assertEquals(2, dao.observeFiltered(null, false, null, "").first().size)
        assertEquals(1, dao.observeFiltered(categoryId, false, null, "").first().size)
        assertEquals(1, dao.observeFiltered(null, false, tagId, "").first().size)
        assertEquals(1, dao.observeFiltered(categoryId, false, tagId, "").first().size)
        assertEquals(1, dao.observeFiltered(null, false, null, "技術").first().size)
        assertEquals(1, dao.observeFiltered(null, false, null, "隨手").first().size)
        assertEquals(1, dao.observeFiltered(null, true, null, "").first().size)
        assertEquals(looseDoc, dao.observeFiltered(null, true, null, "").first().single().document.id)
    }

    @Test
    fun filteredListIsOrderedByLastOpenedThenImported() = runBlocking {
        val recentlyOpened = database.documentDao().insert(
            DocumentEntity(
                title = "剛讀過",
                originalFileName = "剛讀過.md",
                localFileName = "hash-r.md",
                contentHash = "hash-r",
                fileSize = 10,
                importedAt = 1_000,
                lastOpenedAt = 9_000,
            ),
        )
        val neverOpened = database.documentDao().insert(document("沒讀過", "hash-n"))

        val order = database.documentDao().observeFiltered(null, false, null, "").first()
            .map { it.document.id }

        assertEquals(recentlyOpened, order.first())
        assertEquals(neverOpened, order.last())
    }

    @Test
    fun markOpenedUpdatesRecentList() = runBlocking {
        val documentId = database.documentDao().insert(document("文件", "hash-o"))
        assertTrue(database.documentDao().observeRecent(5).first().isEmpty())

        database.documentDao().markOpened(documentId, timestamp = 12_345)

        val recent = database.documentDao().observeRecent(5).first()
        assertEquals(1, recent.size)
        assertEquals(12_345L, recent.single().document.lastOpenedAt)
    }

    @Test
    fun chineseTitleAndFileNameRoundTrip() = runBlocking {
        val id = database.documentDao().insert(
            DocumentEntity(
                title = "中文標題：測試「引號」與標點",
                originalFileName = "中文檔名 測試.md",
                localFileName = "3f9a.md",
                contentHash = "hash-cn",
                fileSize = 4_096,
                importedAt = 1_000,
            ),
        )

        val stored = database.documentDao().findById(id)!!
        assertEquals("中文標題：測試「引號」與標點", stored.title)
        assertEquals("中文檔名 測試.md", stored.originalFileName)
    }

    @Test
    fun categoriesAndTagsArePersisted() = runBlocking {
        database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR, sortOrder = 1))
        database.categoryDao().insert(CategoryEntity(name = "隨筆", color = COLOR, sortOrder = 0))
        database.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))

        val categories = database.categoryDao().observeAllWithCount().first()
        assertEquals(listOf("隨筆", "技術"), categories.map { it.category.name })
        assertEquals(1, database.tagDao().observeAll().first().size)
    }

    @Test
    fun categoryCountReflectsDocuments() = runBlocking {
        val categoryId = database.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        database.documentDao().insert(document("一", "hash-1", categoryId = categoryId))
        database.documentDao().insert(document("二", "hash-2", categoryId = categoryId))
        database.documentDao().insert(document("三", "hash-3"))

        val counts = database.categoryDao().observeAllWithCount().first()
        assertEquals(2, counts.single().documentCount)
        assertEquals(2, database.categoryDao().countDocuments(categoryId))
    }

    private fun document(
        title: String,
        hash: String,
        categoryId: Long? = null,
    ) = DocumentEntity(
        title = title,
        originalFileName = "$title.md",
        localFileName = "$hash.md",
        contentHash = hash,
        fileSize = 128,
        importedAt = 1_000,
        categoryId = categoryId,
    )

    private companion object {
        const val COLOR = 0xFF8A6A3B
    }
}
