// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import dev.pr1tea.foursunflower.domain.model.RejectReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ImportRulesTest {

    @Test
    fun `副檔名取小寫並忽略路徑`() {
        assertEquals("md", ImportRules.extensionOf("note.md"))
        assertEquals("md", ImportRules.extensionOf("NOTE.MD"))
        assertEquals("markdown", ImportRules.extensionOf("a.markdown"))
        assertEquals("mdx", ImportRules.extensionOf("a.mdx"))
        assertEquals("gz", ImportRules.extensionOf("archive.tar.gz"))
        assertNull(ImportRules.extensionOf("noextension"))
        assertNull(ImportRules.extensionOf("trailing."))
        assertNull(ImportRules.extensionOf(null))
        assertNull(ImportRules.extensionOf(""))
    }

    @Test
    fun `允許的副檔名`() {
        assertTrue(ImportRules.normalizedExtension("a.md") == "md")
        assertTrue(ImportRules.normalizedExtension("a.markdown") == "markdown")
        assertTrue(ImportRules.normalizedExtension("a.mdx") == "mdx")
        assertNull(ImportRules.normalizedExtension("a.txt"))
        assertNull(ImportRules.normalizedExtension("a.pdf"))
    }

    @Test
    fun `有副檔名時以副檔名為準`() {
        // .md 可以
        assertNull(ImportRules.rejectReason("note.md", null, null))
        // .txt 一律拒絕，即使 MIME 說是 markdown
        assertEquals(
            RejectReason.UNSUPPORTED_TYPE,
            ImportRules.rejectReason("note.txt", "text/markdown", null),
        )
    }

    @Test
    fun `沒有副檔名時看 MIME`() {
        assertNull(ImportRules.rejectReason(null, "text/markdown", null))
        assertNull(ImportRules.rejectReason(null, "text/x-markdown", null))
        assertNull(ImportRules.rejectReason(null, "TEXT/MARKDOWN", null))
        // text/plain 本身不足以判定
        assertEquals(
            RejectReason.UNSUPPORTED_TYPE,
            ImportRules.rejectReason(null, "text/plain", null),
        )
        assertEquals(
            RejectReason.UNSUPPORTED_TYPE,
            ImportRules.rejectReason(null, null, null),
        )
    }

    @Test
    fun articleSizeAndBackupExtensionAreDistinct() {
        assertNull(ImportRules.rejectReason("article.ZIP", null, ImportRules.MAX_ZIP_BYTES))
        assertNull(ImportRules.rejectReason(null, "application/zip", null))
        assertEquals(RejectReason.TOO_LARGE, ImportRules.rejectReason("article.zip", null, ImportRules.MAX_ZIP_BYTES + 1))
        assertEquals(RejectReason.UNSUPPORTED_TYPE, ImportRules.rejectReason("library.4sbackup", "application/zip", null))
    }

    @Test
    fun `大小上限`() {
        assertNull(ImportRules.rejectReason("a.md", null, ImportRules.MAX_FILE_SIZE_BYTES))
        assertEquals(
            RejectReason.TOO_LARGE,
            ImportRules.rejectReason("a.md", null, ImportRules.MAX_FILE_SIZE_BYTES + 1),
        )
        assertNull(ImportRules.rejectReason("a.md", null, null))
    }

    @Test
    fun `檔名淨化會移除路徑與控制字元`() {
        assertEquals("note.md", ImportRules.sanitizeDisplayName("../../etc/note.md"))
        assertEquals("note.md", ImportRules.sanitizeDisplayName("C:\\Users\\me\\note.md"))
        assertEquals("note.md", ImportRules.sanitizeDisplayName("  note.md  "))
        assertEquals("ab.md", ImportRules.sanitizeDisplayName("a\u0000b.md"))
        assertNull(ImportRules.sanitizeDisplayName(null))
        assertNull(ImportRules.sanitizeDisplayName(""))
        assertNull(ImportRules.sanitizeDisplayName("   "))
        assertNull(ImportRules.sanitizeDisplayName(".."))
        assertNull(ImportRules.sanitizeDisplayName("."))
    }

    @Test
    fun `過長的檔名會被截斷`() {
        val longName = "字".repeat(500) + ".md"
        val sanitized = ImportRules.sanitizeDisplayName(longName)
        assertEquals(ImportRules.MAX_FILE_NAME_LENGTH, sanitized!!.length)
    }

    @Test
    fun `標題取自檔名並去掉副檔名`() {
        assertEquals("我的筆記", ImportRules.titleFromFileName("我的筆記.md"))
        assertEquals("a.b", ImportRules.titleFromFileName("a.b.md"))
        assertEquals("README", ImportRules.titleFromFileName("README"))
        assertNull(ImportRules.titleFromFileName(".md"))
        assertNull(ImportRules.titleFromFileName(null))
    }
}
