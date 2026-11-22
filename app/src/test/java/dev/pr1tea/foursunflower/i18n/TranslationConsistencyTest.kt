// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * 翻譯一致性檢查。
 *
 * 直接讀取 `res/` 底下的字串資源，比對四個語系的 key 集合與格式參數。
 * 目的是讓「漏翻譯」或「格式參數打錯」在單元測試就失敗，而不是等使用者看到。
 */
class TranslationConsistencyTest {

    private val baseLocale = "values"

    private val translatedLocales = listOf(
        "values-b+zh+Hans",
        "values-b+zh+Hant",
        "values-ja",
    )

    /** 這些是語言名稱，刻意不翻譯，只存在於預設資源。 */
    private val nonTranslatable = setOf(
        "language_english",
        "language_japanese",
        "language_simplified_chinese",
        "language_traditional_chinese",
        "about_developer_name",
        "about_copyright",
        "about_license_value",
        "seed_document_file_name",
    )

    @Test
    fun `每個語系的 key 集合與預設一致`() {
        val baseKeys = stringsIn(baseLocale).keys - nonTranslatable

        translatedLocales.forEach { locale ->
            val keys = stringsIn(locale).keys
            assertEquals("$locale 的 key 與預設資源不一致", baseKeys, keys)
        }
    }

    @Test
    fun `非翻譯字串不應出現在其他語系`() {
        translatedLocales.forEach { locale ->
            val keys = stringsIn(locale).keys
            assertTrue(
                "$locale 不應包含 ${nonTranslatable.filter { it in keys }}",
                keys.none { it in nonTranslatable },
            )
        }
    }

    @Test
    fun `格式參數在各語系一致`() {
        val base = stringsIn(baseLocale)

        translatedLocales.forEach { locale ->
            val strings = stringsIn(locale)
            base.keys.filter { it !in nonTranslatable }.forEach { key ->
                val expected = placeholdersOf(base.getValue(key))
                val actual = placeholdersOf(strings.getValue(key))
                assertEquals("$locale 的 $key 格式參數不一致", expected, actual)
            }
        }
    }

    @Test
    fun `沒有空白的翻譯`() {
        (listOf(baseLocale) + translatedLocales).forEach { locale ->
            stringsIn(locale).forEach { (key, value) ->
                assertTrue("$locale 的 $key 是空的", value.isNotBlank())
            }
        }
    }

    private fun placeholdersOf(value: String): Set<String> =
        Regex("""%(\d+)\$[sd]""").findAll(value).map { it.value }.toSet()

    private fun stringsIn(localeDir: String): Map<String, String> {
        val file = File(resourceDirectory(localeDir), "strings.xml")
        assertTrue("找不到 ${file.path}", file.isFile)

        return Regex(
            """<string name="([^"]+)"([^>]*)>(.*?)</string>""",
            RegexOption.DOT_MATCHES_ALL,
        ).findAll(file.readText())
            .associate { match -> match.groupValues[1] to match.groupValues[3] }
    }

    private fun resourceDirectory(localeDir: String): File {
        val candidates = listOf(
            File("src/main/res/$localeDir"),
            File("app/src/main/res/$localeDir"),
        )
        return candidates.firstOrNull { it.isDirectory }
            ?: error("找不到資源目錄 $localeDir（工作目錄：${File(".").absolutePath}）")
    }
}
