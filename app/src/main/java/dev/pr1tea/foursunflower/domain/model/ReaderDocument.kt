// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.domain.model

import dev.pr1tea.foursunflower.markdown.model.Block

/**
 * 已載入、可閱讀的文件。
 *
 * 解析完成的 AST 直接放在這裡，`ReaderScreen` 只認得 `List<Block>`，
 * 不需要知道檔案從哪裡來。
 */
data class ReaderDocument(
    val id: Long,
    val title: String,
    val blocks: List<Block>,
    val contentHash: String,
    val imageArchive: java.io.File? = null,
)
