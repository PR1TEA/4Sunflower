// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.ui.reader.ReaderRoute
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.Base64
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

// A transparent 1×1 GIF, confined to instrumentation tests. No dependency on the bundled article.
internal val testPixel = Base64.getDecoder().decode("R0lGODlhAQABAIAAAAAAAP///yH5BAEAAAAALAAAAAABAAEAAAICRAEAOw==")

internal fun testArticleZip(): ByteArray {
    val article = ByteArrayOutputStream()
    ZipOutputStream(article).use { zip ->
        zip.putNextEntry(ZipEntry("article.md"))
        zip.write("# Heading\n\n![pixel](./pixel.gif)".toByteArray())
        zip.putNextEntry(ZipEntry("pixel.gif"))
        zip.write(testPixel)
        zip.putNextEntry(ZipEntry("metadata.json"))
        zip.write("""{"title":"A","author":"Ada","date":"2026","category":"Test","tags":["Tag","Tag"]}""".toByteArray())
    }
    return article.toByteArray()
}

class ArticleReaderTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun archiveDisplaysDecodedImageNotFallbackText() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "sample-test")
        val storage = LibraryStorage(directory)
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.documentDao()
            val repository = DocumentRepository(dao, storage)
            val id = runBlocking {
                val importer = DefaultImportRepository(storage, dao, "Untitled")
                (importer.import(testArticleZip().inputStream(), "test.zip", null) as ImportResult.Imported).documentId
            }
            compose.setContent { FourSunflowerTheme { ReaderRoute(id, repository, onBack = {}, onShare = {}, noteDao = db.noteDao()) } }
            val description = "pixel"
            compose.waitUntil(10_000) {
                compose.onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty()
            }
            compose.onNodeWithContentDescription(description).assertIsDisplayed()
        } finally {
            db.close()
            directory.deleteRecursively()
        }
    }
}
