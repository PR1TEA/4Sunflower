package dev.pr1tea.foursunflower.ui.reader

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import dev.pr1tea.foursunflower.markdown.model.Block

/**
 * 閱讀畫面。
 *
 * 目前只負責套上版面容器並把區塊交給 [MarkdownContent]；
 * 刻意不放標題列、按鈕或任何文案 —— 這些屬於後續的 UI 設計決策。
 * 內容也由呼叫端傳入，畫面本身不假設任何文件來源。
 */
@Composable
fun ReaderScreen(
    blocks: List<Block>,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        MarkdownContent(
            blocks = blocks,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        )
    }
}
