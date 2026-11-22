// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.category

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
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
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.CategoryWriteResult
import dev.pr1tea.foursunflower.domain.model.Category
import dev.pr1tea.foursunflower.ui.common.LabelEditDialog
import dev.pr1tea.foursunflower.ui.common.LabelPalette
import dev.pr1tea.foursunflower.ui.common.LabelRow
import dev.pr1tea.foursunflower.ui.common.LabelPalette
import kotlinx.coroutines.launch

/**
 * 分類頁：列出所有分類與文件數，可新增／改名／換色／刪除。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    repository: CategoryRepository,
    onOpenCategory: (Long?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val categories by remember { repository.observeCategories() }.collectAsState(initial = emptyList())
    val uncategorizedCount by remember {
        repository.observeUncategorizedCount()
    }.collectAsState(initial = 0)

    val scope = rememberCoroutineScope()

    var editTarget by remember { mutableStateOf<CategoryEditTarget?>(null) }
    var editError by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<Category?>(null) }

    val blankNameMessage = stringResource(R.string.category_name_blank)
    val duplicateNameMessage = stringResource(R.string.category_name_duplicate)

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.category_title)) },
                actions = {
                    IconButton(onClick = { editTarget = CategoryEditTarget(null) }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_plus),
                            contentDescription = stringResource(R.string.category_add),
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
        ) {
            item(key = "uncategorized") {
                LabelRow(
                    name = stringResource(R.string.uncategorized),
                    count = uncategorizedCount,
                    color = null,
                    onClick = { onOpenCategory(null) },
                )
            }

            if (categories.isNotEmpty()) {
                item(key = "divider") {
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 4.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }

            items(categories, key = { it.id }) { category ->
                LabelRow(
                    name = category.name,
                    count = category.documentCount,
                    color = category.colorArgb,
                    onClick = { onOpenCategory(category.id) },
                    onEdit = { editTarget = CategoryEditTarget(category) },
                    onDelete = { deleteTarget = category },
                )
            }

            if (categories.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = stringResource(R.string.category_empty_message),
                        modifier = Modifier.padding(top = 16.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    editTarget?.let { target ->
        LabelEditDialog(
            titleRes = if (target.category == null) {
                R.string.category_new_title
            } else {
                R.string.category_edit_title
            },
            labelRes = R.string.category_name_label,
            hintRes = R.string.category_name_hint,
            initialName = target.category?.name.orEmpty(),
            initialColor = target.category?.colorArgb ?: LabelPalette.first(),
            errorMessage = editError,
            onDismiss = {
                editTarget = null
                editError = null
            },
            onSave = { name, color ->
                scope.launch {
                    val result = if (target.category == null) {
                        repository.create(name, color)
                    } else {
                        repository.update(target.category.id, name, color)
                    }

                    when (result) {
                        CategoryWriteResult.Success -> {
                            editTarget = null
                            editError = null
                        }

                        CategoryWriteResult.BlankName -> editError = blankNameMessage
                        CategoryWriteResult.DuplicateName -> editError = duplicateNameMessage
                    }
                }
            },
        )
    }

    deleteTarget?.let { category ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(text = stringResource(R.string.category_delete_title)) },
            text = {
                Text(
                    text = stringResource(R.string.category_delete_message, category.documentCount),
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        scope.launch {
                            repository.delete(category.id)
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

/** 對話框狀態：`category == null` 代表新增。 */
private data class CategoryEditTarget(val category: Category?)
