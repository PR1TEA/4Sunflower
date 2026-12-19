// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown.model

import kotlin.jvm.JvmName

/**
 * 把節點還原成純文字，供書庫列表取標題與摘要用。
 * 這不是渲染：不保留任何樣式，只取出可讀的字。
 *
 * 兩個 `List<T>` 版本在 JVM 上會因型別擦除而撞名，因此用 [JvmName] 區分。
 */

@JvmName("plainTextOfInlines")
fun List<Inline>.plainText(): String = joinToString("") { inline ->
    when (inline) {
        is Inline.Text -> inline.text
        is Inline.Code -> inline.code
        is Inline.Strong -> inline.children.plainText()
        is Inline.Emphasis -> inline.children.plainText()
        is Inline.Link -> inline.children.plainText()
        is Inline.Image -> inline.alt
    }
}

fun Block.plainText(): String = when (this) {
    is Block.Heading -> inlines.plainText()
    is Block.Paragraph -> inlines.plainText()
    is Block.BlockQuote -> blocks.plainText()
    is Block.BulletList -> items.joinToString("\n") { it.blocks.plainText() }
    is Block.OrderedList -> items.joinToString("\n") { it.blocks.plainText() }
    is Block.CodeBlock -> code
    Block.ThematicBreak -> ""
}

@JvmName("plainTextOfBlocks")
fun List<Block>.plainText(): String = joinToString("\n") { it.plainText() }
