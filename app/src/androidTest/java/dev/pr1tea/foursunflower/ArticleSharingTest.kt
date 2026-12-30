// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Process
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.data.files.ArticleSharing
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.domain.model.ImportResult
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import java.io.File
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.TimeUnit

class ArticleSharingTest {
    @get:Rule val compose = createAndroidComposeRule<ComponentActivity>()

    @Test fun markdown() = verify("阅读 笔记.md", "text/markdown", "# 你好\r\n".toByteArray())
    @Test fun archive() = verify("图文.zip", "application/zip", testArticleZip())

    private fun verify(name: String, mime: String, bytes: ByteArray) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val directory = File(context.cacheDir, "test-share-library")
        val storage = LibraryStorage(directory)
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        try {
            val dao = db.documentDao()
            val send = runBlocking {
                val importer = DefaultImportRepository(storage, dao, "Untitled")
                val imported = importer.import(bytes.inputStream(), name, mime) as ImportResult.Imported
                ArticleSharing(context, storage, dao).sendIntent(imported.documentId)
            }
            assertEquals(Intent.ACTION_SEND, send.action)
            assertEquals(mime, send.type)
            val uri = checkNotNull(send.clipData?.getItemAt(0)?.uri)
            assertEquals("content", uri.scheme)
            assertEquals(name, uri.lastPathSegment)
            assertFalse(send.hasExtra(Intent.EXTRA_TEXT))
            val results = ArrayBlockingQueue<ActivityResult>(1)
            compose.runOnUiThread {
                val launcher = compose.activity.activityResultRegistry.register(
                    "probe", ActivityResultContracts.StartActivityForResult(),
                ) { results.add(it) }
                launcher.launch(send.setClassName(instrumentation.context.packageName, ShareProbeActivity::class.java.name))
            }
            val result = checkNotNull(results.poll(15, TimeUnit.SECONDS))
            val data = checkNotNull(result.data)
            assertEquals(data.getStringExtra("error"), Activity.RESULT_OK, result.resultCode)
            assertNotEquals(Process.myUid(), data.getIntExtra("uid", Process.myUid()))
            assertEquals(PackageManager.PERMISSION_DENIED, data.getIntExtra("write", 0))
            assertEquals(name, data.getStringExtra("name"))
            assertEquals(mime, data.getStringExtra("type"))
            assertArrayEquals(bytes, data.getByteArrayExtra("bytes"))
        } finally {
            db.close()
            directory.deleteRecursively()
        }
    }
}
