package com.techflyers.compose.file.explorer.screen.main.tab.files.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Tab
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateSetOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.Space
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

enum class EmptyAreaAction(
    val id: String,
    val title: String,
    val icon: ImageVector
) {
    NEW_TAB("new_tab", "New tab", Icons.Rounded.Tab),
    DUPLICATE_TAB("duplicate_tab", "Duplicate current tab", Icons.Rounded.ContentCopy),
    CLOSE_TAB("close_tab", "Close current tab", Icons.Rounded.Close),
    REOPEN_CLOSED_TAB("reopen_closed_tab", "Reopen closed tab", Icons.Rounded.Restore),
    OPEN_IN_TERMINAL("open_in_terminal", "Open in terminal", Icons.Rounded.Terminal),
    CREATE_NEW("create_new", "Create new file / folder", Icons.Rounded.CreateNewFolder),
    PASTE_HERE("paste_here", "Paste here", Icons.Rounded.ContentPaste),
    SELECT_ALL("select_all", "Select all", Icons.Rounded.SelectAll),
    SORT_BY("sort_by", "Sort by…", Icons.AutoMirrored.Rounded.Sort),
    TOGGLE_HIDDEN("toggle_hidden", "Show / hide hidden files", Icons.Rounded.Visibility),
    REFRESH("refresh", "Refresh", Icons.Rounded.Refresh),
    FOLDER_PROPERTIES("folder_properties", "Folder properties", Icons.Rounded.Info);

    companion object {
        fun getOrderedVisibleActions(): List<EmptyAreaAction> {
            val savedOrder = globalClass.preferencesManager.emptyAreaMenuOrder
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            val hiddenIds = globalClass.preferencesManager.emptyAreaMenuHidden
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toSet()

            val byId = entries.associateBy { it.id }
            val ordered = mutableListOf<EmptyAreaAction>()
            savedOrder.forEach { id -> byId[id]?.let { ordered.add(it) } }
            entries.forEach { action -> if (action !in ordered) ordered.add(action) }
            return ordered.filter { it.id !in hiddenIds }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CustomizeEmptyAreaMenuDialog(
    onDismiss: () -> Unit
) {
    val allById = remember { EmptyAreaAction.entries.associateBy { it.id } }
    val currentOrder = remember {
        val raw = globalClass.preferencesManager.emptyAreaMenuOrder
            .split(",")
            .mapNotNull { allById[it.trim()] }
        val full = raw.toMutableList()
        EmptyAreaAction.entries.forEach { if (it !in full) full.add(it) }
        mutableStateListOf(*full.toTypedArray())
    }
    val hiddenSet = remember {
        val raw = globalClass.preferencesManager.emptyAreaMenuHidden
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        mutableStateSetOf(*raw.toTypedArray())
    }

    fun persist() {
        globalClass.preferencesManager.emptyAreaMenuOrder = currentOrder.joinToString(",") { it.id }
        globalClass.preferencesManager.emptyAreaMenuHidden = hiddenSet.joinToString(",")
    }

    BottomSheetDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            SheetTitle(
                text = "Customize Empty-Area Context Menu",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            )

            Space(12.dp)

            val listState = rememberLazyListState()
            val reorderableState = rememberReorderableLazyListState(listState) { from, to ->
                currentOrder.add(to.index, currentOrder.removeAt(from.index))
                persist()
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                itemsIndexed(currentOrder, key = { _, item -> item.id }) { index, item ->
                    val isVisible = item.id !in hiddenSet
                    val shape = segmentedCardShape(index, currentOrder.size)
                    ReorderableItem(reorderableState, key = item.id) { isDragging ->
                        val bgAnim by animateColorAsState(
                            targetValue = if (isDragging) {
                                MaterialTheme.colorScheme.surfaceContainerHighest
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            },
                            animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                            label = "emptyAreaMenuDragBg"
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipSegmented(shape)
                                .background(bgAnim)
                                .padding(start = 4.dp, end = 16.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                modifier = Modifier.longPressDraggableHandle(),
                                onClick = {}
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DragHandle,
                                    contentDescription = "Reorder",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp),
                                tint = if (isVisible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            )
                            Space(12.dp)
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isVisible) {
                                    MaterialTheme.colorScheme.onSurface
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Space(8.dp)
                            Switch(
                                checked = isVisible,
                                onCheckedChange = { checked ->
                                    if (checked) hiddenSet.remove(item.id) else hiddenSet.add(item.id)
                                    persist()
                                }
                            )
                        }
                    }
                }
            }

            Space(8.dp)
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 16.dp),
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            )
            Space(8.dp)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = {
                        currentOrder.clear()
                        currentOrder.addAll(EmptyAreaAction.entries)
                        hiddenSet.clear()
                        persist()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Space(6.dp)
                    Text(stringResource(R.string.reset))
                }
                FilledTonalButton(onClick = onDismiss) {
                    Text(stringResource(R.string.close))
                }
            }
        }
    }
}
