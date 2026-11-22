// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.tags

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.repository.TagRepository
import dev.pr1tea.foursunflower.data.repository.TagWriteResult
import dev.pr1tea.foursunflower.domain.model.Tag
import dev.pr1tea.foursunflower.ui.common.LabelEditDialog
import dev.pr1tea.foursunflower.ui.common.LabelPalette
import dev.pr1tea.foursunflower.ui.common.LabelRow
import kotlinx.coroutines.launch

/**
 * 標籤頁：列出所有標籤與使用篇數，可新增／改名／換色／刪除。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TagScreen(
    repository: TagRepository,
    onOpenTag: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tags by remember { repository.observeTags() }.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

    var editTarget by remember { mutableStateOf<TagEditTarget?>(null) }
    var editError by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<Tag?>(null) }

    val blankNameMessage = stringResource(R.string.tag_name_blank)
    val duplicateNameMessage = stringResource(R.string.tag_name_duplicate)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.tag_title)) },
                actions = {
                    IconButton(onClick = { editTarget = TagEditTarget(null) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = stringResource(R.string.tag_add),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        },
    ) { innerPadding ->
        if (tags.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = stringResource(R.string.tag_empty_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            ) {
                items(tags, key = { it.id }) { tag ->
                    LabelRow(
                        name = tag.name,
                        count = tag.documentCount,
                        color = tag.colorArgb,
                        onClick = { onOpenTag(tag.id) },
                        onEdit = { editTarget = TagEditTarget(tag) },
                        onDelete = { deleteTarget = tag },
                    )
                }
            }
        }
    }

    editTarget?.let { target ->
        LabelEditDialog(
            titleRes = if (target.tag == null) R.string.tag_new_title else R.string.tag_edit_title,
            labelRes = R.string.tag_name_label,
            hintRes = R.string.tag_name_hint,
            initialName = target.tag?.name.orEmpty(),
            initialColor = target.tag?.colorArgb ?: LabelPalette[1],
            errorMessage = editError,
            onDismiss = {
                editTarget = null
                editError = null
            },
            onSave = { name, color ->
                scope.launch {
                    val result = if (target.tag == null) {
                        repository.create(name, color)
                    } else {
                        repository.update(target.tag.id, name, color)
                    }

                    when (result) {
                        TagWriteResult.Success -> {
                            editTarget = null
                            editError = null
                        }

                        TagWriteResult.BlankName -> editError = blankNameMessage
                        TagWriteResult.DuplicateName -> editError = duplicateNameMessage
                    }
                }
            },
        )
    }

    deleteTarget?.let { tag ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(text = stringResource(R.string.tag_delete_title)) },
            text = { Text(text = stringResource(R.string.tag_delete_message, tag.documentCount)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            repository.delete(tag.id)
                            deleteTarget = null
                        }
                    },
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

/** 對話框狀態：`tag == null` 代表新增。 */
private data class TagEditTarget(val tag: Tag?)
