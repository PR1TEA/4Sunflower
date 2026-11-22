// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown.model

/**
 * Markdown 的區塊節點（block）。
 *
 * 目前只涵蓋第一階段宣告的子集：標題、段落、引用、清單、程式碼區塊、分隔線。
 * 表格、圖片、巢狀清單等留待後續階段，屆時在此新增型別即可，
 * 編譯器會強制渲染層補上對應分支。
 */
sealed interface Block {

    /** ATX 標題，[level] 為 1..6（對應 `#` 到 `######`）。 */
    data class Heading(val level: Int, val inlines: List<Inline>) : Block

    /** 段落。 */
    data class Paragraph(val inlines: List<Inline>) : Block

    /** 引用區塊，內容可再含任意區塊。 */
    data class BlockQuote(val blocks: List<Block>) : Block

    /** 無序清單。 */
    data class BulletList(val items: List<ListItem>) : Block

    /** 有序清單，[start] 為起始編號。 */
    data class OrderedList(val start: Int, val items: List<ListItem>) : Block

    /** 圍欄程式碼區塊，[language] 取自 ``` 後的資訊字串，可為 null。 */
    data class CodeBlock(val language: String?, val code: String) : Block

    /** 分隔線，例如 `---`。 */
    data object ThematicBreak : Block
}

/**
 * 清單中的一項，可包含多個區塊，為日後支援巢狀結構預留。
 */
data class ListItem(val blocks: List<Block>)
