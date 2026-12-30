// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.markdown

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.markdown.model.Inline
import kotlin.math.sqrt
import dev.pr1tea.foursunflower.ui.notes.LocalNoteMarks

/**
 * 把行內節點轉成 [AnnotatedString]。
 *
 * 只做結構性樣式（粗體、斜體、等寬），顏色一律留給主題決定：
 * 連結交由 Compose 的 [LinkAnnotation.Url] 處理（系統會套用預設連結樣式與點擊行為），
 * 行內程式碼的背景色由呼叫端以 [codeStyle] 傳入。
 */
fun List<Inline>.toAnnotatedString(
    codeStyle: SpanStyle = SpanStyle(fontFamily = FontFamily.Monospace),
    appendImage: AnnotatedString.Builder.(Inline.Image) -> Unit = { append(it.fallback) },
): AnnotatedString = buildAnnotatedString {
    appendInlines(this@toAnnotatedString, codeStyle, appendImage)
}

private val Inline.Image.fallback: String
    get() = alt.ifBlank { destination.substringAfterLast('/').ifBlank { "🖼" } }

private fun AnnotatedString.Builder.appendInlines(
    inlines: List<Inline>,
    codeStyle: SpanStyle,
    appendImage: AnnotatedString.Builder.(Inline.Image) -> Unit,
) {
    inlines.forEach { inline ->
        when (inline) {
            is Inline.Text -> append(inline.text)
            is Inline.Image -> appendImage(inline)
            is Inline.Code -> withStyle(codeStyle) { append(inline.code) }
            is Inline.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                appendInlines(inline.children, codeStyle, appendImage)
            }
            is Inline.Emphasis -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInlines(inline.children, codeStyle, appendImage)
            }
            is Inline.Link -> withLink(LinkAnnotation.Url(inline.destination)) {
                appendInlines(inline.children, codeStyle, appendImage)
            }
        }
    }
}

/**
 * 渲染一串行內節點。樣式預設沿用目前的 [LocalTextStyle]，由呼叫端決定字級。
 */
@Composable
fun MarkdownInlineText(
    path: String,
    inlines: List<Inline>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    val codeStyle = SpanStyle(
        fontFamily = FontFamily.Monospace,
        background = MaterialTheme.colorScheme.surfaceVariant,
    )
    val archive = LocalImageArchive.current
    val marks = LocalNoteMarks.current

    val standalone = inlines.singleOrNull() as? Inline.Image
    if (archive != null && standalone != null) {
        BoxWithConstraints(modifier.fillMaxWidth()) {
            val width = constraints.maxWidth
            val bitmap = rememberArchiveImage(archive, standalone.destination, width, width * 3)
            if (bitmap == null) {
                Text(standalone.fallback, style = style)
            } else {
                val ratio = bitmap.height.toFloat() / bitmap.width
                Image(
                    bitmap = bitmap,
                    contentDescription = standalone.alt.ifBlank { null },
                    modifier = Modifier.fillMaxWidth().height(maxWidth * ratio.coerceAtMost(3f)),
                )
            }
        }
        return
    }

    // 同一段落中的圖文共用一個 Text，保留連結、樣式及選取範圍。
    val (text, images) = remember(inlines, codeStyle) {
        val ids = mutableMapOf<Inline.Image, String>()
        val annotated = inlines.toAnnotatedString(codeStyle) { image ->
            appendInlineContent(ids.getOrPut(image) { ids.size.toString() }, image.fallback)
        }
        annotated to ids
    }
    val marked = marks?.highlight(path, text) ?: text
    val selectable = marks?.modifier(path, text.text, modifier) ?: modifier
    if (archive == null || images.isEmpty()) {
        Text(text = marked, modifier = selectable, style = style)
        return
    }

    BoxWithConstraints(selectable) {
        val edge = minOf(maxWidth, 160.dp)
        // 同段圖片會同時留在記憶體中，共用取樣預算，重複引用只解碼一次。
        val destinations = remember(images) { images.keys.map { it.destination }.distinct() }
        val budget = sqrt(1_048_576.0 / destinations.size).toInt()
        val target = minOf(with(LocalDensity.current) { edge.roundToPx() }, budget)
        val bitmaps = destinations.associateWith { rememberArchiveImage(archive, it, target, target) }
        val content = mutableMapOf<String, InlineTextContent>()
        for ((image, id) in images) {
            // 沒有對應的 InlineTextContent 時，Compose 會直接顯示替代文字。
            val bitmap = bitmaps[image.destination] ?: continue
            val ratio = bitmap.width.toFloat() / bitmap.height
            val placeholder = with(LocalDensity.current) {
                Placeholder(
                    width = (edge * minOf(1f, ratio)).toSp(),
                    height = (edge * minOf(1f, 1f / ratio)).toSp(),
                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center,
                )
            }
            content[id] = InlineTextContent(placeholder) {
                Image(bitmap, contentDescription = null, modifier = Modifier.fillMaxSize())
            }
        }
        Text(text = marked, inlineContent = content, style = style)
    }
}
