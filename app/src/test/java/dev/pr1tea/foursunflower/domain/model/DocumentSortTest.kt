// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.Collator
import java.util.Locale

class DocumentSortTest {

    private fun document(
        id: Long,
        title: String,
        importedAt: Long,
        lastOpenedAt: Long? = null,
    ) = Document(
        id = id,
        title = title,
        originalFileName = "$title.md",
        localFileName = "$id.md",
        contentHash = "hash-$id",
        fileSize = 10,
        importedAt = importedAt,
        lastOpenedAt = lastOpenedAt,
        category = null,
        tags = emptyList(),
    )

    @Test
    fun `最近閱讀維持資料庫給的順序`() {
        val documents = listOf(
            document(1, "B", importedAt = 10, lastOpenedAt = 100),
            document(2, "A", importedAt = 20),
        )

        val sorted = sortDocuments(documents, DocumentSort.Recent)

        assertEquals(listOf(1L, 2L), sorted.map { it.id })
    }

    @Test
    fun `最近匯入以匯入時間遞減`() {
        val documents = listOf(
            document(1, "舊", importedAt = 100),
            document(2, "新", importedAt = 300),
            document(3, "中", importedAt = 200),
        )

        val sorted = sortDocuments(documents, DocumentSort.Imported)

        assertEquals(listOf(2L, 3L, 1L), sorted.map { it.id })
    }

    @Test
    fun `標題排序使用 Collator`() {
        val documents = listOf(
            document(1, "banana", importedAt = 1),
            document(2, "Apple", importedAt = 2),
            document(3, "cherry", importedAt = 3),
        )

        val sorted = sortDocuments(
            documents,
            DocumentSort.Title,
            collator = Collator.getInstance(Locale.ENGLISH),
        )

        assertEquals(listOf("Apple", "banana", "cherry"), sorted.map { it.title })
    }
}
