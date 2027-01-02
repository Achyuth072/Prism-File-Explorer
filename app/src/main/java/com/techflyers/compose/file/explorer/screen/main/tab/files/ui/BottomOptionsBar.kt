package com.techflyers.compose.file.explorer.screen.main.tab.files.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Share
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog.SelectionRibbonSettingsDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingToolbarDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import com.techflyers.compose.file.explorer.common.icons.getSortIcon
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.block
import com.techflyers.compose.file.explorer.common.detectVerticalSwipe
import com.techflyers.compose.file.explorer.common.ui.Space
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.task.CopyTask
import com.techflyers.compose.file.explorer.screen.main.tab.files.task.CopyTaskParameters
import com.techflyers.compose.file.explorer.screen.share.getSharedFileName
import com.techflyers.compose.file.explorer.screen.share.saveSharedFilesToFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class BottomBarMode { SHARE, SELECTION, NONE }

private fun resolveFloatingBarMode(tab: FilesTab): BottomBarMode {
    val isShareModeActive = globalClass.isShareMode &&
        (globalClass.shareUris.isNotEmpty() || !globalClass.shareText.isNullOrEmpty())
    return when {
        isShareModeActive -> BottomBarMode.SHARE
        tab.selectedFiles.isNotEmpty() -> BottomBarMode.SELECTION
        else -> BottomBarMode.NONE
    }
}

@Composable
internal fun rememberFloatingBottomBarPadding(tab: FilesTab): Dp {
    val mode = resolveFloatingBarMode(tab)
    val isTwoRows = globalClass.preferencesManager.selectionRibbonTwoRows
    return when {
        mode == BottomBarMode.SHARE -> 128.dp
        mode == BottomBarMode.SELECTION && isTwoRows -> 144.dp
        mode == BottomBarMode.SELECTION -> 96.dp
        else -> 0.dp
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FloatingBottomOptionsBar(
    tab: FilesTab,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val motionScheme = MaterialTheme.motionScheme
    val bottomOptionsBarState by tab.bottomOptionsBarState.collectAsState()
    val isRecycleBin = bottomOptionsBarState.showEmptyRecycleBinButton || (tab.activeFolder is LocalFileHolder &&
            ((tab.activeFolder as LocalFileHolder).hasParent(globalClass.recycleBinDir) ||
                    tab.activeFolder.uniquePath == globalClass.recycleBinDir.uniquePath))

    var showSettingsDialog by remember { mutableStateOf(false) }

    val activeBarMode = resolveFloatingBarMode(tab)
    val showSelectionRibbon = activeBarMode == BottomBarMode.SELECTION
    var lastSelectionWasRecycleBin by remember { mutableStateOf(isRecycleBin) }
    SideEffect {
        if (showSelectionRibbon) {
            lastSelectionWasRecycleBin = isRecycleBin
        }
    }
    val displayRecycleBin = if (showSelectionRibbon) isRecycleBin else lastSelectionWasRecycleBin

    AnimatedContent(
        targetState = activeBarMode,
        modifier = modifier,
        contentAlignment = Alignment.BottomCenter,
        transitionSpec = {
            val enter = slideInVertically(
                animationSpec = motionScheme.defaultSpatialSpec(),
                initialOffsetY = { it }
            ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec())
            val exit = slideOutVertically(
                animationSpec = motionScheme.fastSpatialSpec(),
                targetOffsetY = { it }
            ) + fadeOut(animationSpec = motionScheme.fastEffectsSpec())
            when {
                targetState == BottomBarMode.NONE -> EnterTransition.None togetherWith exit
                initialState == BottomBarMode.NONE -> enter togetherWith ExitTransition.None
                else -> enter togetherWith exit
            }
        },
        label = "floatingBottomOptionsBarMode"
    ) { barMode ->
        when (barMode) {
            BottomBarMode.SHARE -> ShareModeSaveBar(tab)
            BottomBarMode.SELECTION -> {
        val isTwoRows = globalClass.preferencesManager.selectionRibbonTwoRows
        val selectionConfigs = remember(globalClass.preferencesManager.selectionRibbonActions) {
            BottomBarConfigUtils.parseSelectionActions(globalClass.preferencesManager.selectionRibbonActions)
        }
        val enabledSelectionActions = selectionConfigs.filter { it.isEnabled }
        val useTwoRowPill = !displayRecycleBin && isTwoRows && enabledSelectionActions.size > 2

        val ribbonInteractionModifier = Modifier
            .combinedClickable(
                onClick = {},
                onLongClick = { showSettingsDialog = true }
            )
            .then(
                if (!globalClass.preferencesManager.disableNavigationGestures) {
                    Modifier.detectVerticalSwipe(
                        onSwipeUp = {
                            tab.selectedFiles.values.firstOrNull()?.let {
                                tab.toggleFileOptionsMenu(it)
                            }
                        }
                    )
                } else Modifier
            )

        @OptIn(ExperimentalMaterial3Api::class)
        @Composable
        fun SelectionRibbonIconButton(
            tooltip: String,
            modifier: Modifier = Modifier,
            onClick: () -> Unit,
            content: @Composable () -> Unit
        ) {
            Box(
                modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    tooltip = { PlainTooltip { Text(tooltip) } },
                    state = rememberTooltipState()
                ) {
                    IconButton(
                        modifier = Modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
                        onClick = { if (showSelectionRibbon) onClick() }
                    ) {
                        content()
                    }
                }
            }
        }

        @Composable
        fun RenderTransferSelectionItem(
            labelRes: Int,
            icon: ImageVector,
            deleteSourceFiles: Boolean,
            itemModifier: Modifier = Modifier,
        ) {
            val crossTabItems = globalClass.mainActivityManager.getAllSelectedFilesAcrossTabs()
            val tabsWithSel = globalClass.mainActivityManager.getTabsWithSelectionsCount()
            val tooltip = if (tabsWithSel > 1) {
                "${stringResource(labelRes)} (${crossTabItems.size} across $tabsWithSel tabs)"
            } else {
                stringResource(labelRes)
            }
            SelectionRibbonIconButton(
                tooltip = tooltip,
                modifier = itemModifier,
                onClick = {
                    val capture = if (tabsWithSel > 1) crossTabItems else tab.selectedFiles.values.toList()
                    if (capture.isEmpty()) return@SelectionRibbonIconButton
                    val copyHereTarget = tab.copyHereTargetFolder
                        ?: globalClass.mainActivityManager.state.value.tabs
                            .filterIsInstance<FilesTab>()
                            .firstOrNull { it.copyHereTargetFolder != null }
                            ?.copyHereTargetFolder
                    if (copyHereTarget != null) {
                        tab.requestCopyHereTransfer(
                            items = capture,
                            targetFolder = copyHereTarget,
                            deleteSourceFiles = deleteSourceFiles
                        )
                    } else {
                        globalClass.taskManager.addTask(
                            CopyTask(capture, deleteSourceFiles = deleteSourceFiles)
                        )
                        globalClass.mainActivityManager.clearAllTabSelections()
                    }
                }
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = tooltip
                )
            }
        }

        @Composable
        fun RenderSelectionItem(actionId: String, itemModifier: Modifier = Modifier) {
            when (actionId) {
                BottomBarSelectionAction.SELECT_ALL.id -> {
                    val isAllSelected = tab.dragSelectionVersion >= 0 && tab.areAllVisibleFilesSelected()
                    SelectionRibbonIconButton(
                        tooltip = stringResource(if (isAllSelected) R.string.deselect_all else R.string.select_all),
                        modifier = itemModifier,
                        onClick = { tab.selectAllFiles(invertIfAllSelected = true) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelectAll,
                            contentDescription = stringResource(if (isAllSelected) R.string.deselect_all else R.string.select_all)
                        )
                    }
                }
                BottomBarSelectionAction.DELETE.id -> {
                    SelectionRibbonIconButton(
                        tooltip = stringResource(R.string.delete),
                        modifier = itemModifier,
                        onClick = { tab.toggleDeleteConfirmationDialog(true) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
                BottomBarSelectionAction.CUT.id -> {
                    RenderTransferSelectionItem(
                        labelRes = R.string.cut,
                        icon = Icons.Rounded.ContentCut,
                        deleteSourceFiles = true,
                        itemModifier = itemModifier,
                    )
                }
                BottomBarSelectionAction.COPY.id -> {
                    RenderTransferSelectionItem(
                        labelRes = R.string.copy,
                        icon = Icons.Rounded.FileCopy,
                        deleteSourceFiles = false,
                        itemModifier = itemModifier,
                    )
                }
                BottomBarSelectionAction.COPY_CONTENT.id -> {
                    val singleTextItem = if (tab.selectedFiles.size == 1) {
                        (tab.selectedFiles.values.first() as? LocalFileHolder)?.takeIf {
                            it.isFile() && com.techflyers.compose.file.explorer.screen.main.tab.files.misc.GalleryBadgeMetadata.isTextOrCodeFile(it)
                        }
                    } else null
                    if (singleTextItem != null) {
                        val clipboardScope = rememberCoroutineScope()
                        SelectionRibbonIconButton(
                            tooltip = "Copy file contents to clipboard",
                            modifier = itemModifier,
                            onClick = {
                                clipboardScope.launch {
                                    if (singleTextItem.size > 1_048_576L) {
                                        globalClass.showMsg("File is larger than 1 MB; open it to copy")
                                        return@launch
                                    }
                                    val text = withContext(Dispatchers.IO) {
                                        runCatching { singleTextItem.file.readText(Charsets.UTF_8) }.getOrNull()
                                    }
                                    if (text != null) {
                                        val cb = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                        cb?.setPrimaryClip(android.content.ClipData.newPlainText(singleTextItem.displayName, text))
                                        globalClass.showMsg("Copied ${singleTextItem.displayName} contents")
                                    } else {
                                        globalClass.showMsg("Failed to read file contents")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copy file contents"
                            )
                        }
                    }
                }
                BottomBarSelectionAction.RENAME.id -> {
                    SelectionRibbonIconButton(
                        tooltip = stringResource(R.string.rename),
                        modifier = itemModifier,
                        onClick = { tab.toggleRenameDialog(true) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatColorText,
                            contentDescription = stringResource(R.string.rename)
                        )
                    }
                }
                BottomBarSelectionAction.SHARE.id -> {
                    SelectionRibbonIconButton(
                        tooltip = stringResource(R.string.share),
                        modifier = itemModifier,
                        onClick = {
                            val hasFolders = tab.selectedFiles.values.any { it.isFolder }
                            if (hasFolders) {
                                tab.toggleShareFolderCompressDialog(true)
                            } else {
                                tab.shareSelectedFiles(context)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.share)
                        )
                    }
                }
                BottomBarSelectionAction.OPEN_WITH.id -> {
                    val singleLocalFile = tab.selectedFiles.size == 1 &&
                            tab.selectedFiles.values.first().let {
                                it is LocalFileHolder && it.isFile()
                            }
                    if (singleLocalFile) {
                        SelectionRibbonIconButton(
                            tooltip = stringResource(R.string.open_with),
                            modifier = itemModifier,
                            onClick = {
                                tab.targetFile = tab.selectedFiles.values.first()
                                tab.toggleOpenWithDialog(true)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = stringResource(R.string.open_with)
                            )
                        }
                    }
                }
                BottomBarSelectionAction.PROPERTIES.id -> {
                    SelectionRibbonIconButton(
                        tooltip = stringResource(R.string.file_properties),
                        modifier = itemModifier,
                        onClick = { tab.toggleFilePropertiesDialog(true) }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.file_properties)
                        )
                    }
                }
                BottomBarSelectionAction.MORE.id -> {
                    SelectionRibbonIconButton(
                        tooltip = stringResource(R.string.options),
                        modifier = itemModifier,
                        onClick = {
                            tab.selectedFiles.values.firstOrNull()?.let {
                                tab.toggleFileOptionsMenu(it)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = stringResource(R.string.options)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            if (useTwoRowPill) {
                val half = (enabledSelectionActions.size + 1) / 2
                val row1 = enabledSelectionActions.take(half)
                val row2 = enabledSelectionActions.drop(half)

                Surface(
                    shape = MaterialTheme.shapes.extraLarge,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    tonalElevation = 2.dp,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(ribbonInteractionModifier)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row1.forEach { RenderSelectionItem(it.id, Modifier.weight(1f)) }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            row2.forEach { RenderSelectionItem(it.id, Modifier.weight(1f)) }
                        }
                    }
                }
            } else {
                HorizontalFloatingToolbar(
                    expanded = true,
                    colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
                    contentPadding = FloatingToolbarDefaults.ContentPadding,
                    modifier = ribbonInteractionModifier
                ) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (displayRecycleBin) {
                            RenderSelectionItem(BottomBarSelectionAction.SELECT_ALL.id)
                            SelectionRibbonIconButton(
                                tooltip = stringResource(R.string.restore),
                                onClick = { tab.restoreSelectedFiles() }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestoreFromTrash,
                                    contentDescription = stringResource(R.string.restore)
                                )
                            }
                            SelectionRibbonIconButton(
                                tooltip = stringResource(R.string.empty),
                                onClick = {
                                    tab.unselectAllFiles(false)
                                    tab.activeFolderContent.forEach {
                                        tab.selectedFiles[it.uniquePath] = it
                                    }
                                    tab.quickReloadFiles()
                                    tab.toggleDeleteConfirmationDialog(true)
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteSweep,
                                    contentDescription = stringResource(R.string.empty),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                            RenderSelectionItem(BottomBarSelectionAction.DELETE.id)
                            RenderSelectionItem(BottomBarSelectionAction.PROPERTIES.id)
                        } else {
                            enabledSelectionActions.forEach { RenderSelectionItem(it.id) }
                        }
                    }
                }
            }
        }
            }
            BottomBarMode.NONE -> Unit
        }
    }

    if (showSettingsDialog) {
        SelectionRibbonSettingsDialog(onDismiss = { showSettingsDialog = false })
    }
}

@Composable
fun BottomOptionsBar(tab: FilesTab, forceLandscapeOverride: Boolean = false) {
    val prefs = globalClass.preferencesManager
    val enableBottomToolbar = prefs.enableBottomToolbar && !forceLandscapeOverride
    LaunchedEffect(
        tab.activeFolder.uniquePath,
        prefs.defaultSortMethod,
        prefs.reverse,
        prefs.showFoldersFirst
    ) {
        tab.updateSortingConfig()
    }

    val bottomOptionsBarState by tab.bottomOptionsBarState.collectAsState()
    if (!enableBottomToolbar || resolveFloatingBarMode(tab) != BottomBarMode.NONE) return

    val taskManager = globalClass.taskManager
    val version = taskManager.pendingTasksVersion
    val mostRecentCopyTask = remember(version) {
        taskManager.pendingTasks.filterIsInstance<CopyTask>().lastOrNull()
    }
    val state = bottomOptionsBarState

    Column(modifier = Modifier.fillMaxWidth()) {
        HorizontalDivider()

        Row(
            Modifier
                .fillMaxWidth()
                .block(shape = RectangleShape)
                .then(
                    if (!globalClass.preferencesManager.disableNavigationGestures) {
                        Modifier.detectVerticalSwipe(
                            onSwipeUp = {
                                tab.toggleBookmarksDialog(true)
                            }
                        )
                    } else Modifier
                )
        ) {
            if (state.showEmptyRecycleBinButton) {
                BottomOptionsBarButton(Icons.Rounded.DeleteSweep, stringResource(R.string.empty)) {
                    tab.unselectAllFiles(false)
                    tab.activeFolderContent.forEach {
                        tab.selectedFiles[it.uniquePath] = it
                    }
                    tab.quickReloadFiles()
                    tab.toggleDeleteConfirmationDialog(true)
                }

                if (state.showRestoreButton && tab.selectedFiles.isNotEmpty()) {
                    BottomOptionsBarButton(Icons.Rounded.RestoreFromTrash, stringResource(R.string.restore)) {
                        tab.restoreSelectedFiles()
                    }
                }

                val pasteDestination = FilesTab.resolvePasteDestination(tab.activeFolder, tab.selectedCategory)
                if (mostRecentCopyTask != null && pasteDestination != null) {
                    BottomOptionsBarButton(
                        imageVector = Icons.Rounded.ContentPaste,
                        text = stringResource(if (mostRecentCopyTask.deleteSourceFiles) R.string.move_here else R.string.paste_here),
                        onLongClick = {
                            taskManager.runAllCopyTasks(CopyTaskParameters(pasteDestination))
                        }
                    ) {
                        taskManager.runTask(
                            mostRecentCopyTask.id,
                            CopyTaskParameters(pasteDestination)
                        )
                    }
                }
            } else {
                BottomOptionsBarButton(Icons.Rounded.AddTask, stringResource(R.string.tasks)) {
                    tab.toggleTasksPanel(true)
                }
            }

            BottomOptionsBarButton(Icons.Rounded.Search, stringResource(R.string.search)) {
                tab.toggleSearchPenal(true)
            }

            if (!state.showEmptyRecycleBinButton && state.showCreateNewContentButton) {
                BottomOptionsBarButton(Icons.Rounded.Add, stringResource(R.string.create)) {
                    tab.toggleCreateNewFileDialog(true)
                }
            }

            if (state.showMoreOptionsButton && tab.selectedFiles.isNotEmpty()) {
                val isAllSelected = tab.dragSelectionVersion >= 0 && tab.areAllVisibleFilesSelected()
                BottomOptionsBarButton(
                    Icons.Rounded.SelectAll,
                    stringResource(if (isAllSelected) R.string.deselect_all else R.string.select_all)
                ) {
                    tab.selectAllFiles(invertIfAllSelected = true)
                }

                BottomOptionsBarButton(Icons.Rounded.MoreVert, stringResource(R.string.options)) {
                    tab.toggleFileOptionsMenu(tab.selectedFiles.values.first())
                }
            } else {
                BottomOptionsBarButton(Icons.Rounded.Bookmark, stringResource(R.string.bookmarks)) {
                    tab.toggleBookmarksDialog(true)
                }
            }
        }
    }
}

@Composable
fun RowScope.BottomOptionsBarButton(
    imageVector: ImageVector,
    text: String,
    view: @Composable () -> Unit = {},
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val preferencesManager = globalClass.preferencesManager

    Column(
        modifier = Modifier
            .weight(1f)
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (!preferencesManager.showBottomBarLabels) {
            Space(size = 4.dp)
        }

        Icon(
            modifier = Modifier.size(20.dp),
            imageVector = imageVector,
            contentDescription = text
        )

        Space(size = 4.dp)

        if (preferencesManager.showBottomBarLabels) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        view()
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ShareModeSaveBar(tab: FilesTab) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var isSaving by remember { mutableStateOf(false) }
    val currentFileLabel = when {
        globalClass.shareUris.size == 1 ->
            getSharedFileName(context, globalClass.shareUris[0])
                ?: stringResource(R.string.unknown_file)
        globalClass.shareUris.size > 1 ->
            stringResource(R.string.shared_files_count, globalClass.shareUris.size)
        !globalClass.shareText.isNullOrEmpty() ->
            stringResource(R.string.share_saving_file).format("text")
        else -> null
    }
    var lastFileLabel by remember { mutableStateOf(currentFileLabel ?: "") }
    SideEffect {
        if (currentFileLabel != null) {
            lastFileLabel = currentFileLabel
        }
    }
    val fileLabel = currentFileLabel ?: lastFileLabel

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (fileLabel.isNotEmpty()) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 1.dp
            ) {
                Text(
                    text = fileLabel,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        HorizontalFloatingToolbar(
            expanded = true,
            colors = FloatingToolbarDefaults.standardFloatingToolbarColors(),
            contentPadding = FloatingToolbarDefaults.ContentPadding
        ) {
            OutlinedButton(
                modifier = Modifier.heightIn(min = 48.dp),
                onClick = { globalClass.clearShareMode() }
            ) {
                Text(text = stringResource(R.string.cancel))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                modifier = Modifier.heightIn(min = 48.dp),
                enabled = !isSaving && tab.activeFolder.canWrite,
                onClick = {
                    coroutineScope.launch {
                        isSaving = true
                        val ok = withContext(Dispatchers.IO) {
                            saveSharedFilesToFolder(
                                context,
                                globalClass.shareUris,
                                tab,
                                globalClass.shareText
                            )
                        }
                        isSaving = false
                        if (ok) {
                            globalClass.clearShareMode()
                            globalClass.showMsg(R.string.share_files_saved)
                            tab.reloadFiles()
                        } else {
                            globalClass.showMsg(R.string.share_failed_to_save)
                        }
                    }
                }
            ) {
                if (isSaving) {
                    LoadingIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Space(size = 8.dp)
                    Text(text = stringResource(R.string.saving))
                } else {
                    Icon(
                        modifier = Modifier.size(18.dp),
                        imageVector = Icons.Rounded.SaveAlt,
                        contentDescription = null
                    )
                    Space(size = 8.dp)
                    Text(text = stringResource(R.string.share_button_save_here))
                }
            }
        }
    }
}
