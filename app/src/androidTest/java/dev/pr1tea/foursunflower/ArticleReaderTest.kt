// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.LibraryBootstrap
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.ui.reader.ReaderRoute
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test
import java.io.File

class ArticleReaderTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun sampleDisplaysDecodedImageNotFallbackText() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val directory = File(context.cacheDir, "sample-test")
        val storage = LibraryStorage(directory)
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.documentDao()
            val repository = DocumentRepository(dao, storage)
            val id = runBlocking {
                LibraryBootstrap(context, dao, DefaultImportRepository(storage, dao, "Untitled")).seedIfEmpty()
                dao.findByHash(dao.allLocalFileNames().single().substringBefore('.'))!!.id
            }
            compose.setContent { FourSunflowerTheme { ReaderRoute(id, repository, onBack = {}) } }
            val description = "Sunflowers · 向日葵 · ひまわり"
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
