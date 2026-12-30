// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.library

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.data.repository.TagRepository
import kotlinx.coroutines.launch

/**
 * 長按文件後的設定面板：指派分類、勾選多個標籤。
 *
 * 面板內觀察資料庫的最新狀態，因此連續勾選多個標籤時勾選框會即時更新；
 * 關閉方式為下滑或點擊面板外。
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocumentActionsSheet(
    documentId: Long,
    documentRepository: DocumentRepository,
    categoryRepository: CategoryRepository,
    tagRepository: TagRepository,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
) {
    val document by remember(documentId) {
        documentRepository.observeDocument(documentId)
    }.collectAsState(initial = null)

    val categories by remember {
        categoryRepository.observeCategories()
    }.collectAsState(initial = emptyList())

    val tags by remember {
        tagRepository.observeTags()
    }.collectAsState(initial = emptyList())

    val scope = rememberCoroutineScope()
    val current = document
    var deleteConfirmVisible by remember { mutableStateOf(false) }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
        ) {
            Text(
                text = stringResource(R.string.document_actions_title),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onShare, enabled = current != null) {
                Icon(painterResource(R.drawable.ic_share), contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_share))
            }
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            SectionLabel(text = stringResource(R.string.document_actions_category))

            if (current != null) {
                PickerRow(
                    label = stringResource(R.string.uncategorized),
                    selected = current.category == null,
                    onClick = {
                        scope.launch { categoryRepository.assign(documentId, null) }
                    },
                )

                categories.forEach { category ->
                    PickerRow(
                        label = category.name,
                        selected = current.category?.id == category.id,
                        dotColor = category.colorArgb,
                        onClick = {
                            scope.launch { categoryRepository.assign(documentId, category.id) }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            SectionLabel(text = stringResource(R.string.document_actions_tags))

            if (tags.isEmpty()) {
                Text(
                    text = stringResource(R.string.document_actions_no_tags),
                    modifier = Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (current != null) {
                tags.forEach { tag ->
                    val tagged = current.tags.any { it.id == tag.id }
                    TagRow(
                        label = tag.name,
                        color = tag.colorArgb,
                        checked = tagged,
                        onClick = {
                            scope.launch { tagRepository.toggle(documentId, tag.id, tagged) }
                        },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            TextButton(
                onClick = { deleteConfirmVisible = true },
                modifier = Modifier.padding(top = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.document_delete),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }

    if (deleteConfirmVisible) {
        AlertDialog(
            onDismissRequest = { deleteConfirmVisible = false },
            title = { Text(text = stringResource(R.string.document_delete_title)) },
            text = { Text(text = stringResource(R.string.document_delete_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deleteConfirmVisible = false
                        scope.launch {
                            documentRepository.deleteDocument(documentId)
                            onDismiss()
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
                TextButton(onClick = { deleteConfirmVisible = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PickerRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    dotColor: Long? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Spacer(modifier = Modifier.width(12.dp))
        if (dotColor != null) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(Color(dotColor), CircleShape),
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun TagRow(
    label: String,
    color: Long,
    checked: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(Color(color), CircleShape),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
