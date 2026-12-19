// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown

import dev.pr1tea.foursunflower.markdown.model.Inline
import dev.pr1tea.foursunflower.markdown.model.plainText

/**
 * 行內層解析：處理粗體、斜體、行內程式碼、連結、圖片與反斜線轉義。
 *
 * 作法是單趟掃描加遞迴下降，不支援完整的 CommonMark 分隔符號配對規則；
 * 無法配對的分隔符號一律視為普通文字，藉此避免產生突兀的殘留符號。
 */
internal class InlineParser {

    fun parse(text: String): List<Inline> {
        if (text.isEmpty()) return emptyList()
        val nodes = mutableListOf<Inline>()
        parseRange(text, 0, text.length, nodes)
        return mergeAdjacentText(nodes)
    }

    private fun parseRange(text: String, start: Int, end: Int, out: MutableList<Inline>) {
        val literal = StringBuilder()
        var index = start

        while (index < end) {
            when (val ch = text[index]) {
                '\\' -> {
                    val next = text.getOrNull(index + 1)
                    if (index + 1 < end && next != null && next in ESCAPABLE) {
                        literal.append(next)
                        index += 2
                    } else {
                        literal.append(ch)
                        index++
                    }
                }

                '`' -> {
                    val openRun = runLength(text, index, end, '`')
                    val close = findRun(text, index + openRun, end, '`', openRun)
                    if (close < 0) {
                        literal.append(ch)
                        index++
                    } else {
                        flush(literal, out)
                        val code = text.substring(index + openRun, close).trim().replace('\n', ' ')
                        out += Inline.Code(code)
                        index = close + openRun
                    }
                }

                '*', '_' -> {
                    val consumed = emphasis(text, index, end, ch, out) { flush(literal, out) }
                    if (consumed < 0) {
                        literal.append(ch)
                        index++
                    } else {
                        index = consumed
                    }
                }

                '[', '!' -> {
                    val image = ch == '!'
                    val open = if (image) index + 1 else index
                    val consumed = if (open < end && text[open] == '[') {
                        link(text, open, end, image, out) { flush(literal, out) }
                    } else -1
                    if (consumed < 0) {
                        literal.append(ch)
                        index++
                    } else {
                        index = consumed
                    }
                }

                else -> {
                    literal.append(ch)
                    index++
                }
            }
        }

        flush(literal, out)
    }

    /** 回傳處理完之後應繼續掃描的位置；-1 表示無法配對，交給呼叫端當作普通文字。 */
    private fun emphasis(
        text: String,
        open: Int,
        end: Int,
        marker: Char,
        out: MutableList<Inline>,
        flush: () -> Unit,
    ): Int {
        // `_` 出現在單字中間時（例如 snake_case）不視為強調
        if (marker == '_' && open > 0 && text[open - 1].isLetterOrDigit()) return -1

        val run = runLength(text, open, end, marker)

        if (run >= 2) {
            val close = findDouble(text, open + 2, end, marker)
            if (close < 0 || close == open + 2) return -1
            flush()
            val inner = mutableListOf<Inline>()
            parseRange(text, open + 2, close, inner)
            out += Inline.Strong(mergeAdjacentText(inner))
            return close + 2
        }

        val close = findSingle(text, open + 1, end, marker)
        if (close < 0 || close == open + 1) return -1
        flush()
        val inner = mutableListOf<Inline>()
        parseRange(text, open + 1, close, inner)
        out += Inline.Emphasis(mergeAdjacentText(inner))
        return close + 1
    }

    /** 回傳處理完之後應繼續掃描的位置；-1 表示不是合法連結。 */
    private fun link(
        text: String,
        open: Int,
        end: Int,
        image: Boolean,
        out: MutableList<Inline>,
        flush: () -> Unit,
    ): Int {
        var depth = 0
        var closingBracket = -1
        var index = open
        while (index < end) {
            when (text[index]) {
                '\\' -> index++
                '[' -> depth++
                ']' -> {
                    depth--
                    if (depth == 0) {
                        closingBracket = index
                        break
                    }
                }
            }
            index++
        }

        if (closingBracket < 0) return -1
        if (closingBracket + 1 >= end || text[closingBracket + 1] != '(') return -1

        var parenDepth = 1
        var closingParen = -1
        index = closingBracket + 2
        while (index < end) {
            when (text[index]) {
                '\\' -> index++
                '(' -> parenDepth++
                ')' -> {
                    parenDepth--
                    if (parenDepth == 0) {
                        closingParen = index
                        break
                    }
                }
            }
            index++
        }

        if (closingParen < 0) return -1

        val destination = text.substring(closingBracket + 2, closingParen).trim()
        val label = mutableListOf<Inline>()
        parseRange(text, open + 1, closingBracket, label)

        flush()
        out += if (image) {
            Inline.Image(destination = imageDestination(destination), alt = label.plainText())
        } else {
            Inline.Link(destination = destination, children = mergeAdjacentText(label))
        }
        return closingParen + 1
    }

    private fun imageDestination(raw: String): String {
        // 圖片標題不是檔名的一部分；角括號可包住含空格的路徑。
        val path = raw.replace(IMAGE_TITLE, "").removeSurrounding("<", ">")
        return path.replace("\\(", "(").replace("\\)", ")")
    }

    private fun flush(literal: StringBuilder, out: MutableList<Inline>) {
        if (literal.isEmpty()) return
        out += Inline.Text(literal.toString())
        literal.clear()
    }

    private fun mergeAdjacentText(nodes: List<Inline>): List<Inline> {
        val merged = mutableListOf<Inline>()
        for (node in nodes) {
            val last = merged.lastOrNull()
            when {
                node is Inline.Text && node.text.isEmpty() -> Unit
                node is Inline.Text && last is Inline.Text ->
                    merged[merged.lastIndex] = Inline.Text(last.text + node.text)
                else -> merged += node
            }
        }
        return merged
    }

    private fun runLength(text: String, from: Int, end: Int, marker: Char): Int {
        var index = from
        while (index < end && text[index] == marker) index++
        return index - from
    }

    private fun findRun(text: String, from: Int, end: Int, marker: Char, length: Int): Int {
        var index = from
        while (index < end) {
            if (text[index] == marker) {
                val run = runLength(text, index, end, marker)
                if (run == length) return index
                index += run
            } else {
                index++
            }
        }
        return -1
    }

    private fun findDouble(text: String, from: Int, end: Int, marker: Char): Int {
        var index = from
        while (index + 1 < end) {
            if (text[index] == marker && text[index + 1] == marker) return index
            index++
        }
        return -1
    }

    private fun findSingle(text: String, from: Int, end: Int, marker: Char): Int {
        var index = from
        while (index < end) {
            if (text[index] == marker) {
                val partOfRun = (index + 1 < end && text[index + 1] == marker) ||
                    (index > from && text[index - 1] == marker)
                if (!partOfRun) return index
            }
            index++
        }
        return -1
    }

    private companion object {
        val IMAGE_TITLE = Regex("""\s+(?:"[^"]*"|'[^']*'|\([^()]*\))$""")
        val ESCAPABLE = "\\`*_{}[]()#+-.!>~|".toSet()
    }
}
