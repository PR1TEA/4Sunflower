// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local

import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.local.relation.DocumentWithTags
import dev.pr1tea.foursunflower.domain.model.Category
import dev.pr1tea.foursunflower.domain.model.Document
import dev.pr1tea.foursunflower.domain.model.Tag

/**
 * Entity → domain model。
 *
 * UI 只看得到 `domain.model`，不會直接碰到 Room 的 Entity。
 */
internal fun CategoryEntity.toDomain(documentCount: Int = 0): Category = Category(
    id = id,
    name = name,
    colorArgb = color,
    sortOrder = sortOrder,
    documentCount = documentCount,
)

internal fun TagEntity.toDomain(documentCount: Int = 0): Tag = Tag(
    id = id,
    name = name,
    colorArgb = color,
    documentCount = documentCount,
)

internal fun DocumentWithTags.toDomain(): Document = Document(
    id = document.id,
    title = document.title,
    originalFileName = document.originalFileName,
    localFileName = document.localFileName,
    contentHash = document.contentHash,
    fileSize = document.fileSize,
    importedAt = document.importedAt,
    lastOpenedAt = document.lastOpenedAt,
    category = category?.toDomain(),
    tags = tags.map { it.toDomain() },
)
