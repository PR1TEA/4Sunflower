// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data

import android.content.Context
import androidx.core.content.edit
import dev.pr1tea.foursunflower.domain.model.AppLanguage
import dev.pr1tea.foursunflower.domain.model.ReaderFontSize
import dev.pr1tea.foursunflower.domain.model.ReaderLineSpacing
import dev.pr1tea.foursunflower.ui.theme.ThemeMode

/**
 * App 設定的持久化。使用 SharedPreferences，不引入額外依賴。
 */
class AppPreferences(context: Context) {

    private val preferences = context.applicationContext
        .getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun themeMode(): ThemeMode {
        val stored = preferences.getString(KEY_THEME_MODE, null) ?: return ThemeMode.SYSTEM
        return ThemeMode.entries.firstOrNull { it.name == stored } ?: ThemeMode.SYSTEM
    }

    fun setThemeMode(mode: ThemeMode) {
        preferences.edit { putString(KEY_THEME_MODE, mode.name) }
    }

    fun language(): AppLanguage =
        AppLanguage.fromKey(preferences.getString(KEY_LANGUAGE, null))

    fun setLanguage(language: AppLanguage) {
        preferences.edit { putString(KEY_LANGUAGE, language.name) }
    }

    fun fontSize(): ReaderFontSize {
        val stored = preferences.getString(KEY_FONT_SIZE, null) ?: return ReaderFontSize.Normal
        return ReaderFontSize.entries.firstOrNull { it.name == stored } ?: ReaderFontSize.Normal
    }

    fun setFontSize(fontSize: ReaderFontSize) {
        preferences.edit { putString(KEY_FONT_SIZE, fontSize.name) }
    }

    fun lineSpacing(): ReaderLineSpacing {
        val stored = preferences.getString(KEY_LINE_SPACING, null)
            ?: return ReaderLineSpacing.Normal
        return ReaderLineSpacing.entries.firstOrNull { it.name == stored }
            ?: ReaderLineSpacing.Normal
    }

    fun setLineSpacing(lineSpacing: ReaderLineSpacing) {
        preferences.edit { putString(KEY_LINE_SPACING, lineSpacing.name) }
    }

    /** 上次閱讀到的區塊索引；0 代表頂端。 */
    fun readingProgress(documentId: Long): Int =
        preferences.getInt(KEY_PROGRESS_PREFIX + documentId, 0)

    fun setReadingProgress(documentId: Long, itemIndex: Int) {
        preferences.edit { putInt(KEY_PROGRESS_PREFIX + documentId, itemIndex) }
    }

    private companion object {
        const val FILE_NAME = "foursunflower.preferences"
        const val KEY_THEME_MODE = "theme_mode"
        const val KEY_LANGUAGE = "app_language"
        const val KEY_FONT_SIZE = "reader_font_size"
        const val KEY_LINE_SPACING = "reader_line_spacing"
        const val KEY_PROGRESS_PREFIX = "reader_progress_"
    }
}
