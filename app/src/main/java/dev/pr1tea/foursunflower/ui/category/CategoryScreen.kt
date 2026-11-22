package dev.pr1tea.foursunflower.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.CategoryWriteResult
import dev.pr1tea.foursunflower.domain.model.Category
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
                CategoryRow(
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
                CategoryRow(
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
        CategoryEditDialog(
            initial = target.category,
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

@Composable
private fun CategoryRow(
    name: String,
    count: Int,
    color: Long?,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null,
) {
    var menuVisible by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (color == null) {
            Spacer(
                modifier = Modifier
                    .size(10.dp)
                    .background(Color.Transparent, CircleShape),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(Color(color), CircleShape),
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Text(
            text = name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Text(
            text = stringResource(R.string.document_count_short, count),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        if (onEdit != null && onDelete != null) {
            Box {
                IconButton(onClick = { menuVisible = true }) {
                    Icon(
                        painter = painterResource(R.drawable.ic_more),
                        contentDescription = stringResource(R.string.action_more),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(
                    expanded = menuVisible,
                    onDismissRequest = { menuVisible = false },
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_edit)) },
                        onClick = {
                            menuVisible = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = stringResource(R.string.action_delete),
                                color = MaterialTheme.colorScheme.error,
                            )
                        },
                        onClick = {
                            menuVisible = false
                            onDelete()
                        },
                    )
                }
            }
        }
    }
}

/** 對話框狀態：`category == null` 代表新增。 */
private data class CategoryEditTarget(val category: Category?)
