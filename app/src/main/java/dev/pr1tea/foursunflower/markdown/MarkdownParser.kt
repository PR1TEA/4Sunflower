// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown

import dev.pr1tea.foursunflower.markdown.model.Block

/**
 * Markdown 解析器的入口。
 *
 * 這是刻意保留的「可替換邊界」：渲染層只依賴 [Block] / [Inline] 模型，
 * 因此日後若要改用其他實作（例如完整的 CommonMark 相容解析器），
 * 只需替換此介面的實作，UI 層不必改動。
 */
fun interface MarkdownParser {

    /** 將 Markdown 原文解析為區塊序列。輸入必須是已解碼的 UTF-8 字串。 */
    fun parse(markdown: String): List<Block>
}

/**
 * 內建的第一版解析器，支援第一階段宣告的子集。
 */
object DefaultMarkdownParser : MarkdownParser {

    private val blockParser = BlockParser()

    override fun parse(markdown: String): List<Block> = blockParser.parse(markdown)
}
