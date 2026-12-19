// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.markdown

import dev.pr1tea.foursunflower.markdown.model.Inline
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveImageTest {
    @Test
    fun `無法取得圖片時保留替代文字或者檔名`() {
        val text = listOf(
            Inline.Text("前"), Inline.Image("./missing.png", "替代文字"),
            Inline.Text("後"), Inline.Image("./images/空白.jpg", ""),
        ).toAnnotatedString()
        assertEquals("前替代文字後空白.jpg", text.text)
    }

    @Test
    fun `相對路徑允許子目錄以及含空白和加號的檔名`() {
        assertEquals("xxx.jpg", imageEntryName("./xxx.jpg"))
        assertEquals("圖/夏 天/a+b.PNG", imageEntryName("圖/./夏%20天/a+b.PNG"))
        for (extension in listOf("jpg", "jpeg", "webp", "gif")) {
            assertEquals("a.$extension", imageEntryName("a.$extension"))
        }
    }

    @Test
    fun `拒絕網路與外部路徑以及不支援的圖片類型`() {
        for (path in listOf(
            "", "../a.jpg", "a/../b.png", "%2e%2e%2fa.jpg", "./../a.gif", "/a.png",
            "//host/a.png", "https://host/a.jpg", "https%3A%2F%2Fhost/a.jpg", "file:///a.jpg",
            "content://media/a.gif", "data:image/png;base64,a.jpg", "C:\\a.png", "a%5Cb.jpg",
            "a//b.jpg", "bad%xx.png", "a%00.png", "a.svg", "a.jpg.exe", "a.png?x=b.jpg",
        )) {
            assertNull(path, imageEntryName(path))
        }
    }

    @Test
    fun `依顯示寬度取樣並限制長圖和大圖像素數`() {
        assertEquals(1, imageSampleSize(640, 480, 1080, 1080))
        assertEquals(4, imageSampleSize(4000, 3000, 800, 800))
        assertEquals(8, imageSampleSize(200, 30000, 1080, 3240))
        assertEquals(32, imageSampleSize(200, 30000, 500, 500))
        assertEquals(8, imageSampleSize(8000, 8000, 4000, 4000))
    }
}
