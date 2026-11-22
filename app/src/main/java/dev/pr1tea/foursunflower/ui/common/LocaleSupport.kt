// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.common

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import dev.pr1tea.foursunflower.domain.model.AppLanguage

/**
 * 依 App 內選擇的語言建立一個覆寫 locale 的 Context。
 *
 * 選 [AppLanguage.System] 時直接回傳原本的 Context，讓系統（包含
 * Android 13+ 的個別 App 語言設定）決定。這個做法不需要 AppCompat。
 */
fun Context.withAppLanguage(language: AppLanguage): Context {
    val locale = language.toLocale() ?: return this

    val configuration = Configuration(resources.configuration)
    configuration.setLocales(LocaleList(locale))
    return createConfigurationContext(configuration)
}
