// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.common

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime
import java.time.ZoneId

class RelativeTimeTest {

    private val now = 1_700_000_000_000L
    private val zone = ZoneId.of("UTC")

    private fun timeOf(timestamp: Long) = relativeTime(timestamp = timestamp, now = now, zone = zone)

    @Test
    fun `不到一分鐘顯示剛剛`() {
        assertEquals(RelativeTime.JustNow, timeOf(now - 30_000))
        assertEquals(RelativeTime.JustNow, timeOf(now))
    }

    @Test
    fun `裝置時間被調快時仍視為剛剛`() {
        assertEquals(RelativeTime.JustNow, timeOf(now + 10_000))
    }

    @Test
    fun `分鐘`() {
        assertEquals(RelativeTime.Minutes(1), timeOf(now - 60_000))
        assertEquals(RelativeTime.Minutes(59), timeOf(now - 59 * 60_000))
    }

    @Test
    fun `小時`() {
        assertEquals(RelativeTime.Hours(1), timeOf(now - 60 * 60_000))
        assertEquals(RelativeTime.Hours(23), timeOf(now - 23 * 60 * 60_000))
    }

    @Test
    fun `天`() {
        assertEquals(RelativeTime.Days(1), timeOf(now - 24 * 60 * 60_000))
        assertEquals(RelativeTime.Days(6), timeOf(now - 6 * 24 * 60 * 60_000))
    }

    @Test
    fun `超過一週顯示日期`() {
        val timestamp = now - 10 * 24 * 60 * 60_000L
        val expected = LocalDateTime.ofInstant(
            java.time.Instant.ofEpochMilli(timestamp),
            zone,
        )

        assertEquals(
            RelativeTime.Date(expected.year, expected.monthValue, expected.dayOfMonth),
            timeOf(timestamp),
        )
    }
}
