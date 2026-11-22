// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import kotlinx.coroutines.flow.first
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

/**
 * TagRepository 的行為測試。
 *
 * 重點在規格要求：一篇文章可有多個標籤、刪除標籤不得刪除文章。
 */
@RunWith(AndroidJUnit4::class)
class TagRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: TagRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = TagRepository(database.tagDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun blankAndDuplicateNamesAreRejected() = runBlocking {
        assertEquals(TagWriteResult.BlankName, repository.create("", COLOR))
        assertEquals(TagWriteResult.Success, repository.create("Kotlin", COLOR))
        assertEquals(TagWriteResult.DuplicateName, repository.create("Kotlin", COLOR))

        assertEquals(1, repository.observeTags().first().size)
    }

    @Test
    fun toggleAttachesAndDetachesTag() = runBlocking {
        val tagId = insertTag("Kotlin")
        val documentId = insertDocument("文件", "hash-1")

        assertTrue(repository.toggle(documentId, tagId, currentlyTagged = false))
        assertEquals(listOf(tagId), database.tagDao().tagIdsOf(documentId))

        assertFalse(repository.toggle(documentId, tagId, currentlyTagged = true))
        assertTrue(database.tagDao().tagIdsOf(documentId).isEmpty())
    }

    @Test
    fun documentCanCarryMultipleTags() = runBlocking {
        val first = insertTag("Kotlin")
        val second = insertTag("教學")
        val documentId = insertDocument("文件", "hash-2")

        repository.toggle(documentId, first, currentlyTagged = false)
        repository.toggle(documentId, second, currentlyTagged = false)

        assertEquals(2, database.tagDao().tagIdsOf(documentId).size)
        assertEquals(2, repository.observeTags().first().sumOf { it.documentCount })
    }

    @Test
    fun deleteKeepsDocumentAndRemovesLinks() = runBlocking {
        val tagId = insertTag("Kotlin")
        val documentId = insertDocument("文件", "hash-3")
        repository.toggle(documentId, tagId, currentlyTagged = false)

        repository.delete(tagId)

        assertNotNull("文章不能被刪除", database.documentDao().findById(documentId))
        assertTrue(database.tagDao().tagIdsOf(documentId).isEmpty())
        assertNull(database.tagDao().findById(tagId))
    }

    @Test
    fun renameKeepsUsageCount() = runBlocking {
        val tagId = insertTag("Kotlin")
        val documentId = insertDocument("文件", "hash-4")
        repository.toggle(documentId, tagId, currentlyTagged = false)

        assertEquals(TagWriteResult.Success, repository.update(tagId, "Kotlin 語言", COLOR))

        val tag = repository.observeTags().first().single()
        assertEquals("Kotlin 語言", tag.name)
        assertEquals(1, tag.documentCount)
    }

    private suspend fun insertTag(name: String): Long =
        database.tagDao().insert(TagEntity(name = name, color = COLOR))

    private suspend fun insertDocument(title: String, hash: String): Long =
        database.documentDao().insert(
            DocumentEntity(
                title = title,
                originalFileName = "$title.md",
                localFileName = "$hash.md",
                contentHash = hash,
                fileSize = 10,
                importedAt = 1_000,
            ),
        )

    private companion object {
        const val COLOR = 0xFF5B6B4F
    }
}
