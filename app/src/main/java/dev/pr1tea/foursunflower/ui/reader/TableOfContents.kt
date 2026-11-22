// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.plainText

/**
 * 目錄中的一項。[index] 是該標題在區塊清單中的位置，
 * 也就是 LazyColumn 的 item index，可直接用來捲動。
 */
data class TocEntry(
    val index: Int,
    val level: Int,
    val title: String,
)

/**
 * 由區塊清單取出目錄（只收標題）。
 */
fun List<Block>.tableOfContents(): List<TocEntry> = mapIndexedNotNull { index, block ->
    if (block !is Block.Heading) {
        null
    } else {
        TocEntry(
            index = index,
            level = block.level,
            title = block.inlines.plainText().trim(),
        )
    }
}.filter { it.title.isNotEmpty() }
