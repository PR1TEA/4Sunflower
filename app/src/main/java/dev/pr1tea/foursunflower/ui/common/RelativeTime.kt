// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import dev.pr1tea.foursunflower.R
import java.time.Instant
import java.time.ZoneId

/**
 * 「最近閱讀時間」的顯示單位。
 *
 * 抽成資料型別是為了能在 JVM 上測試邊界（剛好 59 秒、剛好 1 小時……），
 * 不需要 Android 或裝置。
 */
sealed interface RelativeTime {
    data object JustNow : RelativeTime
    data class Minutes(val value: Int) : RelativeTime
    data class Hours(val value: Int) : RelativeTime
    data class Days(val value: Int) : RelativeTime
    data class Date(val year: Int, val month: Int, val day: Int) : RelativeTime
}

private const val MINUTE = 60_000L
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR
private const val WEEK = 7 * DAY

/**
 * 把時間戳轉成相對時間。[now] 可注入，方便測試。
 */
fun relativeTime(
    timestamp: Long,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault(),
): RelativeTime {
    // 裝置時間被調快時 diff 會是負數，一律視為「剛剛」
    val diff = (now - timestamp).coerceAtLeast(0)

    return when {
        diff < MINUTE -> RelativeTime.JustNow
        diff < HOUR -> RelativeTime.Minutes((diff / MINUTE).toInt())
        diff < DAY -> RelativeTime.Hours((diff / HOUR).toInt())
        diff < WEEK -> RelativeTime.Days((diff / DAY).toInt())
        else -> {
            val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
            RelativeTime.Date(date.year, date.monthValue, date.dayOfMonth)
        }
    }
}

/** 相對時間的中文字串。 */
@Composable
fun relativeTimeLabel(timestamp: Long, now: Long = System.currentTimeMillis()): String =
    when (val time = relativeTime(timestamp, now)) {
        RelativeTime.JustNow -> stringResource(R.string.time_just_now)
        is RelativeTime.Minutes -> stringResource(R.string.time_minutes_ago, time.value)
        is RelativeTime.Hours -> stringResource(R.string.time_hours_ago, time.value)
        is RelativeTime.Days -> stringResource(R.string.time_days_ago, time.value)
        is RelativeTime.Date -> "%04d/%02d/%02d".format(time.year, time.month, time.day)
    }
