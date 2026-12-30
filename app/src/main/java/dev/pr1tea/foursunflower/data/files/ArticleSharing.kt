// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// Android MIME mappings for Markdown extensions vary across devices.
class ArticleShareProvider : FileProvider() {
    override fun getType(uri: Uri): String = when (ImportRules.extensionOf(uri.lastPathSegment)) {
        in ImportRules.MARKDOWN_EXTENSIONS -> "text/markdown"
        "zip" -> "application/zip"
        "4snote" -> NoteFile.MIME
        else -> super.getType(uri) ?: "application/octet-stream"
    }
}

class ArticleSharing(
    private val context: Context,
    private val storage: LibraryStorage,
    private val dao: DocumentDao,
) {
    private val files = ShareFiles(context.cacheDir)

    fun sweep() = files.sweep()

    suspend fun sendIntent(documentId: Long): Intent = withContext(Dispatchers.IO) {
        val article = checkNotNull(dao.findById(documentId))
        val copy = files.prepare(storage.resolve(article.localFileName), article.originalFileName, article.title)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.share", copy)
        Intent(Intent.ACTION_SEND).apply {
            type = context.contentResolver.getType(uri)
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newUri(context.contentResolver, copy.name, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }
}
