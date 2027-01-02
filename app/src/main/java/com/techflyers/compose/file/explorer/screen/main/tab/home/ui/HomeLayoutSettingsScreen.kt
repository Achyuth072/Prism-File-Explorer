package com.techflyers.compose.file.explorer.screen.main.tab.home.ui

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import com.techflyers.compose.file.explorer.common.ui.ExpressiveBackButton
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.techflyers.compose.file.explorer.common.ui.DialogStatusBar
import com.techflyers.compose.file.explorer.common.appJson
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.App.Companion.logger
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.icons.Pin
import com.techflyers.compose.file.explorer.common.icons.PrismIcons
import com.techflyers.compose.file.explorer.screen.main.tab.home.data.HomeLayout
import com.techflyers.compose.file.explorer.screen.main.tab.home.data.HomeSectionConfig
import com.techflyers.compose.file.explorer.screen.main.tab.home.data.HomeSectionIds
import com.techflyers.compose.file.explorer.screen.main.tab.home.data.HomeSectionType
import com.techflyers.compose.file.explorer.screen.main.tab.home.data.getDefaultHomeLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import sh.calvin.reorderable.ReorderableCollectionItemScope
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeLayoutSettingsScreen(
    onBackClick: (List<HomeSectionConfig>) -> Unit
) {
    val useDarkIcons = !isSystemInDarkTheme()
    val sections = remember { mutableStateListOf<HomeSectionConfig>() }
    val lazyListState = rememberLazyListState()
    val reorderableState = rememberReorderableLazyListState(
        lazyListState = lazyListState,
        onMove = { from, to ->
            sections.add(
                to.index,
                sections.removeAt(from.index)
            )
        }
    )
    Dialog(
        onDismissRequest = { onBackClick(sections) },
        properties = DialogProperties(
            dismissOnClickOutside = false,
            decorFitsSystemWindows = false,
            usePlatformDefaultWidth = false
        )
    ) {
        val scope = rememberCoroutineScope()
        val color = MaterialTheme.colorScheme.surfaceContainerHigh
        DialogStatusBar(color = color, darkIcons = useDarkIcons)

        LaunchedEffect(Unit) {
            withContext(Dispatchers.IO) {
                val config = try {
                    appJson.decodeFromString<HomeLayout>(globalClass.preferencesManager.homeTabLayout)
                } catch (e: Exception) {
                    logger.logError(e)
                    getDefaultHomeLayout()
                }.getSections().sortedBy { it.order }

                sections.addAll(config)
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = stringResource(R.string.customize_home_layout),
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                        )
                    },
                    navigationIcon = {
                        ExpressiveBackButton(onClick = { onBackClick(sections) })
                    },
                    actions = {
                        IconButton(
                            onClick = {
                                sections.clear()
                                sections.addAll(getDefaultHomeLayout().getSections())
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.RestartAlt,
                                contentDescription = null
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(vertical = 16.dp)
            ) {
                // Pinned items row/tile toggle
                val toggleInteractionSource = remember { MutableInteractionSource() }
                val toggleShape = segmentedCardShape(0, 1)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                        .pressMorphClip(
                            interactionSource = toggleInteractionSource,
                            shape = toggleShape,
                            pressedRadius = 12.dp,
                        )
                        .clickable(
                            interactionSource = toggleInteractionSource,
                            indication = LocalIndication.current,
                        ) {
                            globalClass.preferencesManager.pinnedFilesAsRows =
                                !globalClass.preferencesManager.pinnedFilesAsRows
                        },
                    shape = toggleShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Pinned items as rows",
                                style = MaterialTheme.typography.titleSmallEmphasized,
                            )
                            Text(
                                text = "Show pinned items as full-width rows instead of category tiles",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = globalClass.preferencesManager.pinnedFilesAsRows,
                            onCheckedChange = { globalClass.preferencesManager.pinnedFilesAsRows = it }
                        )
                    }
                }

                // Sections list
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                ) {
                    itemsIndexed(sections, key = { _, item -> item.id }) { index, section ->
                        ReorderableItem(
                            state = reorderableState,
                            key = section.id
                        ) { isDragging ->
                            HomeSectionItem(
                                reorderableScope = this,
                                section = section,
                                isDragging = isDragging,
                                cardShape = segmentedCardShape(index, sections.size),
                                onToggle = { enabled ->
                                    val currentIndex = sections.indexOf(section)
                                    if (currentIndex >= 0) {
                                        sections[currentIndex] = section.copy(isEnabled = enabled)
                                    }
                                    if (section.id == HomeSectionIds.SEARCH_BAR) {
                                        globalClass.preferencesManager.hideHomeSearchBar = !enabled
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun HomeSectionItem(
    reorderableScope: ReorderableCollectionItemScope,
    section: HomeSectionConfig,
    isDragging: Boolean,
    cardShape: RoundedCornerShape = segmentedCardShape(0, 1),
    onToggle: (Boolean) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .pressMorphClip(
                interactionSource = interactionSource,
                shape = cardShape,
                pressedRadius = 12.dp,
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
            ) { onToggle(!section.isEnabled) },
        shape = cardShape,
        colors = CardDefaults.cardColors(
            containerColor = if (isDragging)
                MaterialTheme.colorScheme.surfaceContainerHigh
            else
                MaterialTheme.colorScheme.surfaceContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isDragging) 4.dp else 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Section icon
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = section.type.getIcon(),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Section info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = section.title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = section.type.getDescription(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Drag handle
            Icon(
                imageVector = Icons.Default.DragHandle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = with(reorderableScope) {
                    Modifier
                        .padding(end = 8.dp)
                        .draggableHandle()
                }
            )

            // Toggle switch
            Switch(
                checked = section.isEnabled,
                onCheckedChange = onToggle
            )
        }
    }
}

fun HomeSectionType.getIcon(): ImageVector {
    return when (this) {
        HomeSectionType.SEARCH_BAR -> Icons.Rounded.Search
        HomeSectionType.RECENT_FILES -> Icons.Rounded.History
        HomeSectionType.CATEGORIES -> Icons.Rounded.Category
        HomeSectionType.STORAGE -> Icons.Rounded.Storage
        HomeSectionType.BOOKMARKS -> Icons.Rounded.Bookmarks
        HomeSectionType.RECYCLE_BIN -> Icons.Rounded.DeleteSweep
        HomeSectionType.JUMP_TO_PATH -> Icons.Rounded.ArrowOutward
        HomeSectionType.PINNED_FILES -> PrismIcons.Pin
    }
}

fun HomeSectionType.getDescription(): String {
    return when (this) {
        HomeSectionType.SEARCH_BAR -> globalClass.getString(R.string.search_bar_description)
        HomeSectionType.RECENT_FILES -> globalClass.getString(R.string.recently_modified_files)
        HomeSectionType.CATEGORIES -> globalClass.getString(R.string.quick_access_categories)
        HomeSectionType.STORAGE -> globalClass.getString(R.string.storage_devices_and_locations)
        HomeSectionType.BOOKMARKS -> globalClass.getString(R.string.bookmarked_files_and_folders)
        HomeSectionType.RECYCLE_BIN -> globalClass.getString(R.string.deleted_files)
        HomeSectionType.JUMP_TO_PATH -> globalClass.getString(R.string.quick_path_navigation)
        HomeSectionType.PINNED_FILES -> globalClass.getString(R.string.pinned_files_desc)
    }
}