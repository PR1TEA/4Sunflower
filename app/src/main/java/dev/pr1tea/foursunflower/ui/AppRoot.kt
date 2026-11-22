package dev.pr1tea.foursunflower.ui

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import dev.pr1tea.foursunflower.data.IncomingDocument
import dev.pr1tea.foursunflower.data.LibraryDocument
import dev.pr1tea.foursunflower.ui.library.LibraryScreen
import dev.pr1tea.foursunflower.ui.reader.ReaderScreen
import dev.pr1tea.foursunflower.ui.settings.SettingsScreen
import dev.pr1tea.foursunflower.ui.theme.ThemeMode

/**
 * App 的畫面切換。
 *
 * 目前只有三個畫面，用最少的狀態處理即可；
 * 若之後增加到需要深層連結或返回堆疊，再換成 Navigation Compose。
 */
@Composable
fun AppRoot(
    documents: List<LibraryDocument>,
    themeMode: ThemeMode,
    incomingDocument: IncomingDocument?,
    onIncomingDocumentClosed: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
) {
    var openedDocumentId by rememberSaveable { mutableStateOf<String?>(null) }
    var settingsVisible by rememberSaveable { mutableStateOf(false) }

    val openedDocument = openedDocumentId?.let { id -> documents.firstOrNull { it.id == id } }

    when {
        // 由外部開啟或分享進來的文件優先顯示
        incomingDocument != null -> {
            BackHandler { onIncomingDocumentClosed() }
            ReaderScreen(
                title = incomingDocument.title,
                blocks = incomingDocument.blocks,
                onBack = onIncomingDocumentClosed,
            )
        }

        settingsVisible -> {
            BackHandler { settingsVisible = false }
            SettingsScreen(
                themeMode = themeMode,
                onThemeModeChange = onThemeModeChange,
                onBack = { settingsVisible = false },
            )
        }

        openedDocument != null -> {
            BackHandler { openedDocumentId = null }
            ReaderScreen(
                title = openedDocument.title,
                blocks = openedDocument.blocks,
                onBack = { openedDocumentId = null },
            )
        }

        else -> LibraryScreen(
            documents = documents,
            onOpenDocument = { openedDocumentId = it },
            onOpenSettings = { settingsVisible = true },
        )
    }
}
