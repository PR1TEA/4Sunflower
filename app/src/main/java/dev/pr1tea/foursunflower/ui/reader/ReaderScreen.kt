// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.domain.model.ReaderFontSize
import dev.pr1tea.foursunflower.domain.model.ReaderLineSpacing
import dev.pr1tea.foursunflower.markdown.model.Block

/**
 * 閱讀畫面。
 *
 * - 依使用者設定縮放閱讀內容的字級與行距（介面其餘部分不受影響）
 * - 記住上次讀到的區塊，下次開啟時回到同一位置
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    title: String,
    blocks: List<Block>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: ReaderFontSize = ReaderFontSize.Normal,
    lineSpacing: ReaderLineSpacing = ReaderLineSpacing.Normal,
    initialItemIndex: Int = 0,
    onProgressChange: (Int) -> Unit = {},
) {
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialItemIndex.coerceIn(0, blocks.lastIndex.coerceAtLeast(0)),
    )

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect(onProgressChange)
    }

    val baseTypography = MaterialTheme.typography
    val readerTypography = remember(baseTypography, fontSize, lineSpacing) {
        baseTypography.scaledFor(
            fontScale = fontSize.scale,
            lineHeightMultiplier = lineSpacing.multiplier,
        )
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    titleContentColor = MaterialTheme.colorScheme.onBackground,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        },
    ) { innerPadding ->
        MaterialTheme(
            colorScheme = MaterialTheme.colorScheme,
            typography = readerTypography,
        ) {
            MarkdownContent(
                blocks = blocks,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                listState = listState,
            )
        }
    }
}
