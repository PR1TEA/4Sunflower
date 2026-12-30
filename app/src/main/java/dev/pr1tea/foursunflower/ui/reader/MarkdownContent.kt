// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.ui.markdown.MarkdownBlock

/**
 * 文件內容區。以 [LazyColumn] 逐塊排版，讓長篇文章只量測可見範圍。
 *
 * 外層的 [SelectionContainer] 讓使用者可以選取並複製文字。
 */
@Composable
fun MarkdownContent(
    blocks: List<Block>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    listState: LazyListState = rememberLazyListState(),
) {
    SelectionContainer(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = contentPadding,
        ) {
            items(blocks.size) { index ->
                MarkdownBlock(
                    block = blocks[index],
                    path = index.toString(),
                    modifier = Modifier.padding(vertical = 4.dp),
                )
            }
        }
    }
}
