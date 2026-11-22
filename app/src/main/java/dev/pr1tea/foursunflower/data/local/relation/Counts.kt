package dev.pr1tea.foursunflower.data.local.relation

import androidx.room.Embedded
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.TagEntity

/**
 * 分類 / 標籤 + 文件數量，供首頁列表顯示計數。
 */
data class CategoryWithCount(
    @Embedded val category: CategoryEntity,
    val documentCount: Int,
)

data class TagWithCount(
    @Embedded val tag: TagEntity,
    val documentCount: Int,
)
