// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.isUnspecified
import androidx.compose.ui.unit.sp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderTypographyTest {

    @Test
    fun `字級與行高會依倍率縮放`() {
        val typography = Typography(
            bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 26.sp),
        )

        val scaled = typography.scaledFor(fontScale = 1.3f, lineHeightMultiplier = 1.5f)

        assertEquals(16f * 1.3f, scaled.bodyLarge.fontSize.value, 0.001f)
        assertEquals(26f * 1.3f * 1.5f, scaled.bodyLarge.lineHeight.value, 0.001f)
    }

    @Test
    fun `未指定行高時保持未指定`() {
        val typography = Typography(
            bodyLarge = TextStyle(fontSize = 16.sp),
        )

        val scaled = typography.scaledFor(fontScale = 1.15f, lineHeightMultiplier = 1.25f)

        assertTrue(scaled.bodyLarge.lineHeight.isUnspecified)
        assertEquals(16f * 1.15f, scaled.bodyLarge.fontSize.value, 0.001f)
    }

    @Test
    fun `倍率為 1 時尺寸不變`() {
        val typography = Typography()

        val scaled = typography.scaledFor(fontScale = 1f, lineHeightMultiplier = 1f)

        assertEquals(typography.bodyLarge.fontSize.value, scaled.bodyLarge.fontSize.value, 0.001f)
        assertEquals(typography.bodyLarge.lineHeight.value, scaled.bodyLarge.lineHeight.value, 0.001f)
        assertEquals(typography.headlineLarge.fontSize.value, scaled.headlineLarge.fontSize.value, 0.001f)
    }
}
