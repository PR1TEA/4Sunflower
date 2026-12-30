// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.ui.notes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.files.NoteFile
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.local.entity.Note
import kotlinx.coroutines.launch

@Composable
fun NoteEditor(
    dao: NoteDao,
    hash: String,
    title: String,
    existing: Note? = null,
    passage: Passage? = null,
    onDismiss: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var body by rememberSaveable { mutableStateOf(existing?.body.orEmpty()) }
    var author by rememberSaveable { mutableStateOf(existing?.author.orEmpty()) }
    var confirm by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val text = passage?.text.orEmpty()
    var field by remember { mutableStateOf(TextFieldValue(text, TextRange(0, text.length))) }
    // A read-only field collapses its selection on blur. Keep the last explicit range
    // when the reader moves focus to the comment or author field.
    var range by remember { mutableStateOf(field.selection) }
    val start = range.min
    val quote = existing?.quote ?: text.substring(start, range.max)
    val anchored = passage != null || existing?.path?.isNotEmpty() == true
    val valid = if (anchored) quote.isNotBlank() && quote.length <= NoteFile.MAX_TEXT else body.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(if (anchored) R.string.notes_edit else R.string.notes_general)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (passage != null) {
                    Text(stringResource(R.string.notes_select), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = field, readOnly = true,
                        onValueChange = {
                            field = it
                            if (!it.selection.collapsed) range = it.selection
                        },
                        maxLines = 5, modifier = Modifier.fillMaxWidth(),
                    )
                    if (valid && quote != text) {
                        Text(quote, maxLines = 2, color = MaterialTheme.colorScheme.primary)
                    }
                    if (!valid) Text(stringResource(R.string.notes_range), color = MaterialTheme.colorScheme.error)
                } else if (anchored) {
                    Text(quote, modifier = Modifier.heightIn(max = 160.dp).verticalScroll(rememberScrollState()),
                        style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                }
                OutlinedTextField(
                    value = body, onValueChange = { if (it.length <= NoteFile.MAX_TEXT) body = it },
                    label = { Text(stringResource(if (anchored) R.string.notes_optional else R.string.notes_general)) },
                    minLines = 2, maxLines = 6, modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = author, onValueChange = { if (it.length <= 80) author = it },
                    label = { Text(stringResource(R.string.notes_author)) }, singleLine = true,
                )
                if (existing != null) {
                    TextButton(onClick = { confirm = true }) {
                        Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
        confirmButton = {
            Button(enabled = valid && !busy, onClick = {
                busy = true
                scope.launch {
                    if (existing == null) {
                        dao.insert(Note(
                            contentHash = hash, title = title.take(1024), path = passage?.path.orEmpty(),
                            offset = start, quote = quote, body = body, author = author.trim(),
                        ))
                    } else {
                        dao.update(existing.copy(body = body, author = author.trim(), updatedAt = System.currentTimeMillis()))
                    }
                    onDismiss()
                }
            }) { Text(stringResource(if (body.isBlank() && anchored) R.string.notes_highlight else R.string.action_save)) }
        },
    )
    if (confirm && existing != null) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text(stringResource(R.string.notes_delete)) },
            confirmButton = {
                TextButton(onClick = { scope.launch { dao.delete(existing); onDismiss() } }) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.action_cancel)) } },
        )
    }
}
