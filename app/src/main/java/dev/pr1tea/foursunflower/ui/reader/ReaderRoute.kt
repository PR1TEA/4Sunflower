// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.domain.model.ReaderDocument
import dev.pr1tea.foursunflower.domain.model.ReaderFontSize
import dev.pr1tea.foursunflower.domain.model.ReaderLineSpacing

/**
 * 由 documentId 載入內容，載入完成後交給 [ReaderScreen]。
 *
 * 檔案讀取與 Markdown 解析都在這裡發生，畫面本身只負責顯示。
 */
@Composable
fun ReaderRoute(
    documentId: Long,
    repository: DocumentRepository,
    onBack: () -> Unit,
    onShare: () -> Unit,
    noteDao: NoteDao,
    modifier: Modifier = Modifier,
    fontSize: ReaderFontSize = ReaderFontSize.Normal,
    lineSpacing: ReaderLineSpacing = ReaderLineSpacing.Normal,
    initialItemIndex: Int = 0,
    onProgressChange: (Int) -> Unit = {},
) {
    var document by remember(documentId) { mutableStateOf<ReaderDocument?>(null) }
    var failed by remember(documentId) { mutableStateOf(false) }

    LaunchedEffect(documentId) {
        val loaded = repository.openDocument(documentId)
        document = loaded
        failed = loaded == null
    }

    val current = document
    when {
        current != null -> key(current.contentHash) {
            ReaderScreen(
                title = current.title,
                hash = current.contentHash,
                noteDao = noteDao,
                onShare = onShare,
                blocks = current.blocks,
                imageArchive = current.imageArchive,
                onBack = onBack,
                modifier = modifier,
                fontSize = fontSize,
                lineSpacing = lineSpacing,
                initialItemIndex = initialItemIndex,
                onProgressChange = onProgressChange,
            )
        }

        failed -> ReaderMessage(
            message = stringResource(R.string.reader_error),
            actionLabel = stringResource(R.string.action_back),
            onAction = onBack,
            modifier = modifier,
        )

        else -> ReaderLoading(modifier = modifier)
    }
}

@Composable
private fun ReaderLoading(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator()
            Text(
                text = stringResource(R.string.reader_loading),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReaderMessage(
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier.fillMaxSize()) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(modifier = Modifier.height(8.dp)) {}
                TextButton(onClick = onAction) { Text(text = actionLabel) }
            }
        }
    }
}
