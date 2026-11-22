// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

import java.util.Locale

/**
 * App 的顯示語言。
 *
 * [System] 表示不覆寫，完全跟隨系統（含 Android 13+ 的個別 App 語言設定）。
 * 其餘選項以 BCP-47 語言標籤表示，套用時會建立對應的 [Locale]。
 */
enum class AppLanguage(val languageTag: String?) {
    System(null),
    English("en"),
    Japanese("ja"),
    SimplifiedChinese("zh-Hans"),
    TraditionalChinese("zh-Hant"),
    ;

    fun toLocale(): Locale? = languageTag?.let(Locale::forLanguageTag)

    companion object {
        fun fromKey(key: String?): AppLanguage =
            entries.firstOrNull { it.name == key } ?: System
    }
}
