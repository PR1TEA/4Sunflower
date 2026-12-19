// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.TagEntity
import dev.pr1tea.foursunflower.data.local.relation.DocumentWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface DocumentDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(document: DocumentEntity): Long

    @Query("SELECT id FROM categories WHERE name = :name")
    suspend fun categoryId(name: String): Long?

    @Query("SELECT id FROM tags WHERE name = :name")
    suspend fun tagId(name: String): Long?

    @Insert suspend fun insertCategory(category: CategoryEntity): Long
    @Insert suspend fun insertTag(tag: TagEntity): Long
    @Insert suspend fun insertLink(link: DocumentTagCrossRef)

    /** Reuse existing labels without changing their colours. Roll back all inserts together. */
    @Transaction
    suspend fun insertArticle(document: DocumentEntity, category: String?, tags: List<String>): Long {
        val categoryId = category?.let {
            categoryId(it) ?: insertCategory(CategoryEntity(name = it, color = 0xFF8A6A3B))
        }
        val id = insert(document.copy(categoryId = categoryId))
        for (name in tags) {
            val tag = tagId(name) ?: insertTag(TagEntity(name = name, color = 0xFF5B6B4F))
            insertLink(DocumentTagCrossRef(id, tag))
        }
        return id
    }

    @Update
    suspend fun update(document: DocumentEntity)

    @Query("DELETE FROM documents WHERE id = :documentId")
    suspend fun deleteById(documentId: Long)

    @Query("DELETE FROM document_tag_cross_ref WHERE documentId = :documentId")
    suspend fun detachTags(documentId: Long)

    /**
     * 刪除文件並一併清掉標籤關聯。
     *
     * Room 預設不會開啟 SQLite 的 foreign_keys，外鍵的 CASCADE 不保證生效，
     * 因此這裡用明確的兩步操作，不依賴資料庫層的連動行為。
     */
    @Transaction
    suspend fun deleteWithLinks(documentId: Long) {
        detachTags(documentId)
        deleteById(documentId)
    }

    @Query("SELECT * FROM documents WHERE id = :documentId")
    suspend fun findById(documentId: Long): DocumentEntity?

    /** 匯入時用來判斷是否為重複內容（contentHash 有唯一索引）。 */
    @Query("SELECT * FROM documents WHERE contentHash = :contentHash LIMIT 1")
    suspend fun findByHash(contentHash: String): DocumentEntity?

    @Transaction
    @Query("SELECT * FROM documents WHERE id = :documentId")
    fun observeById(documentId: Long): Flow<DocumentWithTags?>

    /**
     * 首頁列表：分類、標籤、關鍵字三種條件可任意組合。
     *
     * - [categoryId] 為 null 表示不限制分類
     * - [uncategorizedOnly] 為 true 時只看未分類（categoryId IS NULL）
     * - [tagId] 為 null 表示不限制標籤
     * - [query] 為空字串表示不搜尋
     */
    @Transaction
    @Query(
        """
        SELECT DISTINCT d.* FROM documents d
        LEFT JOIN document_tag_cross_ref ref ON ref.documentId = d.id
        WHERE (:categoryId IS NULL OR d.categoryId = :categoryId)
          AND (:uncategorizedOnly = 0 OR d.categoryId IS NULL)
          AND (:tagId IS NULL OR ref.tagId = :tagId)
          AND (:query = '' OR d.title LIKE '%' || :query || '%'
                          OR d.originalFileName LIKE '%' || :query || '%')
        ORDER BY COALESCE(d.lastOpenedAt, d.importedAt) DESC
        """,
    )
    fun observeFiltered(
        categoryId: Long?,
        uncategorizedOnly: Boolean,
        tagId: Long?,
        query: String,
    ): Flow<List<DocumentWithTags>>

    @Transaction
    @Query("SELECT * FROM documents WHERE lastOpenedAt IS NOT NULL ORDER BY lastOpenedAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<DocumentWithTags>>

    @Query("UPDATE documents SET lastOpenedAt = :timestamp WHERE id = :documentId")
    suspend fun markOpened(documentId: Long, timestamp: Long)

    @Query("UPDATE documents SET categoryId = :categoryId WHERE id = :documentId")
    suspend fun setCategory(documentId: Long, categoryId: Long?)

    @Query("SELECT COUNT(*) FROM documents")
    fun observeCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM documents WHERE categoryId IS NULL")
    fun observeUncategorizedCount(): Flow<Int>

    /** 供啟動時掃描孤兒檔使用：資料庫登記的所有檔名。 */
    @Query("SELECT localFileName FROM documents")
    suspend fun allLocalFileNames(): List<String>
}
