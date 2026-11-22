// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * CategoryRepository 的行為測試。
 *
 * 重點在規格要求：刪除分類不得刪除文章，文章回到未分類。
 */
@RunWith(AndroidJUnit4::class)
class CategoryRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: CategoryRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = CategoryRepository(database.categoryDao(), database.documentDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun blankAndDuplicateNamesAreRejected() = runBlocking {
        assertEquals(CategoryWriteResult.BlankName, repository.create("   ", COLOR))
        assertEquals(CategoryWriteResult.Success, repository.create("技術", COLOR))
        assertEquals(CategoryWriteResult.DuplicateName, repository.create("技術", COLOR))

        assertEquals(1, repository.observeCategories().first().size)
    }

    @Test
    fun createdCategoryIsListedWithCount() = runBlocking {
        val categoryId = insertCategory("技術")
        insertDocument("文件", "hash-1", categoryId)

        val categories = repository.observeCategories().first()

        assertEquals(1, categories.size)
        assertEquals("技術", categories.single().name)
        assertEquals(1, categories.single().documentCount)
    }

    @Test
    fun renameChangesNameAndKeepsCount() = runBlocking {
        val categoryId = insertCategory("技術")
        insertDocument("文件", "hash-2", categoryId)

        assertEquals(CategoryWriteResult.Success, repository.update(categoryId, "技術筆記", COLOR))
        assertEquals(CategoryWriteResult.BlankName, repository.update(categoryId, "   ", COLOR))

        val category = repository.observeCategories().first().single()
        assertEquals("技術筆記", category.name)
        assertEquals(1, category.documentCount)
    }

    @Test
    fun deleteKeepsDocumentAndMovesItToUncategorized() = runBlocking {
        val categoryId = insertCategory("技術")
        val documentId = insertDocument("文件", "hash-3", categoryId)

        repository.delete(categoryId)

        val stored = database.documentDao().findById(documentId)
        assertEquals("文章不能被刪除", true, stored != null)
        assertNull("文章應回到未分類", stored?.categoryId)
        assertNull(database.categoryDao().findById(categoryId))
        assertEquals(1, repository.observeUncategorizedCount().first())
    }

    @Test
    fun assignMovesDocumentBetweenCategories() = runBlocking {
        val techId = insertCategory("技術")
        val essayId = insertCategory("隨筆")
        val documentId = insertDocument("文件", "hash-4", null)

        repository.assign(documentId, techId)
        assertEquals(techId, database.documentDao().findById(documentId)?.categoryId)

        repository.assign(documentId, essayId)
        assertEquals(essayId, database.documentDao().findById(documentId)?.categoryId)

        repository.assign(documentId, null)
        assertNull(database.documentDao().findById(documentId)?.categoryId)
    }

    private suspend fun insertCategory(name: String): Long =
        database.categoryDao().insert(
            dev.pr1tea.foursunflower.data.local.entity.CategoryEntity(name = name, color = COLOR),
        )

    private suspend fun insertDocument(title: String, hash: String, categoryId: Long?): Long =
        database.documentDao().insert(
            DocumentEntity(
                title = title,
                originalFileName = "$title.md",
                localFileName = "$hash.md",
                contentHash = hash,
                fileSize = 10,
                importedAt = 1_000,
                categoryId = categoryId,
            ),
        )

    private companion object {
        const val COLOR = 0xFF8A6A3B
    }
}
