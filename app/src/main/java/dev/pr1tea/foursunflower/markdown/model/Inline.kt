// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.markdown.model

/**
 * Markdown 的行內節點（inline）。
 *
 * 這是解析器與渲染層之間的唯一契約：渲染層只認識這裡的型別，
 * 不依賴任何特定解析器的實作細節。
 */
sealed interface Inline {

    /** 純文字。 */
    data class Text(val text: String) : Inline

    /** 粗體，例如 `**文字**`。 */
    data class Strong(val children: List<Inline>) : Inline

    /** 斜體，例如 `*文字*`。 */
    data class Emphasis(val children: List<Inline>) : Inline

    /** 行內程式碼，例如 `` `code` ``。 */
    data class Code(val code: String) : Inline

    /** 連結，例如 `[文字](https://example.com)`。 */
    data class Link(val destination: String, val children: List<Inline>) : Inline

    /** 圖片，例如 `![文字](./images/photo.jpg)`。目的地只由閱讀器解析。 */
    data class Image(val destination: String, val alt: String) : Inline
}
