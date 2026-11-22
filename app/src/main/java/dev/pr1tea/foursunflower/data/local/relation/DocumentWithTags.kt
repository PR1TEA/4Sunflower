// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local.relation

import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity

/**
 * 文件 + 主要分類 + 所有標籤。
 */
data class DocumentWithTags(
    @Embedded val document: DocumentEntity,
    @Relation(parentColumn = "categoryId", entityColumn = "id")
    val category: CategoryEntity?,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = DocumentTagCrossRef::class,
            parentColumn = "documentId",
            entityColumn = "tagId",
        ),
    )
    val tags: List<TagEntity>,
)
