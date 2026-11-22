// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.File

class LibraryStorageTest {

    @get:Rule
    val temporaryFolder = TemporaryFolder()

    private fun storage(maxBytes: Long = ImportRules.MAX_FILE_SIZE_BYTES): LibraryStorage =
        LibraryStorage(File(temporaryFolder.root, LibraryStorage.DIRECTORY_NAME), maxBytes)

    private fun filesIn(storage: LibraryStorage): List<File> =
        storage.directory().listFiles()?.toList().orEmpty()

    @Test
    fun `stage 會計算 SHA-256 與大小`() = runBlocking {
        val content = "hello 太陽花".toByteArray()
        val storage = storage()

        val staged = storage.stage(ByteArrayInputStream(content))

        assertEquals(content.size.toLong(), staged.fileSize)
        // SHA-256 標準長度
        assertEquals(64, staged.contentHash.length)
        assertTrue(staged.tempFile.exists())
        assertEquals(1, filesIn(storage).count { it.name.startsWith(".tmp-") })
    }

    @Test
    fun `stage 超過上限時丟出例外並清掉暫存檔`() = runBlocking {
        val storage = storage(maxBytes = 8)

        assertThrows(FileTooLargeException::class.java) {
            runBlocking { storage.stage(ByteArrayInputStream(ByteArray(20))) }
        }
        assertTrue("暫存檔應被刪除", filesIn(storage).isEmpty())
    }

    @Test
    fun `stage 空檔案會丟出例外`() {
        val storage = storage()

        assertThrows(EmptyFileException::class.java) {
            runBlocking { storage.stage(ByteArrayInputStream(ByteArray(0))) }
        }
        assertTrue(filesIn(storage).isEmpty())
    }

    @Test
    fun `commit 會改名為雜湊檔名且內容正確`() = runBlocking {
        val content = "# 標題\n\n內容".toByteArray()
        val storage = storage()
        val staged = storage.stage(ByteArrayInputStream(content))

        val file = storage.commit(staged, "md")

        assertEquals("${staged.contentHash}.md", file.name)
        assertEquals(String(content, Charsets.UTF_8), file.readText(Charsets.UTF_8))
        assertFalse(staged.tempFile.exists())
    }

    @Test
    fun `相同內容 commit 兩次只會留下一份檔案`() = runBlocking {
        val storage = storage()
        val first = storage.commit(storage.stage(ByteArrayInputStream("same".toByteArray())), "md")
        val second = storage.commit(storage.stage(ByteArrayInputStream("same".toByteArray())), "md")

        assertEquals(first.absolutePath, second.absolutePath)
        assertEquals(1, filesIn(storage).size)
    }

    @Test
    fun `resolve 拒絕路徑穿越`() {
        val storage = storage()

        assertThrows(IllegalArgumentException::class.java) { storage.resolve("../evil.md") }
        assertThrows(IllegalArgumentException::class.java) { storage.resolve("a/b.md") }
        assertThrows(IllegalArgumentException::class.java) { storage.resolve("..") }
        assertThrows(IllegalArgumentException::class.java) { storage.resolve("") }
    }

    @Test
    fun `sweep 只刪除暫存檔`() = runBlocking {
        val storage = storage()
        val kept = storage.commit(storage.stage(ByteArrayInputStream("keep".toByteArray())), "md")
        // 模擬中斷留下的暫存檔
        File(storage.directory(), ".tmp-leftover").writeText("partial")

        val removed = storage.sweepTemporaryFiles()

        assertEquals(1, removed)
        assertTrue(kept.exists())
        assertEquals(1, filesIn(storage).size)
    }

    @Test
    fun `readText 以 UTF-8 讀回中文`() = runBlocking {
        val storage = storage()
        val text = "# 台灣的太陽花\n\n段落內容。"
        val file = storage.commit(storage.stage(ByteArrayInputStream(text.toByteArray())), "md")

        assertEquals(text, storage.readText(file.name))
    }

    @Test
    fun `第一次使用前不會建立目錄`() {
        val storage = storage()

        assertFalse("尚未匯入時不應建立 library 目錄", storage.directory().exists())
    }
}
