// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.data.files

import android.content.ClipData
import android.content.Intent
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 外部 Intent 的 URI 抽取。
 *
 * 對應規格中的：
 * - 從第三方 ACTION_VIEW 導入
 * - 從 ACTION_SEND 接收文件
 */
@RunWith(AndroidJUnit4::class)
class IntentUrisTest {

    private val noteUri: Uri = Uri.parse("content://downloads/note.md")

    @Test
    fun viewIntentUsesDataUri() {
        val intent = Intent(Intent.ACTION_VIEW, noteUri)

        assertEquals(noteUri, IntentUris.fileUri(intent))
        assertTrue(!IntentUris.hasSharedText(intent))
    }

    @Test
    fun viewIntentWithoutDataReturnsNull() {
        assertNull(IntentUris.fileUri(Intent(Intent.ACTION_VIEW)))
    }

    @Test
    fun sendIntentUsesExtraStream() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            putExtra(Intent.EXTRA_STREAM, noteUri)
        }

        assertEquals(noteUri, IntentUris.fileUri(intent))
    }

    @Test
    fun sendIntentFallsBackToClipData() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/markdown"
            clipData = ClipData.newRawUri("note.md", noteUri)
        }

        assertEquals(noteUri, IntentUris.fileUri(intent))
    }

    @Test
    fun plainTextShareHasNoUri() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "只有文字，沒有檔案")
        }

        assertNull(IntentUris.fileUri(intent))
        assertTrue(IntentUris.hasSharedText(intent))
    }

    @Test
    fun unrelatedIntentReturnsNull() {
        assertNull(IntentUris.fileUri(Intent(Intent.ACTION_MAIN)))
        assertNull(IntentUris.fileUri(null))
    }
}
