// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data

import android.content.Context
import androidx.core.content.edit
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

    private companion object {
        const val FILE_NAME = "foursunflower.preferences"
        const val KEY_THEME_MODE = "theme_mode"
    }
}
