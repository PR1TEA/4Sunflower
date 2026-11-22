// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import android.content.Intent
import android.net.Uri
import android.os.Build

/**
 * 從外部 Intent 取出檔案 URI。
 *
 * 支援兩種來源：
 * - `ACTION_VIEW`：檔案管理員的「開啟方式」，URI 在 `intent.data`
 * - `ACTION_SEND`：分享面板，URI 在 `EXTRA_STREAM`，有些 App 只放在 `clipData`
 *
 * 只負責取出 URI，不讀取內容、也不假設權限能長期有效。
 */
object IntentUris {

    fun fileUri(intent: Intent?): Uri? {
        if (intent == null) return null
        return when (intent.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> intent.streamUri() ?: intent.clipDataUri()
            else -> null
        }
    }

    /** 分享的是純文字（沒有檔案）時為 true。 */
    fun hasSharedText(intent: Intent?): Boolean {
        if (intent == null || intent.action != Intent.ACTION_SEND) return false
        return intent.getCharSequenceExtra(Intent.EXTRA_TEXT) != null
    }

    private fun Intent.streamUri(): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(Intent.EXTRA_STREAM)
        }

    private fun Intent.clipDataUri(): Uri? {
        val clip = clipData ?: return null
        if (clip.itemCount == 0) return null
        return clip.getItemAt(0).uri
    }
}
