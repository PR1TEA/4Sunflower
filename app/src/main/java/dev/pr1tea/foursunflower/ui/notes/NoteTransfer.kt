// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower.ui.notes

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.files.NoteFile
import dev.pr1tea.foursunflower.data.files.ShareFiles
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.local.entity.Note
import kotlinx.coroutines.*

private fun Context.message(message: String) {
    mainExecutor.execute { Toast.makeText(this, message, Toast.LENGTH_LONG).show() }
}

private fun CoroutineScope.transfer(context: Context, action: suspend () -> Unit) = launch {
    try {
        action()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        context.message(context.getString(R.string.notes_error))
    }
}

@Composable
fun NoteImport(uri: Uri, dao: NoteDao, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var notes by remember(uri) { mutableStateOf(emptyList<Note>()) }
    var busy by remember(uri) { mutableStateOf(false) }
    LaunchedEffect(uri) {
        try {
            notes = withContext(Dispatchers.IO) {
                checkNotNull(context.contentResolver.openInputStream(uri)).use(NoteFile::decode)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            context.message(context.getString(R.string.notes_error))
            onDismiss()
        }
    }
    val first = notes.firstOrNull() ?: return
    val matched by remember(first.contentHash) { dao.matched(first.contentHash) }.collectAsState(null)
    if (matched == null) return
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.notes_import)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(first.title, maxLines = 3)
                Text(first.contentHash.take(16), style = MaterialTheme.typography.labelSmall)
                Text(stringResource(if (matched == true) R.string.notes_matched else R.string.notes_unmatched))
                Text(stringResource(R.string.notes_merge, notes.size))
            }
        },
        confirmButton = {
            Button(enabled = !busy, onClick = {
                busy = true
                scope.transfer(context) {
                    try {
                        val added = dao.merge(notes)
                        context.message(context.getString(R.string.notes_added, added, notes.size - added))
                        onDismiss()
                    } finally { busy = false }
                }
            }) { Text(stringResource(R.string.notes_import)) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) } },
    )
}

@Composable
fun NoteExport(notes: List<Note>) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val stem = notes.firstOrNull()?.title.orEmpty().replace(Regex("""[\\/:*?"<>|\p{Cc}]"""), "_")
        .take(50).trim('.', ' ').ifBlank { "notes" }
    fun save(uri: Uri?, markdown: Boolean) {
        if (uri == null) return
        scope.transfer(context) {
            withContext(Dispatchers.IO) {
                check(notes.isNotEmpty())
                val encoded = if (markdown) null else NoteFile.encode(notes)
                checkNotNull(context.contentResolver.openOutputStream(uri, "wt")).use { out ->
                    if (encoded == null) NoteFile.markdown(notes, out) else out.write(encoded)
                }
            }
            context.message(context.getString(R.string.notes_saved))
        }
    }
    val json = rememberLauncherForActivityResult(CreateDocument(NoteFile.MIME)) { save(it, false) }
    val md = rememberLauncherForActivityResult(CreateDocument("text/markdown")) { save(it, true) }
    val enabled = notes.isNotEmpty()
    Text(stringResource(R.string.notes_selected, notes.size), style = MaterialTheme.typography.labelMedium)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        TextButton(enabled = enabled, onClick = { json.launch("$stem.4snote") }) { Text(".4snote") }
        TextButton(enabled = enabled, onClick = { md.launch("$stem.md") }) { Text("Markdown") }
        TextButton(enabled = enabled, onClick = {
            scope.transfer(context) {
                val uri = withContext(Dispatchers.IO) {
                    val file = ShareFiles(context.cacheDir).notes("$stem.4snote", NoteFile.encode(notes))
                    FileProvider.getUriForFile(context, "${context.packageName}.share", file)
                }
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = NoteFile.MIME
                    putExtra(Intent.EXTRA_STREAM, uri)
                    clipData = ClipData.newRawUri(stem, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(send, context.getString(R.string.notes_share))
                val self = android.content.ComponentName(context, dev.pr1tea.foursunflower.MainActivity::class.java)
                chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, arrayOf(self))
                context.startActivity(chooser)
            }
        }) { Text(stringResource(R.string.notes_share)) }
    }
}
