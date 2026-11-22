// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import android.database.sqlite.SQLiteConstraintException
import dev.pr1tea.foursunflower.data.local.dao.TagDao
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.local.toDomain
import dev.pr1tea.foursunflower.domain.model.Tag
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 新增或修改標籤的結果。 */
sealed interface TagWriteResult {
    data object Success : TagWriteResult
    data object BlankName : TagWriteResult
    data object DuplicateName : TagWriteResult
}

/**
 * 標籤的讀寫。
 *
 * 刪除標籤只會移除關聯，不會刪除任何文章。
 */
class TagRepository(private val tagDao: TagDao) {

    fun observeTags(): Flow<List<Tag>> =
        tagDao.observeAllWithCount().map { rows ->
            rows.map { it.tag.toDomain(documentCount = it.documentCount) }
        }

    fun observeTag(tagId: Long): Flow<Tag?> =
        tagDao.observeById(tagId).map { it?.toDomain() }

    suspend fun create(name: String, color: Long): TagWriteResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return TagWriteResult.BlankName

        return try {
            tagDao.insert(TagEntity(name = cleanName, color = color))
            TagWriteResult.Success
        } catch (e: SQLiteConstraintException) {
            TagWriteResult.DuplicateName
        }
    }

    suspend fun update(tagId: Long, name: String, color: Long): TagWriteResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return TagWriteResult.BlankName

        val existing = tagDao.findById(tagId) ?: return TagWriteResult.Success
        return try {
            tagDao.update(existing.copy(name = cleanName, color = color))
            TagWriteResult.Success
        } catch (e: SQLiteConstraintException) {
            TagWriteResult.DuplicateName
        }
    }

    /** 刪除標籤；所有文件上的這個標籤會一併移除。 */
    suspend fun delete(tagId: Long) {
        tagDao.deleteAndDetach(tagId)
    }

    /**
     * 切換某篇文章的某個標籤。
     *
     * @return true 表示切換後帶有此標籤
     */
    suspend fun toggle(documentId: Long, tagId: Long, currentlyTagged: Boolean): Boolean {
        return if (currentlyTagged) {
            tagDao.detach(documentId, tagId)
            false
        } else {
            tagDao.attach(DocumentTagCrossRef(documentId = documentId, tagId = tagId))
            true
        }
    }
}
