// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.repository

import android.database.sqlite.SQLiteConstraintException
import dev.pr1tea.foursunflower.data.local.dao.CategoryDao
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.toDomain
import dev.pr1tea.foursunflower.domain.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 新增或修改分類的結果。 */
sealed interface CategoryWriteResult {
    data object Success : CategoryWriteResult
    data object BlankName : CategoryWriteResult
    data object DuplicateName : CategoryWriteResult
}

/**
 * 分類的讀寫。
 *
 * 刪除分類時只會把文件退回去「未分類」，不會刪除任何文件。
 */
class CategoryRepository(
    private val categoryDao: CategoryDao,
    private val documentDao: DocumentDao,
) {

    fun observeCategories(): Flow<List<Category>> =
        categoryDao.observeAllWithCount().map { rows ->
            rows.map { it.category.toDomain(documentCount = it.documentCount) }
        }

    fun observeCategory(categoryId: Long): Flow<Category?> =
        categoryDao.observeById(categoryId).map { it?.toDomain() }

    fun observeUncategorizedCount(): Flow<Int> = documentDao.observeUncategorizedCount()

    suspend fun create(name: String, color: Long): CategoryWriteResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return CategoryWriteResult.BlankName

        val nextOrder = (categoryDao.maxSortOrder() ?: -1) + 1
        return try {
            categoryDao.insert(
                CategoryEntity(name = cleanName, color = color, sortOrder = nextOrder),
            )
            CategoryWriteResult.Success
        } catch (e: SQLiteConstraintException) {
            CategoryWriteResult.DuplicateName
        }
    }

    suspend fun update(categoryId: Long, name: String, color: Long): CategoryWriteResult {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return CategoryWriteResult.BlankName

        val existing = categoryDao.findById(categoryId) ?: return CategoryWriteResult.Success
        return try {
            categoryDao.update(existing.copy(name = cleanName, color = color))
            CategoryWriteResult.Success
        } catch (e: SQLiteConstraintException) {
            CategoryWriteResult.DuplicateName
        }
    }

    /** 刪除分類；底下的文件會回到未分類。 */
    suspend fun delete(categoryId: Long) {
        categoryDao.deleteAndUncategorize(categoryId)
    }

    /** 指派分類；[categoryId] 為 null 代表取消分類（回到未分類）。 */
    suspend fun assign(documentId: Long, categoryId: Long?) {
        documentDao.setCategory(documentId, categoryId)
    }
}
