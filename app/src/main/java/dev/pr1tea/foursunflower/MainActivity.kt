package dev.pr1tea.foursunflower

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dev.pr1tea.foursunflower.ui.reader.ReaderScreen
import dev.pr1tea.foursunflower.ui.theme._4SunflowerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            _4SunflowerTheme {
                // 尚未接入文件來源，先傳入空清單；
                // 後續階段會在此取得文件並交給 MarkdownParser 解析成 List<Block>。
                ReaderScreen(blocks = emptyList())
            }
        }
    }
}
