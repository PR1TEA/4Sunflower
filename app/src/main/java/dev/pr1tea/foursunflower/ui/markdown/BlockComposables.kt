// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.markdown

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.ListItem

/**
 * 單一區塊的渲染分派。新增 [Block] 型別時，這裡的 `when` 會因不窮盡而編譯失敗，
 * 藉此強制補上對應的渲染分支。
 */
@Composable
fun MarkdownBlock(block: Block, modifier: Modifier = Modifier) {
    when (block) {
        is Block.Heading -> MarkdownInlineText(
            inlines = block.inlines,
            modifier = modifier,
            style = headingStyle(block.level),
        )

        is Block.Paragraph -> MarkdownInlineText(
            inlines = block.inlines,
            modifier = modifier,
            style = MaterialTheme.typography.bodyLarge,
        )

        is Block.BlockQuote -> Column(modifier = modifier.padding(start = QUOTE_INDENT)) {
            block.blocks.forEach { child -> MarkdownBlock(child, Modifier.padding(vertical = BLOCK_GAP)) }
        }

        is Block.BulletList -> Column(modifier = modifier) {
            block.items.forEach { item -> ListItemRow(marker = "•", item = item) }
        }

        is Block.OrderedList -> Column(modifier = modifier) {
            block.items.forEachIndexed { position, item ->
                ListItemRow(marker = "${block.start + position}.", item = item)
            }
        }

        is Block.CodeBlock -> CodeBlockContent(block = block, modifier = modifier)

        Block.ThematicBreak -> HorizontalDivider(modifier = modifier.padding(vertical = BLOCK_GAP))
    }
}

@Composable
private fun ListItemRow(marker: String, item: ListItem, modifier: Modifier = Modifier) {
    Row(modifier = modifier.fillMaxWidth()) {
        Text(
            text = marker,
            modifier = Modifier.padding(end = MARKER_GAP),
            style = MaterialTheme.typography.bodyLarge,
        )
        Column(modifier = Modifier.weight(1f)) {
            item.blocks.forEach { child -> MarkdownBlock(child) }
        }
    }
}

@Composable
private fun CodeBlockContent(block: Block.CodeBlock, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = block.code,
            modifier = Modifier
                .padding(CODE_PADDING)
                .horizontalScroll(rememberScrollState()),
            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace),
        )
    }
}

@Composable
private fun headingStyle(level: Int): TextStyle = when (level) {
    1 -> MaterialTheme.typography.headlineLarge
    2 -> MaterialTheme.typography.headlineMedium
    3 -> MaterialTheme.typography.headlineSmall
    4 -> MaterialTheme.typography.titleLarge
    5 -> MaterialTheme.typography.titleMedium
    else -> MaterialTheme.typography.titleSmall
}

private val BLOCK_GAP = 4.dp
private val QUOTE_INDENT = 12.dp
private val MARKER_GAP = 8.dp
private val CODE_PADDING = 12.dp
