// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown

import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.Inline
import dev.pr1tea.foursunflower.markdown.model.plainText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 解析器行為測試。
 *
 * 這裡的字串只是測試資料，不代表 App 的顯示內容。
 */
class MarkdownParserTest {

    private val parser = DefaultMarkdownParser

    @Test
    fun `heading 解析層級與文字`() {
        val blocks = parser.parse("# 一級\n\n### 三級")

        assertEquals(2, blocks.size)
        val first = blocks[0] as Block.Heading
        val second = blocks[1] as Block.Heading
        assertEquals(1, first.level)
        assertEquals("一級", first.plainText())
        assertEquals(3, second.level)
    }

    @Test
    fun `heading 會移除結尾的 closing sequence`() {
        val heading = parser.parse("## 標題 ##").single() as Block.Heading

        assertEquals("標題", heading.plainText())
    }

    @Test
    fun `paragraph 解析粗體 斜體 行內程式碼 連結`() {
        val paragraph = parser.parse("前**粗**中*斜*後`code`與[連結](https://example.com)").single()
            as Block.Paragraph

        val kinds = paragraph.inlines.map { it::class.simpleName }
        assertEquals(listOf("Text", "Strong", "Text", "Emphasis", "Text", "Code", "Text", "Link"), kinds)

        val strong = paragraph.inlines[1] as Inline.Strong
        assertEquals("粗", (strong.children.single() as Inline.Text).text)

        val emphasis = paragraph.inlines[3] as Inline.Emphasis
        assertEquals("斜", (emphasis.children.single() as Inline.Text).text)

        val code = paragraph.inlines[5] as Inline.Code
        assertEquals("code", code.code)

        val link = paragraph.inlines[7] as Inline.Link
        assertEquals("https://example.com", link.destination)
        assertEquals("連結", (link.children.single() as Inline.Text).text)
    }

    @Test
    fun `獨立圖片保留相對路徑並以 alt 作為純文字`() {
        val paragraph = parser.parse("![**圖片**](./xxx.jpg)").single() as Block.Paragraph
        assertEquals(Inline.Image("./xxx.jpg", "圖片"), paragraph.inlines.single())
        assertEquals("圖片", paragraph.plainText())
    }

    @Test
    fun `圖文混排保留前後文字及巢狀路徑`() {
        val paragraph = parser.parse("前![例](<./圖/夏 天/a(1).png> \"標題\")後![](b.webp)")
            .single() as Block.Paragraph
        assertEquals(
            listOf(
                Inline.Text("前"), Inline.Image("./圖/夏 天/a(1).png", "例"),
                Inline.Text("後"), Inline.Image("b.webp", ""),
            ),
            paragraph.inlines,
        )
        assertEquals("前例後", paragraph.plainText())
    }

    @Test
    fun `圖片可放在連結中但不解析程式碼或跳脫的驚嘆號`() {
        val paragraph = parser.parse("[![圖](a.gif)](page) `![圖](b.png)` \\![文](c.jpg)")
            .single() as Block.Paragraph
        val link = paragraph.inlines.first() as Inline.Link
        assertEquals(Inline.Image("a.gif", "圖"), link.children.single())
        assertEquals("圖 ![圖](b.png) !文", paragraph.plainText())
        assertTrue(paragraph.inlines.none { it is Inline.Image })
    }

    @Test
    fun `無法配對的分隔符號視為普通文字`() {
        val paragraph = parser.parse("2 * 3 與 snake_case").single() as Block.Paragraph

        assertEquals("2 * 3 與 snake_case", paragraph.plainText())
    }

    @Test
    fun `bullet list 解析每一項`() {
        val list = parser.parse("- 甲\n- 乙\n\n- 丙").let {
            // 空行會切開清單，因此預期兩個清單
            it.filterIsInstance<Block.BulletList>()
        }

        assertEquals(2, list.size)
        assertEquals(2, list[0].items.size)
        assertEquals(1, list[1].items.size)
        assertEquals("乙", (list[0].items[1].blocks.single() as Block.Paragraph).plainText())
    }

    @Test
    fun `ordered list 保留起始編號`() {
        val list = parser.parse("3. 第一\n4. 第二").single() as Block.OrderedList

        assertEquals(3, list.start)
        assertEquals(2, list.items.size)
    }

    @Test
    fun `blockquote 內容遞迴解析`() {
        val quote = parser.parse("> 引用中的**粗體**").single() as Block.BlockQuote

        val paragraph = quote.blocks.single() as Block.Paragraph
        assertTrue(paragraph.inlines.any { it is Inline.Strong })
    }

    @Test
    fun `fenced code block 保留原文與語言`() {
        val code = parser.parse("```kotlin\nval a = 1\nval b = 2\n```").single() as Block.CodeBlock

        assertEquals("kotlin", code.language)
        assertEquals("val a = 1\nval b = 2", code.code)
    }

    @Test
    fun `thematic break`() {
        val blocks = parser.parse("段落\n\n---\n\n段落")

        assertEquals(3, blocks.size)
        assertEquals(Block.ThematicBreak, blocks[1])
    }

    @Test
    fun `中文與 UTF-8 內容不會被破壞`() {
        val text = "這是一段中文，包含全形標點：「引號」、破折號——以及 emoji 🌻。"
        val paragraph = parser.parse(text).single() as Block.Paragraph

        assertEquals(text, paragraph.plainText())
    }

    @Test
    fun `CRLF 換行視同 LF`() {
        val crlf = parser.parse("# 標題\r\n\r\n段落")
        val lf = parser.parse("# 標題\n\n段落")

        assertEquals(lf.map { it::class.simpleName }, crlf.map { it::class.simpleName })
    }

    @Test
    fun `空白輸入產生空清單`() {
        assertEquals(emptyList<Block>(), parser.parse(""))
        assertEquals(emptyList<Block>(), parser.parse("\n\n  \n"))
    }
}
