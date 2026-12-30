// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.backup

import androidx.room.Room
import dev.pr1tea.foursunflower.data.local.entity.Note
import kotlinx.coroutines.flow.first
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.markdown.model.plainText
import dev.pr1tea.foursunflower.testArticleZip
import dev.pr1tea.foursunflower.testPixel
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
import java.util.zip.ZipFile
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
        val staged = sourceStorage.stage("# 我的文章\n\n內容".byteInputStream())
        val stored = sourceStorage.commit(staged, "md")
        val categoryId = sourceDb.categoryDao().insert(CategoryEntity(name = "技術", color = COLOR))
        val tagId = sourceDb.tagDao().insert(TagEntity(name = "Kotlin", color = COLOR))
        val documentId = sourceDb.documentDao().insert(
            DocumentEntity(
                title = "我的文章",
                originalFileName = "我的文章.md",
                localFileName = stored.name,
                contentHash = staged.contentHash,
                fileSize = stored.length(),
                importedAt = 1_000,
                categoryId = categoryId,
            ),
        )
        sourceDb.tagDao().attach(DocumentTagCrossRef(documentId = documentId, tagId = tagId))

        val detached = Note(contentHash = "b".repeat(64), title = "Deleted", body = "Keep this note")
        sourceDb.noteDao().insert(detached)
        val backupFile = File(context.cacheDir, "backup-test.zip")
        backupFile.delete()
        val exported = exportFile(backupFile, sourceDb, sourceDbName, sourceStorage)
        assertEquals(BackupResult.Success, exported)

        // 還原到另一個空的資料庫與書庫
        val restored = restoreFile(backupFile, targetDb, targetDbName, targetStorage)
        assertEquals(BackupResult.Success, restored)

        targetDb = openDatabase(targetDbName)
        assertEquals(listOf(detached), targetDb.noteDao().observe(detached.contentHash).first())
        val document = targetDb.documentDao().findByHash(staged.contentHash)
        assertNotNull("還原後應找回文章", document)
        assertEquals("我的文章", document!!.title)
        assertEquals(categoryId, document.categoryId)
        assertEquals(listOf(tagId), targetDb.tagDao().tagIdsOf(document.id))

        val file = targetStorage.resolve(stored.name)
        assertTrue("文件副本應被還原", file.isFile)
        assertEquals("# 我的文章\n\n內容", file.readText(Charsets.UTF_8))
    }

    @Test
    fun articleAndBackupCannotBeConfusedAndImagesSurviveRestore() = runBlocking {
        val importer = DefaultImportRepository(sourceStorage, sourceDb.documentDao(), "Untitled")
        val bytes = testArticleZip()
        val categoryId = sourceDb.categoryDao().insert(CategoryEntity(name = "Test", color = COLOR))
        val result = importer.import(bytes.inputStream(), "test.ZIP", null) as ImportResult.Imported
        val id = result.documentId
        assertEquals(ImportResult.Duplicate(id), importer.import(bytes.inputStream(), null, "application/zip"))
        val doc = sourceDb.documentDao().findById(id)!!
        assertEquals("A", doc.title)
        assertEquals(categoryId, doc.categoryId)
        assertEquals(1, sourceDb.tagDao().tagIdsOf(id).size)
        val wrong = File(sourceDir, "article.4sbackup").apply { writeBytes(bytes) }
        assertEquals(BackupResult.Failure(FailureReason.INVALID_ARCHIVE), restoreFile(wrong, sourceDb, sourceDbName, sourceStorage))
        val backup = File(sourceDir, "library.4sbackup")
        assertEquals(BackupResult.Success, exportFile(backup, sourceDb, sourceDbName, sourceStorage))
        assertTrue(importer.import(backup.inputStream(), "renamed.zip", null) is ImportResult.Rejected)
        assertTrue(importer.import(backup.inputStream(), "renamed.md", null) is ImportResult.Rejected)
        assertEquals(BackupResult.Success, restoreFile(backup, targetDb, targetDbName, targetStorage))
        targetDb = openDatabase(targetDbName)
        val reader = DocumentRepository(targetDb.documentDao(), targetStorage).openDocument(id)!!
        assertTrue(reader.blocks.plainText().contains("Ada · 2026"))
        ZipFile(reader.imageArchive!!).use { zip ->
            assertTrue(testPixel.contentEquals(zip.getInputStream(zip.getEntry("pixel.gif")).readBytes()))
        }
    }

    @Test
    fun legacyBackupStillRestores() = runBlocking {
        // Recreate the shipped V1 schema and identity instead of relabelling a V2 file.
        sourceDb.tagDao().insert(TagEntity(name = "legacy", color = COLOR))
        sourceDb.openHelper.writableDatabase.apply {
            execSQL("DROP TABLE notes")
            execSQL("UPDATE room_master_table SET identity_hash = 'cd3c442b6a9edc68a1320f750b6b6e1b' WHERE id = 42")
            version = 1
            query("PRAGMA wal_checkpoint(TRUNCATE)").use { it.moveToFirst() }
        }
        sourceDb.close()
        val legacy = File(sourceDir.apply { mkdirs() }, "legacy.zip")
        ZipOutputStream(legacy.outputStream()).use { zip ->
            zip.putNextEntry(ZipEntry("manifest.json"))
            zip.write("""{"format":1,"dbVersion":1,"documentCount":0}""".toByteArray())
            zip.putNextEntry(ZipEntry("foursunflower.db"))
            context.getDatabasePath(sourceDbName).inputStream().use { it.copyTo(zip) }
        }
        assertEquals(BackupResult.Success, restoreFile(legacy, targetDb, targetDbName, targetStorage))
        targetDb = openDatabase(targetDbName)
        assertTrue(targetDb.noteDao().groups().first().isEmpty())
        assertNotNull(targetDb.documentDao().tagId("legacy"))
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
