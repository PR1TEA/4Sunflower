// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import android.os.Bundle
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * 外部文件 id 的狀態保存。
 *
 * 回歸測試：`Bundle.getLong(key)` 在 key 不存在時回傳 0，若沒有帶預設值過濾，
 * Activity 每次重建都會誤開 id = 0 的文件，出現「無法開啟這份文件」的錯誤畫面
 * （切換語言、旋轉螢幕都會踩到）。
 */
@RunWith(AndroidJUnit4::class)
class IncomingDocumentStateTest {

    @Test
    fun absentKeyReturnsNull() {
        assertNull(readIncomingDocumentId(Bundle()))
        assertNull(readIncomingDocumentId(null))
    }

    @Test
    fun savedDocumentIdIsRestored() {
        val state = Bundle().apply { putIncomingDocumentId(42L) }

        assertEquals(42L, readIncomingDocumentId(state))
    }

    @Test
    fun sentinelValueIsTreatedAsNoDocument() {
        val state = Bundle().apply {
            putLong(STATE_INCOMING_DOCUMENT_ID, NO_DOCUMENT_ID)
        }

        assertNull(readIncomingDocumentId(state))
    }

    @Test
    fun nullDocumentIdIsNotStored() {
        val state = Bundle().apply { putIncomingDocumentId(null) }

        assertNull(readIncomingDocumentId(state))
    }
}
