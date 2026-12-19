// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.markdown

import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URLDecoder
import java.util.zip.ZipFile

internal val LocalImageArchive = staticCompositionLocalOf<File?> { null }

private val imageTypes = mapOf(
    "jpg" to "image/jpeg", "jpeg" to "image/jpeg", "png" to "image/png",
    "webp" to "image/webp", "gif" to "image/gif",
)

/** 只產生 ZIP 項目名稱，不將 Markdown 目的地傳給檔案系統或 URI 處理器。 */
internal fun imageEntryName(destination: String): String? {
    val path = try {
        // URLDecoder 將 + 視為表單空格，但路徑中的 + 就是檔名的一部分。
        URLDecoder.decode(destination.replace("+", "%2B"), "UTF-8")
    } catch (_: IllegalArgumentException) {
        return null
    }
    if (path.any { it.isISOControl() || it in ":\\?#" }) return null
    val parts = path.split('/')
    if (parts.any { it.isEmpty() || it == ".." }) return null
    if (parts.last().substringAfterLast('.', "").lowercase() !in imageTypes) return null
    return parts.filterNot { it == "." }.joinToString("/")
}

/** 以 2 的冪取樣，兼顧顯示尺寸與記憶體上限（含超長圖片）。 */
internal fun imageSampleSize(width: Int, height: Int, displayWidth: Int, displayHeight: Int): Int {
    var sample = 1
    while (width / sample >= displayWidth.coerceAtLeast(1) * 2L ||
        height / sample >= displayHeight.coerceAtLeast(1) * 2L ||
        maxOf(width, height) / sample > 4096 ||
        (width / sample).toLong() * (height / sample) > 2_097_152L
    ) {
        sample *= 2
    }
    return sample
}

private val decodeSlots = Semaphore(2)

@Composable
internal fun rememberArchiveImage(archive: File, destination: String, width: Int, height: Int): ImageBitmap? =
    key(archive, destination, width, height) {
        produceState<ImageBitmap?>(null) {
            value = decodeSlots.withPermit {
                withContext(Dispatchers.IO) { decodeImage(archive, destination, width, height) }
            }
        }.value
    }

private fun decodeImage(archive: File, destination: String, width: Int, height: Int): ImageBitmap? {
    val name = imageEntryName(destination) ?: return null
    return try {
        ZipFile(archive).use { zip ->
            val entry = zip.getEntry(name) ?: return null
            if (entry.isDirectory) return null
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            zip.getInputStream(entry).use { BitmapFactory.decodeStream(it, null, options) }
            if (options.outWidth <= 0 || options.outHeight <= 0 ||
                options.outMimeType != imageTypes[name.substringAfterLast('.').lowercase()]
            ) return null

            options.inJustDecodeBounds = false
            options.inSampleSize = imageSampleSize(options.outWidth, options.outHeight, width, height)
            zip.getInputStream(entry).use { BitmapFactory.decodeStream(it, null, options)?.asImageBitmap() }
        }
    } catch (_: IOException) {
        null
    } catch (_: IllegalArgumentException) {
        null
    } catch (_: OutOfMemoryError) {
        // 低記憶體裝置即使取樣後仍可能無法配置 Bitmap，保留替代文字。
        null
    }
}
