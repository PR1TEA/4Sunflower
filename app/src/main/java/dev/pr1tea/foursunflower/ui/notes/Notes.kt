// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.ui.notes

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.OpenDocument
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.local.entity.Note

@Composable
fun NotesHome(dao: NoteDao, onOpen: (Long) -> Unit, onImport: (android.net.Uri) -> Unit) {
    val groups by remember(dao) { dao.groups() }.collectAsState(emptyList())
    var selected by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(OpenDocument()) { it?.let(onImport) }
    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp)) {
        item {
            Text(stringResource(R.string.notes_title), style = MaterialTheme.typography.headlineMedium)
            OutlinedButton(onClick = { picker.launch(arrayOf("*/*")) }, modifier = Modifier.padding(vertical = 12.dp)) {
                Text(stringResource(R.string.notes_import))
            }
        }
        if (groups.isEmpty()) item { Text(stringResource(R.string.notes_hint)) }
        items(groups, key = { it.contentHash }) { group ->
            ListItem(
                modifier = Modifier.clickable { selected = group.contentHash },
                headlineContent = { Text(group.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
                supportingContent = {
                    val status = if (group.documentId == null) stringResource(R.string.notes_detached) else ""
                    Text(listOf(status, group.contentHash.take(12)).filter { it.isNotEmpty() }.joinToString(" · "))
                },
                trailingContent = { Text(group.count.toString()) },
            )
            HorizontalDivider()
        }
    }
    LaunchedEffect(groups) {
        if (groups.none { it.contentHash == selected }) selected = null
    }
    groups.find { it.contentHash == selected }?.let { group ->
        val notes by remember(group.contentHash) { dao.observe(group.contentHash) }.collectAsState(emptyList())
        NotesSheet(
            dao, group.contentHash, group.title, notes, onDismiss = { selected = null },
            onOpen = group.documentId?.let { id -> { selected = null; onOpen(id) } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesSheet(
    dao: NoteDao,
    hash: String,
    title: String,
    notes: List<Note>,
    onDismiss: () -> Unit,
    onSelect: (() -> Unit)? = null,
    onJump: ((Note) -> Unit)? = null,
    onOpen: (() -> Unit)? = null,
) {
    var editing by remember { mutableStateOf<Note?>(null) }
    var general by remember { mutableStateOf(false) }
    var exporting by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(emptySet<String>()) }
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 20.dp)) {
            Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleLarge)
            if (exporting) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        selected = if (selected.size == notes.size) emptySet() else notes.map { it.id }.toSet()
                    }) { Text(stringResource(R.string.notes_all)) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { exporting = false }) { Text(stringResource(R.string.action_cancel)) }
                }
                NoteExport(notes.filter { it.id in selected })
            } else {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    if (onSelect != null) {
                        TextButton(onClick = onSelect) { Text(stringResource(R.string.notes_mark)) }
                    }
                    if (onOpen != null) {
                        TextButton(onClick = onOpen) { Text(stringResource(R.string.notes_open)) }
                    }
                    TextButton(onClick = { general = true }) { Text(stringResource(R.string.notes_general)) }
                    if (notes.isNotEmpty()) {
                        TextButton(onClick = { exporting = true }) { Text(stringResource(R.string.notes_export)) }
                    }
                }
            }
            if (notes.isEmpty()) Text(stringResource(R.string.notes_hint), modifier = Modifier.padding(vertical = 16.dp))
            LazyColumn(Modifier.weight(1f, fill = false)) {
                items(notes, key = { it.id }) { note ->
                    val toggle = {
                        selected = if (note.id in selected) selected - note.id else selected + note.id
                    }
                    HorizontalDivider()
                    Row(Modifier.fillMaxWidth().clickable {
                        if (exporting) toggle() else editing = note
                    }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (exporting) Checkbox(note.id in selected, onCheckedChange = { toggle() })
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (note.quote.isNotEmpty()) Text(
                                note.quote, color = MaterialTheme.colorScheme.primary,
                                maxLines = 3, overflow = TextOverflow.Ellipsis,
                            )
                            if (note.body.isNotBlank()) Text(note.body, maxLines = 4, overflow = TextOverflow.Ellipsis)
                            if (note.author.isNotBlank()) Text(note.author, style = MaterialTheme.typography.labelSmall)
                        }
                        if (!exporting && onJump != null && note.path.isNotEmpty()) {
                            TextButton(onClick = { onJump(note) }) { Text(stringResource(R.string.notes_jump)) }
                        }
                    }
                }
            }
        }
    }
    if (general || editing != null) {
        NoteEditor(dao, hash, title, existing = editing) { editing = null; general = false }
    }
}
