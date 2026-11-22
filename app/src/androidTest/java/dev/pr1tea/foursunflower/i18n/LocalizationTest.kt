// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.i18n

import android.content.res.Configuration
import android.os.LocaleList
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.pr1tea.foursunflower.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

/**
 * 在真機上驗證各語系的資源解析。
 *
 * 直接以指定的 locale 建立 ConfigurationContext，確認取到正確的翻譯，
 * 不需要改動系統語言，也不依賴畫面。
 */
@RunWith(AndroidJUnit4::class)
class LocalizationTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun string(localeTag: String, resId: Int): String {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocales(LocaleList(Locale.forLanguageTag(localeTag)))
        return context.createConfigurationContext(configuration).getString(resId)
    }

    @Test
    fun english() {
        assertEquals("Library", string("en", R.string.nav_library))
        assertEquals("Settings", string("en", R.string.settings_title))
        assertEquals("Contents", string("en", R.string.reader_toc))
    }

    @Test
    fun simplifiedChinese() {
        assertEquals("书库", string("zh-Hans", R.string.nav_library))
        assertEquals("设置", string("zh-Hans", R.string.settings_title))
        assertEquals("目录", string("zh-Hans", R.string.reader_toc))
    }

    @Test
    fun traditionalChinese() {
        assertEquals("書庫", string("zh-Hant", R.string.nav_library))
        assertEquals("設定", string("zh-Hant", R.string.settings_title))
        assertEquals("目錄", string("zh-Hant", R.string.reader_toc))
    }

    @Test
    fun japanese() {
        assertEquals("ライブラリ", string("ja", R.string.nav_library))
        assertEquals("設定", string("ja", R.string.settings_title))
        assertEquals("目次", string("ja", R.string.reader_toc))
    }

    @Test
    fun taiwanLocaleResolvesToTraditionalChinese() {
        // zh-TW 沒有專屬資源，應由 script 推斷落到 zh-Hant
        assertEquals("書庫", string("zh-TW", R.string.nav_library))
        assertEquals("zh-CN 應落到 zh-Hans", "书库", string("zh-CN", R.string.nav_library))
    }

    @Test
    fun unsupportedLocaleFallsBackToEnglish() {
        assertEquals("Library", string("fr", R.string.nav_library))
    }

    @Test
    fun pluralsAreResolvedPerLocale() {
        assertEquals("1 document", plural("en", 1))
        assertEquals("2 documents", plural("en", 2))
        assertEquals("共 1 篇", plural("zh-Hant", 1))
        assertEquals("1 件", plural("ja", 1))
    }

    private fun plural(localeTag: String, quantity: Int): String {
        val configuration = Configuration(context.resources.configuration)
        configuration.setLocales(LocaleList(Locale.forLanguageTag(localeTag)))
        return context.createConfigurationContext(configuration)
            .resources
            .getQuantityString(R.plurals.document_count, quantity, quantity)
    }
}
