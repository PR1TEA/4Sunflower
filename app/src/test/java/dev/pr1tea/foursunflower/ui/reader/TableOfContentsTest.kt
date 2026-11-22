// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.Inline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TableOfContentsTest {

    @Test
    fun `只收標題並保留區塊索引`() {
        val blocks = listOf(
            Block.Heading(1, listOf(Inline.Text("主標題"))),
            Block.Paragraph(listOf(Inline.Text("段落"))),
            Block.Heading(2, listOf(Inline.Text("小節"))),
        )

        val toc = blocks.tableOfContents()

        assertEquals(2, toc.size)
        assertEquals(TocEntry(index = 0, level = 1, title = "主標題"), toc[0])
        assertEquals(TocEntry(index = 2, level = 2, title = "小節"), toc[1])
    }

    @Test
    fun `沒有標題時目錄為空`() {
        val blocks = listOf(
            Block.Paragraph(listOf(Inline.Text("只有段落"))),
            Block.CodeBlock(language = "kotlin", code = "val x = 1"),
        )

        assertTrue(blocks.tableOfContents().isEmpty())
    }

    @Test
    fun `空標題不會進目錄`() {
        val blocks = listOf(Block.Heading(1, emptyList()))

        assertTrue(blocks.tableOfContents().isEmpty())
    }
}
