// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data

import android.content.Context
import dev.pr1tea.foursunflower.data.files.ArticleSharing
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.files.ContentUriImporter
import dev.pr1tea.foursunflower.data.files.LibraryStorage
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.DefaultImportRepository
import dev.pr1tea.foursunflower.data.repository.TagRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository

/**
 * 全 App 共用的物件容器。
 *
 * 資料庫與檔案儲存都是 process 級的資源：
 * 每次 Activity 重建（例如旋轉螢幕）都重新開一個資料庫會洩漏連線，
 * 在 onDestroy 關閉又可能與進行中的查詢競態，因此在這裡做一次性的建立。
 */
class AppGraph private constructor(context: Context) {

    private val appContext: Context = context.applicationContext

    val database: AppDatabase = AppDatabase.build(appContext)

    val storage: LibraryStorage = LibraryStorage.forContext(appContext)

    val articleSharing = ArticleSharing(appContext, storage, database.documentDao())

    val documentRepository: DocumentRepository = DocumentRepository(
        documentDao = database.documentDao(),
        storage = storage,
    )

    val categoryRepository: CategoryRepository = CategoryRepository(
        categoryDao = database.categoryDao(),
        documentDao = database.documentDao(),
    )

    val tagRepository: TagRepository = TagRepository(database.tagDao())

    val importRepository: DefaultImportRepository = DefaultImportRepository(
        storage = storage,
        documentDao = database.documentDao(),
        fallbackTitle = appContext.getString(R.string.untitled_document),
    )

    val contentUriImporter: ContentUriImporter = ContentUriImporter(appContext, importRepository)

    /**
     * 啟動時的初始化：清掃中斷匯入的暫存檔、必要時匯入內建文件。
     * 兩者都是幂等操作，重複呼叫沒有副作用。
     */
    suspend fun initialize() {
        runCatching { storage.sweepTemporaryFiles() }
        runCatching { articleSharing.sweep() }
        runCatching {
            LibraryBootstrap(
                context = appContext,
                documentDao = database.documentDao(),
                importRepository = importRepository,
            ).seedIfEmpty()
        }
    }

    /** 還原備份前需要關閉資料庫才能替換檔案。 */
    fun close() {
        database.close()
    }

    companion object {
        @Volatile
        private var instance: AppGraph? = null

        /** 還原備份後呼叫，下次 [get] 會以新的資料庫檔案重新建立。 */
        fun reset() {
            instance = null
        }

        fun get(context: Context): AppGraph =
            instance ?: synchronized(this) {
                instance ?: AppGraph(context).also { instance = it }
            }
    }
}
