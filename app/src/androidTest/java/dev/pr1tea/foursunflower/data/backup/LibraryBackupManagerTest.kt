// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.backup

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * 備份與還原的來回測試。
 *
 * 使用兩個獨立的資料庫檔案與兩個暫存書庫，模擬「匯出 → 清空 → 還原」的流程。
 */
@RunWith(AndroidJUnit4::class)
class LibraryBackupManagerTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private lateinit var sourceDb: AppDatabase
    private lateinit var targetDb: AppDatabase
    private lateinit var sourceStorage: LibraryStorage
    private lateinit var targetStorage: LibraryStorage
    private lateinit var sourceDir: File
    private lateinit var targetDir: File

    private val sourceDbName = "backup-test-source.db"
    private val targetDbName = "backup-test-target.db"

    @Before
    fun setUp() {
        context.deleteDatabase(sourceDbName)
        context.deleteDatabase(targetDbName)

        sourceDb = openDatabase(sourceDbName)
        targetDb = openDatabase(targetDbName)

        sourceDir = File(context.cacheDir, "backup-test-source")
        targetDir = File(context.cacheDir, "backup-test-target")
        sourceDir.deleteRecursively()
        targetDir.deleteRecursively()
        sourceStorage = LibraryStorage(File(sourceDir, "library"))
        targetStorage = LibraryStorage(File(targetDir, "library"))
    }

    @After
    fun tearDown() {
        runCatching { sourceDb.close() }
        runCatching { targetDb.close() }
        context.deleteDatabase(sourceDbName)
        context.deleteDatabase(targetDbName)
        sourceDir.deleteRecursively()
        targetDir.deleteRecursively()
    }

    @Test
    fun exportThenRestorePreservesDocumentsCategoriesAndTags() = runBlocking {
        val categoryId = sourceDb.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val tagId = sourceDb.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))
        val documentId = sourceDb.documentDao().insert(
            DocumentEntity(
                title = "我的文章",
                originalFileName = "我的文章.md",
                localFileName = "abc123.md",
                contentHash = "abc123",
                fileSize = 12,
                importedAt = 1_000,
                categoryId = categoryId,
            ),
        )
        sourceDb.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagId))
        sourceStorage.directory().mkdirs()
        File(sourceStorage.directory(), "abc123.md").writeText("# 我的文章\n\n內容", Charsets.UTF_8)

        val backupFile = File(context.cacheDir, "backup-test.zip")
        backupFile.delete()
        val exported = exportFile(backupFile, sourceDb, sourceDbName, sourceStorage)
        assertEquals(BackupResult.Success, exported)

        // 還原到另一個空的資料庫與書庫
        val restored = restoreFile(backupFile, targetDb, targetDbName, targetStorage)
        assertEquals(BackupResult.Success, restored)

        targetDb = openDatabase(targetDbName)
        val document = targetDb.documentDao().findByHash("abc123")
        assertNotNull("還原後應找回文章", document)
        assertEquals("我的文章", document!!.title)
        assertEquals(categoryId, document.categoryId)
        assertEquals(listOf(tagId), targetDb.tagDao().tagIdsOf(document.id))

        val file = targetStorage.resolve("abc123.md")
        assertTrue("文件副本應被還原", file.isFile)
        assertEquals("# 我的文章\n\n內容", file.readText(Charsets.UTF_8))
    }

    @Test
    fun invalidArchiveIsRejected() = runBlocking {
        val junk = File(context.cacheDir, "not-a-backup.zip")
        ZipOutputStream(junk.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("hello.txt"))
            zip.write("not a backup".toByteArray())
            zip.closeEntry()
        }

        val result = restoreFile(junk, targetDb, targetDbName, targetStorage)

        assertEquals(BackupResult.Failure(FailureReason.INVALID_ARCHIVE), result)
    }

    @Test
    fun pathTraversalEntriesAreNotExtracted() = runBlocking {
        val malicious = File(context.cacheDir, "malicious-backup.zip")
        val victim = File(targetDir, "evil.md")

        // 以正常備份為底，再插入一個帶 .. 的項目
        val genuine = File(context.cacheDir, "genuine-backup.zip")
        exportFile(genuine, sourceDb, sourceDbName, sourceStorage)

        ZipOutputStream(malicious.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write("""{"format":1,"dbVersion":1}""".toByteArray())
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("foursunflower.db"))
            context.getDatabasePath(sourceDbName).inputStream().use { it.copyTo(zip) }
            zip.closeEntry()

            zip.putNextEntry(ZipEntry("library/../evil.md"))
            zip.write("pwned".toByteArray())
            zip.closeEntry()
        }

        restoreFile(malicious, targetDb, targetDbName, targetStorage)

        assertFalse("路徑穿越的項目不應被寫出", victim.exists())
    }

    // --------------------------------------------------------------- helpers

    private fun openDatabase(name: String): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, name)
            .allowMainThreadQueries()
            .build()

    private suspend fun exportFile(
        file: File,
        database: AppDatabase,
        databaseName: String,
        storage: LibraryStorage,
    ): BackupResult {
        val manager = LibraryBackupManager(
            context = context,
            database = database,
            databaseFile = context.getDatabasePath(databaseName),
            storage = storage,
        )
        return file.outputStream().use { manager.export(it) }
    }

    private suspend fun restoreFile(
        file: File,
        database: AppDatabase,
        databaseName: String,
        storage: LibraryStorage,
    ): BackupResult {
        val manager = LibraryBackupManager(
            context = context,
            database = database,
            databaseFile = context.getDatabasePath(databaseName),
            storage = storage,
        )
        return file.inputStream().use { manager.restore(it) }
    }

    private companion object {
        const val COLOR = 0xFF8A6A3B
    }
}
