// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data

import android.content.Context
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.domain.repository.ImportRepository
import kotlinx.coroutines.flow.first
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/**
 * 首次啟動的初始化。
 *
 * 目前只做一件事：書庫為空時，把內建的技術棧說明匯入書庫。
 * 因為匯入會走 SHA-256 去重，即使重複執行也只會有一份。
 */
class LibraryBootstrap(
    private val context: Context,
    private val documentDao: DocumentDao,
    private val importRepository: ImportRepository,
) {

    suspend fun seedIfEmpty() {
        if (documentDao.observeCount().first() > 0) return

        // Use the same import path as user articles, without writing a second ZIP to disk.
        val bytes = ByteArrayOutputStream()
        ZipOutputStream(bytes).use { zip ->
            fun add(name: String, resource: Int) {
                zip.putNextEntry(ZipEntry(name).apply { time = 0L })
                context.resources.openRawResource(resource).use { it.copyTo(zip) }
                zip.closeEntry()
            }
            add("article.md", R.raw.sample_tech_stack)
            add("metadata.json", R.raw.sample_metadata)
            add("sunflower.png", R.raw.sample_sunflower)
        }

        importRepository.import(
            stream = bytes.toByteArray().inputStream(),
            displayName = context.getString(R.string.seed_document_file_name),
            mimeType = "application/zip",
        )
    }
}
