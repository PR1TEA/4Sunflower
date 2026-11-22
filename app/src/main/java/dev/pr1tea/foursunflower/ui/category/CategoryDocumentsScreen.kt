// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.data.repository.TagRepository
import dev.pr1tea.foursunflower.domain.model.Category
import dev.pr1tea.foursunflower.domain.model.Document
import dev.pr1tea.foursunflower.domain.model.DocumentFilter
import dev.pr1tea.foursunflower.ui.common.TagFilterRow
import dev.pr1tea.foursunflower.ui.library.DocumentCard
import kotlinx.coroutines.flow.flowOf

/**
 * 某個分類下的文件列表；[categoryId] 為 null 代表「未分類」。
 *
 * 這裡可以再疊加標籤篩選，形成「分類 + 標籤」的組合條件。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDocumentsScreen(
    categoryId: Long?,
    documentRepository: DocumentRepository,
    categoryRepository: CategoryRepository,
    tagRepository: TagRepository,
    onOpenDocument: (Long) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val category: Category? by remember(categoryId) {
        if (categoryId == null) flowOf<Category?>(null) else categoryRepository.observeCategory(categoryId)
    }.collectAsState(initial = null)

    val tags by remember {
        tagRepository.observeTags()
    }.collectAsState(initial = emptyList())

    var selectedTagId by rememberSaveable { mutableStateOf<Long?>(null) }

    val filter = remember(categoryId, selectedTagId) {
        DocumentFilter(
            categoryId = categoryId,
            uncategorizedOnly = categoryId == null,
            tagId = selectedTagId,
        )
    }

    val documents: List<Document> by remember(filter) {
        documentRepository.observeDocuments(filter)
    }.collectAsState(initial = emptyList())

    val title = category?.name ?: stringResource(R.string.uncategorized)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(text = title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (tags.isNotEmpty()) {
                TagFilterRow(
                    tags = tags,
                    selectedTagId = selectedTagId,
                    onSelectTag = { selectedTagId = it },
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (documents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 32.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = stringResource(R.string.category_documents_empty_title),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.category_documents_empty_message),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(documents, key = { it.id }) { document ->
                        DocumentCard(document = document, onClick = { onOpenDocument(document.id) })
                    }
                }
            }
        }
    }
}
