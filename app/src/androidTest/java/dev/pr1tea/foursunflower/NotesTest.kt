// SPDX-License-Identifier: GPL-3.0-only
package dev.pr1tea.foursunflower

import androidx.compose.ui.test.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.text.TextRange
import androidx.compose.runtime.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.files.NoteFile
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.local.entity.Note
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.ui.reader.ReaderRoute
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.*
import org.junit.Assert.*
import java.io.File

class NotesTest {
    @get:Rule val compose = createComposeRule()
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    private val notes = db.noteDao()
    private val files = LibraryStorage(File(context.cacheDir, "notes-fixture"))
    private val importer = DefaultImportRepository(files, db.documentDao(), "Untitled")
    private val repository = DocumentRepository(db.documentDao(), files)

    private suspend fun article(text: String, name: String = "article.md") =
        (importer.import(text.byteInputStream(), name, null) as ImportResult.Imported).documentId

    @After fun close() {
        db.close()
        files.directory().deleteRecursively()
    }

    @Test fun onlyIdenticalBytesReattach() = runBlocking {
        val id = article("# Exact")
        val hash = db.documentDao().findById(id)!!.contentHash
        val note = Note(contentHash = hash, title = "Exact", body = "private")
        notes.insert(note)
        repository.deleteDocument(id)
        assertNull(notes.groups().first().single().documentId)
        article("# Exact\n")
        assertNull(notes.groups().first().single().documentId)
        val restored = article("# Exact", "renamed.md")
        assertEquals(restored, notes.groups().first().single().documentId)
        assertEquals(listOf(note), notes.observe(hash).first())
    }

    @Test fun repackingTheSameArticleDoesNotAttachItsNotes() = runBlocking {
        val bytes = testArticleZip()
        val id = (importer.import(bytes.inputStream(), "a.zip", null) as ImportResult.Imported).documentId
        val hash = db.documentDao().findById(id)!!.contentHash
        notes.insert(Note(contentHash = hash, title = "A", body = "original"))
        repository.deleteDocument(id)
        // Change only the ZIP comment, leaving the Markdown and all image entries intact.
        val changed = bytes.copyOf(bytes.size + 1)
        changed[bytes.size - 2] = 1
        changed[bytes.size] = 65
        assertTrue(importer.import(changed.inputStream(), "a.zip", null) is ImportResult.Imported)
        assertNull(notes.groups().first().single().documentId)
    }

    @Test fun roundTripAndKeepLocalEdits() = runBlocking {
        val note = Note(contentHash = "a".repeat(64), title = "🌻", path = "1.2.0",
            offset = 2, quote = "高亮", author = "读者", body = "一\n二")
        val highlight = note.copy(id = java.util.UUID.randomUUID().toString(), body = "")
        val original = listOf(note, highlight)
        val decoded = NoteFile.decode(NoteFile.encode(original).inputStream())
        assertEquals(original, decoded)
        assertTrue(note.matches("🌻高亮"))
        assertFalse(note.matches("🌻原文"))
        assertEquals(2, notes.merge(decoded))
        val edited = note.copy(body = "local")
        notes.update(edited)
        assertEquals(0, notes.merge(decoded))
        assertTrue(edited in notes.observe(note.contentHash).first())
        val markdown = java.io.ByteArrayOutputStream()
        NoteFile.markdown(original, markdown)
        assertTrue(markdown.toString("UTF-8").contains("> 高亮"))
    }

    @Test fun confirmDetachedFileBeforeImport() {
        val note = Note(contentHash = "d".repeat(64), title = "Detached", body = "memo")
        val file = dev.pr1tea.foursunflower.data.files.ShareFiles(context.cacheDir)
            .notes("test.4snote", NoteFile.encode(listOf(note)))
        val uri = androidx.core.content.FileProvider.getUriForFile(context, "${context.packageName}.share", file)
        assertEquals(NoteFile.MIME, context.contentResolver.getType(uri))
        compose.setContent {
            var open by remember { mutableStateOf(true) }
            if (open) dev.pr1tea.foursunflower.ui.notes.NoteImport(uri, notes) { open = false }
        }
        val message = context.getString(R.string.notes_unmatched)
        compose.waitUntil(5000) { compose.onAllNodesWithText(message).fetchSemanticsNodes().isNotEmpty() }
        assertTrue(runBlocking { notes.groups().first().isEmpty() })
        compose.onNode(hasText(context.getString(R.string.notes_import)) and hasClickAction()).assertIsEnabled().performClick()
        compose.waitUntil(5000) { runBlocking { notes.groups().first().isNotEmpty() } }
        assertEquals(note, runBlocking { notes.observe(note.contentHash).first().single() })
        file.parentFile!!.deleteRecursively()
    }

    @Test fun rejectMalformedFiles() {
        val n = Note(contentHash = "b".repeat(64), title = "Title", body = "text")
        for (list in listOf(listOf(n, n), listOf(n.copy(contentHash = "bad")), listOf(n.copy(body = "")))) {
            assertTrue(runCatching { NoteFile.decode(NoteFile.encode(list).inputStream()) }.isFailure)
        }
    }

    @Test fun markAndEditInReader() {
        val id = runBlocking { article("# Title\n\nHello **world**") }
        val hash = runBlocking { db.documentDao().findById(id)!!.contentHash }
        compose.setContent {
            FourSunflowerTheme {
                ReaderRoute(id, repository, onBack = {}, onShare = {}, noteDao = notes)
            }
        }
        val title = context.getString(R.string.notes_title)
        compose.waitUntil(10000) { compose.onAllNodesWithContentDescription(title).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription(title).performClick()
        compose.onNodeWithText(context.getString(R.string.notes_mark)).performClick()
        compose.onNodeWithText("Hello world").performClick()
        compose.onNode(hasText("Hello world") and SemanticsMatcher.keyIsDefined(SemanticsActions.SetSelection))
            .performTextInputSelection(TextRange(6, 11))
        compose.onNode(hasSetTextAction() and hasText(context.getString(R.string.notes_optional))).performTextInput("memo")
        compose.onNodeWithText(context.getString(R.string.action_save)).performClick()
        compose.waitUntil(5000) { runBlocking { notes.observe(hash).first().isNotEmpty() } }
        val saved = runBlocking { notes.observe(hash).first().single() }
        assertEquals("world", saved.quote)
        assertEquals(6, saved.offset)
        assertEquals("memo", saved.body)
        compose.onNodeWithContentDescription(title).performClick()
        compose.onNodeWithText("memo").performClick()
        compose.onNode(hasSetTextAction() and hasText("memo")).performTextReplacement("edited")
        compose.onNodeWithText(context.getString(R.string.action_save)).performClick()
        compose.waitUntil(5000) { runBlocking { notes.observe(hash).first().single().body == "edited" } }
        compose.onNodeWithText("edited").performClick()
        val delete = context.getString(R.string.action_delete)
        compose.onNodeWithText(delete).performScrollTo().performClick()
        compose.onAllNodesWithText(delete).onLast().performClick()
        compose.waitUntil(5000) { runBlocking { notes.observe(hash).first().isEmpty() } }
    }
}
