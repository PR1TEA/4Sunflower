// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.ui.notes

import androidx.compose.foundation.clickable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import dev.pr1tea.foursunflower.data.local.entity.Note

data class Passage(val path: String, val text: String)

class NoteMarks(
    private val byPath: Map<String, List<Note>>,
    private val select: ((Passage) -> Unit)?,
    private val edit: (Note) -> Unit,
) {
    fun modifier(path: String, text: String, base: Modifier): Modifier =
        if (select == null || text.isBlank()) base else base.clickable { select(Passage(path, text)) }

    fun highlight(path: String, text: AnnotatedString): AnnotatedString {
        val notes = byPath[path] ?: return text
        return buildAnnotatedString {
            append(text)
            for (note in notes) {
                if (!note.matches(text.text)) continue
                val start = note.offset
                val end = start + note.quote.length
                val color = if (note.body.isBlank()) Color(0x66FFBF00) else Color(0x664CBFA5)
                addStyle(SpanStyle(background = color), start, end)
                // Keep Markdown links operable, including when a quote spans a link.
                if (select == null && text.getLinkAnnotations(start, end).isEmpty()) {
                    addLink(LinkAnnotation.Clickable(note.id) { edit(note) }, start, end)
                }
            }
        }
    }
}

val LocalNoteMarks = compositionLocalOf<NoteMarks?> { null }
