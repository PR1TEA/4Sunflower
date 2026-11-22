// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.markdown

import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import dev.pr1tea.foursunflower.markdown.model.Inline

/**
 * 把行內節點轉成 [AnnotatedString]。
 *
 * 只做結構性樣式（粗體、斜體、等寬），顏色一律留給主題決定：
 * 連結交由 Compose 的 [LinkAnnotation.Url] 處理（系統會套用預設連結樣式與點擊行為），
 * 行內程式碼的背景色由呼叫端以 [codeStyle] 傳入。
 */
fun List<Inline>.toAnnotatedString(
    codeStyle: SpanStyle = SpanStyle(fontFamily = FontFamily.Monospace),
): AnnotatedString = buildAnnotatedString {
    appendInlines(this@toAnnotatedString, codeStyle)
}

private fun AnnotatedString.Builder.appendInlines(inlines: List<Inline>, codeStyle: SpanStyle) {
    inlines.forEach { inline ->
        when (inline) {
            is Inline.Text -> append(inline.text)
            is Inline.Code -> withStyle(codeStyle) { append(inline.code) }
            is Inline.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                appendInlines(inline.children, codeStyle)
            }
            is Inline.Emphasis -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                appendInlines(inline.children, codeStyle)
            }
            is Inline.Link -> withLink(LinkAnnotation.Url(inline.destination)) {
                appendInlines(inline.children, codeStyle)
            }
        }
    }
}

/**
 * 渲染一串行內節點。樣式預設沿用目前的 [LocalTextStyle]，由呼叫端決定字級。
 */
@Composable
fun MarkdownInlineText(
    inlines: List<Inline>,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
) {
    val codeStyle = SpanStyle(
        fontFamily = FontFamily.Monospace,
        background = MaterialTheme.colorScheme.surfaceVariant,
    )
    Text(
        text = inlines.toAnnotatedString(codeStyle),
        modifier = modifier,
        style = style,
    )
}
