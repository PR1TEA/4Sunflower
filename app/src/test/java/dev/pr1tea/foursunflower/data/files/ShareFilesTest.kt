// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.util.concurrent.TimeUnit

class ShareFilesTest {
    @get:Rule val temp = TemporaryFolder()

    @Test fun retainsOriginalNamesAndUsesActualFormat() {
        for (ext in ImportRules.ALLOWED_EXTENSIONS) {
            val name = "中文 🌻 notes.${ext.uppercase()}"
            assertEquals(name, shareName(name, "Other", ext))
        }
        assertEquals("Notes.zip", shareName("Notes.md", "", "zip"))
        assertEquals("目录.md", shareName("", "目录", "md"))
        assertEquals("article.md", shareName("", "..", "md"))
        assertEquals("notes.md", shareName("../notes.md", "", "md"))
        assertEquals("a_b_c.md", shareName("", "a/b:c", "md"))
    }

    @Test fun limitsUtf8BytesWithoutSplittingEmoji() {
        val name = shareName("", "🌻".repeat(200), "markdown")
        assertEquals("🌻".repeat(61) + ".markdown", name)
        assertTrue(name.toByteArray().size <= 255)
    }

    @Test fun copiesAreIndependentAndExpireWithoutDeletingSource() {
        val source = temp.newFile("hash.md")
        val files = ShareFiles(temp.root)
        source.writeText("first")
        val first = files.prepare(source, "same.md", "")
        source.writeText("second")
        val second = files.prepare(source, "same.md", "")
        assertEquals("first", first.readText())
        assertEquals("second", second.readText())
        val now = System.currentTimeMillis()
        assertTrue(first.parentFile!!.setLastModified(now - TimeUnit.DAYS.toMillis(2)))
        files.sweep(now)
        assertFalse(first.exists())
        assertTrue(second.exists())
        assertEquals("second", source.readText())
    }
}
