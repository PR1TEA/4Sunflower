// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.files.ContentUriImporter
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.repository.CategoryRepository
import dev.pr1tea.foursunflower.data.repository.DocumentRepository
import dev.pr1tea.foursunflower.data.repository.TagRepository
import dev.pr1tea.foursunflower.domain.model.AppLanguage
import dev.pr1tea.foursunflower.domain.model.ImportResult
import dev.pr1tea.foursunflower.domain.model.ReaderFontSize
import dev.pr1tea.foursunflower.domain.model.ReaderLineSpacing
import dev.pr1tea.foursunflower.domain.model.RejectReason
import dev.pr1tea.foursunflower.ui.category.CategoryDocumentsScreen
import dev.pr1tea.foursunflower.ui.category.CategoryScreen
import dev.pr1tea.foursunflower.ui.library.LibraryScreen
import dev.pr1tea.foursunflower.ui.notes.NotesHome
import dev.pr1tea.foursunflower.ui.reader.ReaderRoute
import dev.pr1tea.foursunflower.ui.settings.SettingsScreen
import dev.pr1tea.foursunflower.ui.tags.TagDocumentsScreen
import dev.pr1tea.foursunflower.ui.tags.TagScreen
import dev.pr1tea.foursunflower.ui.theme.ThemeMode
import kotlinx.coroutines.launch

/**
 * 底部導覽的四個頁面。
 */
enum class HomeTab {
    Library,
    Notes,
    Tags,
    Categories,
    Settings,
}

/**
 * App 的畫面切換。
 *
 * - 書庫 / 標籤 / 分類 / 設定：底部導覽
 * - 閱讀畫面與外部 Intent 帶來的文件：覆蓋整頁
 */
@Composable
fun AppRoot(
    documentRepository: DocumentRepository,
    categoryRepository: CategoryRepository,
    tagRepository: TagRepository,
    contentUriImporter: ContentUriImporter,
    themeMode: ThemeMode,
    incomingDocumentId: Long?,
    onIncomingDocumentClosed: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    fontSize: ReaderFontSize,
    onFontSizeChange: (ReaderFontSize) -> Unit,
    lineSpacing: ReaderLineSpacing,
    onLineSpacingChange: (ReaderLineSpacing) -> Unit,
    initialProgressOf: (Long) -> Int,
    onProgressChange: (Long, Int) -> Unit,
    appLanguage: AppLanguage,
    onAppLanguageChange: (AppLanguage) -> Unit,
    noteDao: NoteDao,
    onNoteImport: (Uri) -> Unit,
    onShare: (Long) -> Unit,
    onExportBackup: (Uri) -> Unit,
    onImportBackup: (Uri) -> Unit,
) {
    var openedDocumentId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.Library) }
    var openedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    var categoryRouteOpen by rememberSaveable { mutableStateOf(false) }
    var openedTagId by rememberSaveable { mutableStateOf<Long?>(null) }
    var tagRouteOpen by rememberSaveable { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val messageDuplicate = stringResource(R.string.import_duplicate)
    val messageUnsupported = stringResource(R.string.import_rejected_type)
    val messageInvalidArticle = stringResource(R.string.import_invalid_article)
    val messageTooLarge = stringResource(R.string.import_rejected_too_large)
    val messageEmpty = stringResource(R.string.import_rejected_empty)
    val messageUnreadable = stringResource(R.string.import_rejected_unreadable)
    val messageStorage = stringResource(R.string.import_rejected_storage)

    val pickDocument = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                if (contentUriImporter.isNoteFile(uri)) {
                    onNoteImport(uri)
                    return@launch
                }
                when (val result = contentUriImporter.import(uri)) {
                    is ImportResult.Imported -> openedDocumentId = result.documentId

                    is ImportResult.Duplicate -> {
                        // 已在書庫中：直接打開既有文件，並用 Toast 說明
                        Toast.makeText(context, messageDuplicate, Toast.LENGTH_SHORT).show()
                        openedDocumentId = result.documentId
                    }

                    is ImportResult.Rejected -> {
                        val message = when (result.reason) {
                            RejectReason.UNSUPPORTED_TYPE -> messageUnsupported
                            RejectReason.INVALID_ARTICLE -> messageInvalidArticle
                            RejectReason.TOO_LARGE -> messageTooLarge
                            RejectReason.EMPTY_FILE -> messageEmpty
                            RejectReason.UNREADABLE -> messageUnreadable
                            RejectReason.STORAGE_FAILED -> messageStorage
                        }
                        snackbarHostState.showSnackbar(message)
                    }
                }
            }
        }
    }

    val documentId = openedDocumentId
    val externalDocumentId = incomingDocumentId
    val tagId = openedTagId

    when {
        externalDocumentId != null -> {
            BackHandler { onIncomingDocumentClosed() }
            ReaderRoute(
                noteDao = noteDao,
                documentId = externalDocumentId,
                onShare = { onShare(externalDocumentId) },
                repository = documentRepository,
                onBack = onIncomingDocumentClosed,
                fontSize = fontSize,
                lineSpacing = lineSpacing,
                initialItemIndex = initialProgressOf(externalDocumentId),
                onProgressChange = { index -> onProgressChange(externalDocumentId, index) },
            )
        }

        documentId != null -> {
            BackHandler { openedDocumentId = null }
            ReaderRoute(
                noteDao = noteDao,
                documentId = documentId,
                onShare = { onShare(documentId) },
                repository = documentRepository,
                onBack = { openedDocumentId = null },
                fontSize = fontSize,
                lineSpacing = lineSpacing,
                initialItemIndex = initialProgressOf(documentId),
                onProgressChange = { index -> onProgressChange(documentId, index) },
            )
        }

        categoryRouteOpen -> {
            BackHandler { categoryRouteOpen = false }
            CategoryDocumentsScreen(
                categoryId = openedCategoryId,
                documentRepository = documentRepository,
                categoryRepository = categoryRepository,
                tagRepository = tagRepository,
                onOpenDocument = { openedDocumentId = it },
                onBack = { categoryRouteOpen = false },
            )
        }

        tagRouteOpen && tagId != null -> {
            BackHandler { tagRouteOpen = false }
            TagDocumentsScreen(
                tagId = tagId,
                documentRepository = documentRepository,
                tagRepository = tagRepository,
                onOpenDocument = { openedDocumentId = it },
                onBack = { tagRouteOpen = false },
            )
        }

        else -> {
            BackHandler(enabled = selectedTab != HomeTab.Library) {
                selectedTab = HomeTab.Library
            }

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                // 頂部 inset 由各頁的 TopAppBar 自行處理，避免內外層重複留白
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    HomeNavigationBar(
                        selected = selectedTab,
                        onSelect = { selectedTab = it },
                    )
                },
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    when (selectedTab) {
                        HomeTab.Library -> LibraryScreen(
                            repository = documentRepository,
                            categoryRepository = categoryRepository,
                            tagRepository = tagRepository,
                            onShare = onShare,
                            onImportClick = { pickDocument.launch(arrayOf("*/*")) },
                            onOpenDocument = { openedDocumentId = it },
                        )

                        HomeTab.Tags -> TagScreen(
                            repository = tagRepository,
                            onOpenTag = { tagId ->
                                openedTagId = tagId
                                tagRouteOpen = true
                            },
                        )

                        HomeTab.Categories -> CategoryScreen(
                            repository = categoryRepository,
                            onOpenCategory = { categoryId ->
                                openedCategoryId = categoryId
                                categoryRouteOpen = true
                            },
                        )

                        HomeTab.Notes -> NotesHome(
                            noteDao, onOpen = { openedDocumentId = it }, onImport = onNoteImport,
                        )

                        HomeTab.Settings -> SettingsScreen(
                            themeMode = themeMode,
                            onThemeModeChange = onThemeModeChange,
                            fontSize = fontSize,
                            onFontSizeChange = onFontSizeChange,
                            lineSpacing = lineSpacing,
                            onLineSpacingChange = onLineSpacingChange,
                            appLanguage = appLanguage,
                            onAppLanguageChange = onAppLanguageChange,
                            onExportBackup = onExportBackup,
                            onImportBackup = onImportBackup,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNavigationBar(selected: HomeTab, onSelect: (HomeTab) -> Unit) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedTextColor = MaterialTheme.colorScheme.secondary,
    )
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        NavigationBarItem(
            selected = selected == HomeTab.Library,
            colors = itemColors,
            onClick = { onSelect(HomeTab.Library) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_library),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.nav_library)) },
        )
        NavigationBarItem(
            selected = selected == HomeTab.Tags,
            colors = itemColors,
            onClick = { onSelect(HomeTab.Tags) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_tags),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.nav_tags)) },
        )
        NavigationBarItem(
            selected = selected == HomeTab.Categories,
            colors = itemColors,
            onClick = { onSelect(HomeTab.Categories) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_categories),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.nav_categories)) },
        )
        NavigationBarItem(
            selected = selected == HomeTab.Notes,
            colors = itemColors,
            onClick = { onSelect(HomeTab.Notes) },
            icon = { Icon(painterResource(R.drawable.ic_notes), contentDescription = null) },
            label = { Text(stringResource(R.string.nav_notes)) },
        )
        NavigationBarItem(
            selected = selected == HomeTab.Settings,
            colors = itemColors,
            onClick = { onSelect(HomeTab.Settings) },
            icon = {
                Icon(
                    painter = painterResource(R.drawable.ic_tune),
                    contentDescription = null,
                )
            },
            label = { Text(text = stringResource(R.string.nav_settings)) },
        )
    }
}
