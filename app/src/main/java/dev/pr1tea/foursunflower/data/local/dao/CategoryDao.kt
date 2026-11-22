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
import dev.pr1tea.foursunflower.data.local.relation.CategoryWithCount
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(category: CategoryEntity): Long

    @Update
    suspend fun update(category: CategoryEntity)

    @Query("DELETE FROM categories WHERE id = :categoryId")
    suspend fun deleteById(categoryId: Long)

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    suspend fun findById(categoryId: Long): CategoryEntity?

    @Query("SELECT * FROM categories WHERE id = :categoryId")
    fun observeById(categoryId: Long): Flow<CategoryEntity?>

    @Query("SELECT MAX(sortOrder) FROM categories")
    suspend fun maxSortOrder(): Int?

    @Query("SELECT * FROM categories ORDER BY sortOrder ASC, name COLLATE NOCASE ASC")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query(
        """
        SELECT c.*, (SELECT COUNT(*) FROM documents d WHERE d.categoryId = c.id) AS documentCount
        FROM categories c
        ORDER BY c.sortOrder ASC, c.name COLLATE NOCASE ASC
        """,
    )
    fun observeAllWithCount(): Flow<List<CategoryWithCount>>

    @Query("SELECT COUNT(*) FROM documents WHERE categoryId = :categoryId")
    suspend fun countDocuments(categoryId: Long): Int

    /** 把這個分類下的文件全部退回「未分類」。 */
    @Query("UPDATE documents SET categoryId = NULL WHERE categoryId = :categoryId")
    suspend fun clearFromDocuments(categoryId: Long)

    /**
     * 刪除分類，但保留文章。
     *
     * 即使 SQLite 的外鍵約束沒開啟，這裡的明確 UPDATE 也能保證行為正確。
     */
    @Transaction
    suspend fun deleteAndUncategorize(categoryId: Long) {
        clearFromDocuments(categoryId)
        deleteById(categoryId)
    }
}
