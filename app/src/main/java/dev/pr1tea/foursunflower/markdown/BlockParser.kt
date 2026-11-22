// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown

import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.markdown.model.ListItem

/**
 * 區塊層解析：逐行掃描，把文字切成段落、標題、清單等結構。
 *
 * 刻意保持單趟、無遞迴回溯的簡單做法；巢狀清單、setext 標題、
 * 縮排程式碼區塊等都不在此版範圍內。
 */
internal class BlockParser {

    private val inlineParser = InlineParser()

    fun parse(markdown: String): List<Block> {
        val lines = markdown
            .replace("\r\n", "\n")
            .replace('\r', '\n')
            .split('\n')
        return parseLines(lines)
    }

    private fun parseLines(lines: List<String>): List<Block> {
        val blocks = mutableListOf<Block>()
        var index = 0

        while (index < lines.size) {
            val line = lines[index]

            when {
                line.isBlank() -> index++

                FENCE.containsMatchIn(line) -> index = parseFence(lines, index, blocks)

                HEADING.containsMatchIn(line) -> {
                    blocks += parseHeading(line)
                    index++
                }

                THEMATIC_BREAK.matches(line) -> {
                    blocks += Block.ThematicBreak
                    index++
                }

                QUOTE.containsMatchIn(line) -> index = parseQuote(lines, index, blocks)

                BULLET.containsMatchIn(line) -> index = parseBulletList(lines, index, blocks)

                ORDERED.containsMatchIn(line) -> index = parseOrderedList(lines, index, blocks)

                else -> index = parseParagraph(lines, index, blocks)
            }
        }

        return blocks
    }

    private fun parseHeading(line: String): Block.Heading {
        val match = HEADING.find(line) ?: return Block.Heading(1, emptyList())
        val level = match.groupValues[1].length.coerceIn(1, 6)
        val raw = match.groupValues[2].trim()
        // 移除結尾的 closing sequence，例如 `## 標題 ##` 尾端的 `##`
        val text = raw.replace(TRAILING_HASHES, "").trim()
        return Block.Heading(level, inlineParser.parse(text))
    }

    private fun parseFence(lines: List<String>, start: Int, blocks: MutableList<Block>): Int {
        val line = lines[start]
        val match = FENCE.find(line) ?: return start + 1
        val fence = match.groupValues[1]
        val fenceChar = fence.first()
        val language = match.groupValues[2].trim().ifBlank { null }

        val code = mutableListOf<String>()
        var index = start + 1
        while (index < lines.size && !isClosingFence(lines[index], fenceChar, fence.length)) {
            code += lines[index]
            index++
        }
        // 有閉合圍欄就跳過它；沒有則視為到文件結尾
        if (index < lines.size) index++

        blocks += Block.CodeBlock(language = language, code = code.joinToString("\n"))
        return index
    }

    private fun isClosingFence(line: String, fenceChar: Char, minLength: Int): Boolean {
        val trimmed = line.trim()
        return trimmed.length >= minLength && trimmed.all { it == fenceChar }
    }

    private fun parseQuote(lines: List<String>, start: Int, blocks: MutableList<Block>): Int {
        val quoted = mutableListOf<String>()
        var index = start
        while (index < lines.size) {
            val match = QUOTE.find(lines[index]) ?: break
            quoted += match.groupValues[1]
            index++
        }
        blocks += Block.BlockQuote(parseLines(quoted))
        return index
    }

    private fun parseBulletList(lines: List<String>, start: Int, blocks: MutableList<Block>): Int {
        val items = mutableListOf<ListItem>()
        var index = start
        while (index < lines.size) {
            val match = BULLET.find(lines[index]) ?: break
            val content = mutableListOf(match.groupValues[1])
            index++
            // 續行：縮排且不是新的清單項
            while (index < lines.size && isContinuation(lines[index])) {
                content += lines[index].trim()
                index++
            }
            items += ListItem(paragraphOf(content))
        }
        blocks += Block.BulletList(items)
        return index
    }

    private fun parseOrderedList(lines: List<String>, start: Int, blocks: MutableList<Block>): Int {
        val items = mutableListOf<ListItem>()
        var startNumber = 1
        var index = start
        var first = true
        while (index < lines.size) {
            val match = ORDERED.find(lines[index]) ?: break
            if (first) {
                startNumber = match.groupValues[1].toIntOrNull() ?: 1
                first = false
            }
            val content = mutableListOf(match.groupValues[2])
            index++
            while (index < lines.size && isContinuation(lines[index])) {
                content += lines[index].trim()
                index++
            }
            items += ListItem(paragraphOf(content))
        }
        blocks += Block.OrderedList(start = startNumber, items = items)
        return index
    }

    private fun paragraphOf(lines: List<String>): List<Block> {
        val text = lines.filter { it.isNotBlank() }.joinToString(" ").trim()
        return if (text.isEmpty()) emptyList() else listOf(Block.Paragraph(inlineParser.parse(text)))
    }

    private fun isContinuation(line: String): Boolean {
        if (line.isBlank()) return false
        if (!line.startsWith(" ") && !line.startsWith("\t")) return false
        return !BULLET.containsMatchIn(line) && !ORDERED.containsMatchIn(line)
    }

    private fun parseParagraph(lines: List<String>, start: Int, blocks: MutableList<Block>): Int {
        val collected = mutableListOf<String>()
        var index = start
        while (index < lines.size && lines[index].isNotBlank() && !startsBlock(lines[index])) {
            collected += lines[index].trim()
            index++
        }
        // 段落內的軟換行先以空白相接（CommonMark 的 softbreak 語意）
        blocks += Block.Paragraph(inlineParser.parse(collected.joinToString(" ")))
        return index
    }

    private fun startsBlock(line: String): Boolean =
        FENCE.containsMatchIn(line) ||
            HEADING.containsMatchIn(line) ||
            THEMATIC_BREAK.matches(line) ||
            QUOTE.containsMatchIn(line) ||
            BULLET.containsMatchIn(line) ||
            ORDERED.containsMatchIn(line)

    private companion object {
        val FENCE = Regex("""^ {0,3}(`{3,}|~{3,})(.*)$""")
        val HEADING = Regex("""^ {0,3}(#{1,6})(?:[ \t]+(.*))?$""")
        val THEMATIC_BREAK = Regex("""^ {0,3}(?:(?:-[ \t]*){3,}|(?:\*[ \t]*){3,}|(?:_[ \t]*){3,})$""")
        val QUOTE = Regex("""^ {0,3}>[ \t]?(.*)$""")
        val BULLET = Regex("""^ {0,3}[-*+][ \t]+(.*)$""")
        val ORDERED = Regex("""^ {0,3}(\d{1,9})[.)][ \t]+(.*)$""")
        val TRAILING_HASHES = Regex("""[ \t]+#+[ \t]*$""")
    }
}
