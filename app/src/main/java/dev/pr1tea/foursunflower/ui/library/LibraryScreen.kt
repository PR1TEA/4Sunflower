// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.library

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.data.repository.TagRepository
import dev.pr1tea.foursunflower.domain.model.Document
import dev.pr1tea.foursunflower.domain.model.DocumentFilter
import dev.pr1tea.foursunflower.domain.model.DocumentSort
import dev.pr1tea.foursunflower.ui.common.TagFilterRow

/**
 * 書庫首頁。
 *
 * 版面：標題 + 匯入按鈕 → 搜尋 → 文件數 → 篩選 chips → 最近閱讀 / 全部文件。
 */
@Composable
fun LibraryScreen(
    repository: DocumentRepository,
    categoryRepository: CategoryRepository,
    tagRepository: TagRepository,
    onImportClick: () -> Unit,
    onOpenDocument: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf(LibraryFilter.All) }
    var selectedTagId by rememberSaveable { mutableStateOf<Long?>(null) }
    var actionsDocumentId by remember { mutableStateOf<Long?>(null) }
    var sort by rememberSaveable { mutableStateOf(DocumentSort.Recent) }
    var sortMenuVisible by remember { mutableStateOf(false) }
    val trimmedQuery = query.trim()

    val tags by remember {
        tagRepository.observeTags()
    }.collectAsState(initial = emptyList())

    val allDocuments by remember(trimmedQuery, selectedTagId, sort) {
        repository.observeDocuments(
            DocumentFilter(query = trimmedQuery, tagId = selectedTagId),
            sort,
        )
    }.collectAsState(initial = emptyList())

    val uncategorizedDocuments by remember(trimmedQuery, selectedTagId, sort) {
        repository.observeDocuments(
            DocumentFilter(
                query = trimmedQuery,
                tagId = selectedTagId,
                uncategorizedOnly = true,
            ),
            sort,
        )
    }.collectAsState(initial = emptyList())

    val recentDocuments by remember {
        repository.observeRecent(RECENT_QUERY_LIMIT)
    }.collectAsState(initial = emptyList())
    val recentSection = recentDocuments.take(RECENT_SECTION_LIMIT)

    val totalCount by remember {
        repository.observeDocumentCount()
    }.collectAsState(initial = 0)

    val displayed = when (filter) {
        LibraryFilter.All -> allDocuments
        LibraryFilter.Recent -> recentDocuments.filter {
            it.matches(trimmedQuery) && it.hasTag(selectedTagId)
        }
        LibraryFilter.Uncategorized -> uncategorizedDocuments
    }

    // 首頁同時顯示「最近閱讀」與「全部文件」時，避免同一張卡片出現兩次
    val recentIds = if (filter == LibraryFilter.All && trimmedQuery.isEmpty()) {
        recentSection.map { it.id }.toSet()
    } else {
        emptySet()
    }
    val remainingDocuments = displayed.filterNot { it.id in recentIds }

    Column(modifier = modifier.fillMaxSize().statusBarsPadding()) {
        LibraryHeader(onImportClick = onImportClick)

        SearchField(
            query = query,
            onQueryChange = { query = it },
            modifier = Modifier.padding(horizontal = 20.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.my_documents),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = pluralStringResource(R.plurals.document_count, totalCount, totalCount),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Box {
                IconButton(onClick = { sortMenuVisible = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_sort),
                        contentDescription = stringResource(R.string.sort_label),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = sortMenuVisible,
                    onDismissRequest = { sortMenuVisible = false },
                ) {
                    DocumentSort.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(text = stringResource(option.labelRes())) },
                            leadingIcon = if (option == sort) {
                                {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_check),
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            } else {
                                null
                            },
                            onClick = {
                                sort = option
                                sortMenuVisible = false
                            },
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        FilterRow(selected = filter, onSelect = { filter = it })

        if (tags.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            TagFilterRow(
                tags = tags,
                selectedTagId = selectedTagId,
                onSelectTag = { selectedTagId = it },
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (displayed.isEmpty()) {
            EmptyState(
                title = stringResource(emptyTitleRes(filter, trimmedQuery)),
                message = stringResource(emptyMessageRes(filter, trimmedQuery)),
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (recentIds.isNotEmpty()) {
                    item(key = "recent-title") {
                        SectionTitle(text = stringResource(R.string.section_recent))
                    }
                    items(recentSection, key = { "recent-${it.id}" }) { document ->
                        DocumentCard(
                            document = document,
                            onClick = { onOpenDocument(document.id) },
                            onLongClick = { actionsDocumentId = document.id },
                        )
                    }
                    if (remainingDocuments.isNotEmpty()) {
                        item(key = "all-title") {
                            SectionTitle(text = stringResource(R.string.section_all))
                        }
                    }
                }

                items(remainingDocuments, key = { it.id }) { document ->
                    DocumentCard(
                        document = document,
                        onClick = { onOpenDocument(document.id) },
                        onLongClick = { actionsDocumentId = document.id },
                    )
                }
            }
        }
    }

    actionsDocumentId?.let { id ->
        DocumentActionsSheet(
            documentId = id,
            documentRepository = repository,
            categoryRepository = categoryRepository,
            tagRepository = tagRepository,
            onDismiss = { actionsDocumentId = null },
        )
    }
}

@Composable
private fun LibraryHeader(onImportClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        FilledIconButton(
            onClick = onImportClick,
            shape = CircleShape,
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = stringResource(R.string.action_import),
            )
        }
    }
}

@Composable
private fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = stringResource(R.string.search_hint),
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        leadingIcon = {
            Icon(
                painter = painterResource(R.drawable.ic_search),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        },
        trailingIcon = if (query.isEmpty()) {
            null
        } else {
            {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_clear),
                        contentDescription = stringResource(R.string.search_clear),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        singleLine = true,
        shape = RoundedCornerShape(28.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
private fun FilterRow(selected: LibraryFilter, onSelect: (LibraryFilter) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        LibraryFilter.entries.forEach { filter ->
            FilterChip(
                selected = filter == selected,
                onClick = { onSelect(filter) },
                label = { Text(text = stringResource(filter.labelRes)) },
                shape = RoundedCornerShape(50),
                border = null,
                colors = FilterChipDefaults.filterChipColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                ),
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun EmptyState(title: String, message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            )
        }
    }
}

@StringRes
private fun DocumentSort.labelRes(): Int = when (this) {
    DocumentSort.Recent -> R.string.sort_recent
    DocumentSort.Imported -> R.string.sort_imported
    DocumentSort.Title -> R.string.sort_title
}

private fun emptyTitleRes(filter: LibraryFilter, query: String): Int = when {
    query.isNotEmpty() -> R.string.empty_search_title
    filter == LibraryFilter.Uncategorized -> R.string.empty_filter_title
    filter == LibraryFilter.Recent -> R.string.empty_filter_title
    else -> R.string.empty_library_title
}

private fun emptyMessageRes(filter: LibraryFilter, query: String): Int = when {
    query.isNotEmpty() -> R.string.empty_search_message
    filter == LibraryFilter.Uncategorized -> R.string.empty_filter_message
    filter == LibraryFilter.Recent -> R.string.empty_filter_message
    else -> R.string.empty_library_message
}

private fun Document.hasTag(tagId: Long?): Boolean =
    tagId == null || tags.any { it.id == tagId }

private fun Document.matches(query: String): Boolean {
    if (query.isEmpty()) return true
    return title.contains(query, ignoreCase = true) ||
        originalFileName.contains(query, ignoreCase = true)
}

enum class LibraryFilter(@param:StringRes val labelRes: Int) {
    All(R.string.filter_all),
    Recent(R.string.filter_recent),
    Uncategorized(R.string.filter_uncategorized),
}

private const val RECENT_SECTION_LIMIT = 3
private const val RECENT_QUERY_LIMIT = 50
