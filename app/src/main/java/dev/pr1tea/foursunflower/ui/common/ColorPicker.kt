// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R

/**
 * 分類與標籤共用的顏色選項。
 *
 * 都是低飽和度的暖色／中性色，與主題的太陽花色調一致；
 * 以 ARGB 存進資料庫，因此切換深色模式也不會跑掉。
 */
val LabelPalette: List<Long> = listOf(
    0xFF8A6A3B, // 赭黃
    0xFF5B6B4F, // 鼠尾草綠
    0xFF7A5A62, // 藕紫
    0xFF5C6B7A, // 霧藍
    0xFF8C5A3C, // 陶土
    0xFF6B5B8A, // 灰紫
    0xFF4F6B63, // 灰綠
    0xFF8A6B6B, // 玫瑰灰
)

/** 一列可選顏色；選中的會加一圈外框與勾選符號。 */
@Composable
fun ColorPickerRow(
    selectedColor: Long,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        LabelPalette.forEach { color ->
            val selected = color == selectedColor
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(Color(color), CircleShape)
                    .then(
                        if (selected) {
                            Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                        } else {
                            Modifier
                        },
                    )
                    .clickable { onSelect(color) },
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
