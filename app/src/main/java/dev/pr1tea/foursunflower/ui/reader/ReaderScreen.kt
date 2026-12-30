// SPDX-License-Identifier: GPL-3.0-only
// Copyright (C) 2026 PR1TEA

package dev.pr1tea.foursunflower.ui.reader

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.pr1tea.foursunflower.R
import dev.pr1tea.foursunflower.data.local.dao.NoteDao
import dev.pr1tea.foursunflower.data.local.entity.Note
import dev.pr1tea.foursunflower.domain.model.ReaderFontSize
import dev.pr1tea.foursunflower.domain.model.ReaderLineSpacing
import dev.pr1tea.foursunflower.markdown.model.Block
import dev.pr1tea.foursunflower.ui.markdown.LocalImageArchive
import dev.pr1tea.foursunflower.ui.notes.*
import java.io.File
import kotlinx.coroutines.launch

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
    hash: String,
    noteDao: NoteDao,
    blocks: List<Block>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    modifier: Modifier = Modifier,
    fontSize: ReaderFontSize = ReaderFontSize.Normal,
    lineSpacing: ReaderLineSpacing = ReaderLineSpacing.Normal,
    initialItemIndex: Int = 0,
    imageArchive: File? = null,
    onProgressChange: (Int) -> Unit = {},
) {
    val notes by remember(hash, noteDao) { noteDao.observe(hash) }.collectAsState(emptyList())
    var showNotes by remember { mutableStateOf(false) }
    var marking by remember { mutableStateOf(false) }
    var passage by remember { mutableStateOf<Passage?>(null) }
    var editing by remember { mutableStateOf<Note?>(null) }
    BackHandler(marking) { marking = false }
    val marks = remember(notes, marking) {
        NoteMarks(
            notes.groupBy { it.path },
            if (marking) { selected ->
                passage = selected
                marking = false
            } else null,
            edit = { editing = it },
        )
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialItemIndex.coerceIn(0, blocks.lastIndex.coerceAtLeast(0)),
    )

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex }.collect(onProgressChange)
    }

    val toc = remember(blocks) { blocks.tableOfContents() }
    var showToc by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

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
                        text = if (marking) stringResource(R.string.notes_tap) else title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { if (marking) marking = false else onBack() }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_arrow_back),
                            contentDescription = stringResource(R.string.action_back),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { if (marking) marking = false else showNotes = true }) {
                        Icon(
                            painterResource(R.drawable.ic_notes),
                            contentDescription = stringResource(if (marking) R.string.action_cancel else R.string.notes_title),
                            tint = if (marking) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!marking) IconButton(onClick = onShare) {
                        Icon(
                            painter = painterResource(R.drawable.ic_share),
                            contentDescription = stringResource(R.string.action_share),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (!marking && toc.isNotEmpty()) {
                        IconButton(onClick = { showToc = true }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_toc),
                                contentDescription = stringResource(R.string.reader_toc),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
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
            CompositionLocalProvider(LocalImageArchive provides imageArchive, LocalNoteMarks provides marks) {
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

    if (passage != null || editing != null) {
        NoteEditor(noteDao, hash, title, editing, passage) { editing = null; passage = null }
    }
    if (showNotes) {
        NotesSheet(
            noteDao, hash, title, notes, onDismiss = { showNotes = false },
            onSelect = { showNotes = false; marking = true },
            onJump = { note ->
                val index = note.path.substringBefore('.').toIntOrNull()
                if (index != null && index in blocks.indices) {
                    showNotes = false
                    scope.launch { listState.animateScrollToItem(index) }
                }
            },
        )
    }

    if (showToc) {
        ModalBottomSheet(onDismissRequest = { showToc = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 32.dp),
            ) {
                Text(
                    text = stringResource(R.string.reader_toc),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Spacer(modifier = Modifier.height(8.dp))

                toc.forEach { entry ->
                    Text(
                        text = entry.title,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                showToc = false
                                scope.launch { listState.animateScrollToItem(entry.index) }
                            }
                            .padding(
                                start = ((entry.level - 1) * 12).dp,
                                top = 10.dp,
                                bottom = 10.dp,
                            ),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
