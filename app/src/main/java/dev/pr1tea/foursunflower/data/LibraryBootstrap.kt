// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data

import android.content.Context
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.domain.repository.ImportRepository
import kotlinx.coroutines.flow.first
import java.io.ByteArrayInputStream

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

        val bytes = context.resources
            .openRawResource(R.raw.sample_tech_stack)
            .use { it.readBytes() }

        importRepository.import(
            stream = ByteArrayInputStream(bytes),
            displayName = context.getString(R.string.seed_document_file_name),
            mimeType = "text/markdown",
        )
    }
}
