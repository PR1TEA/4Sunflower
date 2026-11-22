// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.local.relation.TagWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface TagDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(tag: TagEntity): Long

    @Update
    suspend fun update(tag: TagEntity)

    @Query("DELETE FROM tags WHERE id = :tagId")
    suspend fun deleteById(tagId: Long)

    @Query("SELECT * FROM tags WHERE id = :tagId")
    suspend fun findById(tagId: Long): TagEntity?

    @Query("SELECT * FROM tags WHERE id = :tagId")
    fun observeById(tagId: Long): Flow<TagEntity?>

    @Query("SELECT * FROM tags ORDER BY name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<TagEntity>>

    @Query(
        """
        SELECT t.*, (SELECT COUNT(*) FROM document_tag_cross_ref r WHERE r.tagId = t.id) AS documentCount
        FROM tags t
        ORDER BY t.name COLLATE NOCASE ASC
        """,
    )
    fun observeAllWithCount(): Flow<List<TagWithCount>>

    // --- 文件與標籤的關聯 ---

    /** 重複指派同一個標籤時直接忽略，不視為錯誤。 */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun attach(ref: DocumentTagCrossRef)

    @Query("DELETE FROM document_tag_cross_ref WHERE documentId = :documentId AND tagId = :tagId")
    suspend fun detach(documentId: Long, tagId: Long)

    @Query("DELETE FROM document_tag_cross_ref WHERE documentId = :documentId")
    suspend fun detachAllForDocument(documentId: Long)

    @Query("DELETE FROM document_tag_cross_ref WHERE tagId = :tagId")
    suspend fun detachAllForTag(tagId: Long)

    @Query("SELECT tagId FROM document_tag_cross_ref WHERE documentId = :documentId")
    suspend fun tagIdsOf(documentId: Long): List<Long>

    /**
     * 刪除標籤，但保留文章。先清掉關聯再刪標籤，不依賴外鍵的 CASCADE。
     */
    @Transaction
    suspend fun deleteAndDetach(tagId: Long) {
        detachAllForTag(tagId)
        deleteById(tagId)
    }
}
