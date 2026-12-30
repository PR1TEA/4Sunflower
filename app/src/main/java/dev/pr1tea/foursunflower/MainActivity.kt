// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import dev.pr1tea.foursunflower.data.backup.BackupResult
import dev.pr1tea.foursunflower.data.backup.FailureReason
import dev.pr1tea.foursunflower.data.backup.LibraryBackupManager
import dev.pr1tea.foursunflower.data.files.IntentUris
import dev.pr1tea.foursunflower.data.local.AppDatabase
import dev.pr1tea.foursunflower.domain.model.AppLanguage
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.RejectReason
import dev.pr1tea.foursunflower.ui.AppRoot
import dev.pr1tea.foursunflower.ui.common.withAppLanguage
import dev.pr1tea.foursunflower.ui.notes.NoteImport
import dev.pr1tea.foursunflower.ui.theme.FourSunflowerTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {

    private var noteUri by mutableStateOf<Uri?>(null)
    private var shareJob: Job? = null
    private lateinit var preferences: AppPreferences
    private lateinit var graph: AppGraph
    private lateinit var backupManager: LibraryBackupManager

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
        backupManager = LibraryBackupManager(
            context = this,
            database = graph.database,
            databaseFile = getDatabasePath(AppDatabase.DATABASE_NAME),
            storage = graph.storage,
        )
        incomingDocumentId = readIncomingDocumentId(savedInstanceState)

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
                    noteDao = graph.database.noteDao(),
                    onNoteImport = { noteUri = it },
                    onShare = ::shareArticle,
                    onExportBackup = ::exportBackup,
                    onImportBackup = ::importBackup,
                )
                noteUri?.let { uri ->
                    NoteImport(uri, graph.database.noteDao()) { noteUri = null }
                }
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
        outState.putIncomingDocumentId(incomingDocumentId)
    }

    /**
     * 處理 ACTION_VIEW / ACTION_SEND。
     *
     * URI 的讀取權限只在本次 Activity 存活期間有效，所以匯入必須**立刻**開始，
     * 不能丟給 Worker 或延後處理。匯入完成後，即使來源 URI 失效，
     * 書庫裡的副本仍然可以閱讀。
     */
    private fun exportBackup(uri: Uri) {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openOutputStream(uri)?.use { backupManager.export(it) }
                }.getOrNull() ?: BackupResult.Failure(FailureReason.IO)
            }
            val message = when (result) {
                BackupResult.Success -> R.string.backup_export_success
                is BackupResult.Failure -> R.string.backup_export_failed
            }
            Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
        }
    }

    private fun importBackup(uri: Uri) {
        lifecycleScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    contentResolver.openInputStream(uri)?.use { backupManager.restore(it) }
                }.getOrNull() ?: BackupResult.Failure(FailureReason.IO)
            }

            if (result is BackupResult.Success) {
                Toast.makeText(this@MainActivity, R.string.backup_import_success, Toast.LENGTH_LONG).show()
                // 資料庫檔案已被替換，重建容器與 Activity
                AppGraph.reset()
                recreate()
            } else {
                val reason = (result as? BackupResult.Failure)?.reason
                val message = if (reason == FailureReason.UNSUPPORTED_VERSION) {
                    R.string.backup_import_incompatible
                } else {
                    R.string.backup_import_failed
                }
                Toast.makeText(this@MainActivity, message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun shareArticle(documentId: Long) {
        if (shareJob?.isActive == true) return
        shareJob = lifecycleScope.launch {
            try {
                val send = graph.articleSharing.sendIntent(documentId)
                val chooser = Intent.createChooser(send, getString(R.string.action_share))
                // Avoid offering our own import action as a share destination.
                chooser.putExtra(Intent.EXTRA_EXCLUDE_COMPONENTS, arrayOf(componentName))
                startActivity(chooser)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, R.string.share_failed, Toast.LENGTH_LONG).show()
            }
        }
    }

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
            if (graph.contentUriImporter.isNoteFile(uri)) {
                noteUri = uri
                return@launch
            }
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
        RejectReason.INVALID_ARTICLE -> R.string.import_invalid_article
        RejectReason.TOO_LARGE -> R.string.import_rejected_too_large
        RejectReason.EMPTY_FILE -> R.string.import_rejected_empty
        RejectReason.UNREADABLE -> R.string.import_rejected_unreadable
        RejectReason.STORAGE_FAILED -> R.string.import_rejected_storage
    }
}
