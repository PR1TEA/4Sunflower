// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import dev.pr1tea.foursunflower.data.AppGraph
import dev.pr1tea.foursunflower.data.AppPreferences
import dev.pr1tea.foursunflower.data.files.IntentUris
import dev.pr1tea.foursunflower.domain.model.AppLanguage
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.RejectReason
import dev.pr1tea.foursunflower.ui.AppRoot
import dev.pr1tea.foursunflower.ui.common.withAppLanguage
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private lateinit var preferences: AppPreferences
    private lateinit var graph: AppGraph

    /** 由外部開啟並匯入後，要直接顯示的文件。 */
    private var incomingDocumentId by mutableStateOf<Long?>(null)

    /**
     * 套用 App 內選擇的語言。選「跟隨系統」時不改寫 Context，
     * 讓系統（含 Android 13+ 的個別 App 語言設定）決定。
     */
    override fun attachBaseContext(newBase: Context) {
        val language = runCatching { AppPreferences(newBase).language() }
            .getOrDefault(AppLanguage.System)
        super.attachBaseContext(newBase.withAppLanguage(language))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        preferences = AppPreferences(this)
        graph = AppGraph.get(this)
        incomingDocumentId = savedInstanceState?.getLong(STATE_INCOMING_DOCUMENT_ID)
            ?.takeIf { it != NO_DOCUMENT_ID }

        lifecycleScope.launch(Dispatchers.IO) {
            graph.initialize()
        }

        // 螢幕旋轉等重建時不再重跑一次匯入
        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        }

        setContent {
            var themeMode by rememberSaveable { mutableStateOf(preferences.themeMode()) }
            var fontSize by rememberSaveable { mutableStateOf(preferences.fontSize()) }
            var lineSpacing by rememberSaveable { mutableStateOf(preferences.lineSpacing()) }

            FourSunflowerTheme(themeMode = themeMode) {
                AppRoot(
                    documentRepository = graph.documentRepository,
                    categoryRepository = graph.categoryRepository,
                    tagRepository = graph.tagRepository,
                    contentUriImporter = graph.contentUriImporter,
                    themeMode = themeMode,
                    incomingDocumentId = incomingDocumentId,
                    onIncomingDocumentClosed = { incomingDocumentId = null },
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        preferences.setThemeMode(mode)
                    },
                    fontSize = fontSize,
                    onFontSizeChange = { size ->
                        fontSize = size
                        preferences.setFontSize(size)
                    },
                    lineSpacing = lineSpacing,
                    onLineSpacingChange = { spacing ->
                        lineSpacing = spacing
                        preferences.setLineSpacing(spacing)
                    },
                    initialProgressOf = { documentId -> preferences.readingProgress(documentId) },
                    onProgressChange = { documentId, index ->
                        preferences.setReadingProgress(documentId, index)
                    },
                    appLanguage = preferences.language(),
                    onAppLanguageChange = { language ->
                        preferences.setLanguage(language)
                        // 重新建立 Activity，讓 attachBaseContext 套用新的 locale
                        recreate()
                    },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        incomingDocumentId?.let { outState.putLong(STATE_INCOMING_DOCUMENT_ID, it) }
    }

    /**
     * 處理 ACTION_VIEW / ACTION_SEND。
     *
     * URI 的讀取權限只在本次 Activity 存活期間有效，所以匯入必須**立刻**開始，
     * 不能丟給 Worker 或延後處理。匯入完成後，即使來源 URI 失效，
     * 書庫裡的副本仍然可以閱讀。
     */
    private fun handleIncomingIntent(intent: Intent?) {
        if (intent == null) return
        if (intent.action != Intent.ACTION_VIEW && intent.action != Intent.ACTION_SEND) return

        val uri = IntentUris.fileUri(intent)
        if (uri == null) {
            val message = if (IntentUris.hasSharedText(intent)) {
                R.string.import_rejected_text_only
            } else {
                R.string.import_rejected_unreadable
            }
            Toast.makeText(this, message, Toast.LENGTH_LONG).show()
            return
        }

        // 已經拿到 URI，先把來源 Intent 換掉，避免重建時重複匯入
        setIntent(Intent(Intent.ACTION_MAIN))

        lifecycleScope.launch {
            when (val result = graph.contentUriImporter.import(uri)) {
                is ImportResult.Imported -> incomingDocumentId = result.documentId

                is ImportResult.Duplicate -> {
                    Toast.makeText(this@MainActivity, R.string.import_duplicate, Toast.LENGTH_SHORT).show()
                    incomingDocumentId = result.documentId
                }

                is ImportResult.Rejected -> Toast.makeText(
                    this@MainActivity,
                    result.reason.messageRes(),
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private fun RejectReason.messageRes(): Int = when (this) {
        RejectReason.UNSUPPORTED_TYPE -> R.string.import_rejected_type
        RejectReason.TOO_LARGE -> R.string.import_rejected_too_large
        RejectReason.EMPTY_FILE -> R.string.import_rejected_empty
        RejectReason.UNREADABLE -> R.string.import_rejected_unreadable
        RejectReason.STORAGE_FAILED -> R.string.import_rejected_storage
    }

    private companion object {
        const val STATE_INCOMING_DOCUMENT_ID = "incoming_document_id"
        const val NO_DOCUMENT_ID = -1L
    }
}
