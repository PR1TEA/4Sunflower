// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.local

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import dev.pr1tea.foursunflower.data.local.dao.CategoryDao
import dev.pr1tea.foursunflower.data.local.dao.DocumentDao
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.local.dao.TagDao
import dev.pr1tea.foursunflower.data.local.entity.CategoryEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentEntity
import dev.pr1tea.foursunflower.data.local.entity.DocumentTagCrossRef
import dev.pr1tea.foursunflower.data.local.entity.Note
import dev.pr1tea.foursunflower.data.local.entity.TagEntity

/**
 * 4Sunflower 的本機資料庫。
 *
 * schema 會匯出到 `app/schemas/`（見 `app/build.gradle.kts` 的 ksp 設定），
 * 之後每次改動 schema 都要遞增版本並撰寫 migration。
 */
@Database(
    entities = [
        Note::class,
        DocumentEntity::class,
        CategoryEntity::class,
        TagEntity::class,
        DocumentTagCrossRef::class,
    ],
    version = AppDatabase.VERSION,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun noteDao(): NoteDao

    abstract fun documentDao(): DocumentDao

    abstract fun categoryDao(): CategoryDao

    abstract fun tagDao(): TagDao

    companion object {
        const val DATABASE_NAME = "foursunflower.db"

        /** 目前的 schema 版本，備份還原時用來確認相容性。 */
        const val VERSION = 2

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                DATABASE_NAME,
            ).build()
    }
}
