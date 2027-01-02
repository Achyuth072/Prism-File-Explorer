package com.techflyers.compose.file.explorer.screen.main.tab.files.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowRight
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.os.Environment
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.ContentHolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class DirectoryTreeRow(
    val holder: ContentHolder,
    val depth: Int,
    val isExpanded: Boolean,
    val isCurrent: Boolean,
    val isLoading: Boolean,
    val canExpand: Boolean
)

/**
 * Collapsible directory tree view for [FilesTab] (#142).
 * Supports switching between all folders (lazy-loaded) and only folders already browsed in this tab.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DirectoryTreeView(
    tab: FilesTab,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val visitedOnly = tab.treeVisitedOnly
    val rootHolder = remember(tab.currentPathSegments.firstOrNull()?.uniquePath, tab.homeDir.uniquePath) {
        tab.currentPathSegments.firstOrNull() ?: tab.homeDir
    }

    val expandedPaths = remember(tab.id) { mutableStateMapOf<String, Boolean>() }
    val childrenCache = remember(tab.id) { mutableStateMapOf<String, List<ContentHolder>>() }
    val loadingPaths = remember(tab.id) { mutableStateMapOf<String, Boolean>() }

    suspend fun loadChildren(holder: ContentHolder) {
        val key = holder.uniquePath
        if (childrenCache.containsKey(key) || loadingPaths[key] == true) return
        loadingPaths[key] = true
        val showHidden = globalClass.preferencesManager.showHiddenFiles
        val children = withContext(Dispatchers.IO) {
            runCatching {
                holder.listContent()
                    .filter { it.isFolder && (showHidden || !it.isHidden()) }
                    .sortedBy { it.displayName.lowercase() }
            }.getOrDefault(emptyList())
        }
        childrenCache[key] = children
        loadingPaths.remove(key)
    }

    // Auto-expand root and active breadcrumb path so the user always sees their current branch
    LaunchedEffect(tab.activeFolder.uniquePath, visitedOnly, rootHolder.uniquePath) {
        expandedPaths[rootHolder.uniquePath] = true
        if (!visitedOnly) {
            loadChildren(rootHolder)
            for (seg in tab.currentPathSegments) {
                expandedPaths[seg.uniquePath] = true
                loadChildren(seg)
            }
        } else {
            // Ensure browsed folders along path segments also load parents cleanly
            for (seg in tab.currentPathSegments) {
                expandedPaths[seg.uniquePath] = true
            }
        }
    }

    val rows = remember(
        rootHolder.uniquePath,
        tab.activeFolder.uniquePath,
        visitedOnly,
        tab.visitedFolderPaths.toList(),
        expandedPaths.toMap(),
        childrenCache.toMap(),
        loadingPaths.toMap()
    ) {
        val out = mutableListOf<DirectoryTreeRow>()
        val visitedSet = tab.visitedFolderPaths.toSet()
        // Include ancestors of every visited path so the browsed-only tree connects cleanly to root
        val browsedOrAncestorPaths = HashSet<String>().apply {
            add(rootHolder.uniquePath)
            add(tab.activeFolder.uniquePath)
            tab.currentPathSegments.forEach { add(it.uniquePath) }
            for (path in visitedSet) {
                add(path)
                var cur = java.io.File(path).parentFile
                while (cur != null && cur.absolutePath.length >= rootHolder.uniquePath.length) {
                    add(cur.absolutePath)
                    cur = cur.parentFile
                }
            }
        }

        // Map parent -> known child holders for visited-only mode when cache isn't populated
        val visitedHoldersByParent = HashMap<String, MutableList<ContentHolder>>()
        if (visitedOnly) {
            for (path in browsedOrAncestorPaths) {
                if (path == rootHolder.uniquePath) continue
                val parentPath = java.io.File(path).parent ?: continue
                val holder = tab.currentPathSegments.find { it.uniquePath == path }
                    ?: com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder(java.io.File(path))
                visitedHoldersByParent.getOrPut(parentPath) { mutableListOf() }.add(holder)
            }
            visitedHoldersByParent.values.forEach { list ->
                list.sortBy { it.displayName.lowercase() }
            }
        }

        fun visit(node: ContentHolder, depth: Int, seen: MutableSet<String>) {
            val path = node.uniquePath
            if (!seen.add(path)) return
            val isExpanded = expandedPaths[path] == true
            val isCurrent = path == tab.activeFolder.uniquePath
            val isLoading = loadingPaths[path] == true
            val children = if (visitedOnly) {
                val cached = childrenCache[path]?.filter { it.uniquePath in browsedOrAncestorPaths }
                if (!cached.isNullOrEmpty()) cached else visitedHoldersByParent[path].orEmpty()
            } else {
                childrenCache[path].orEmpty()
            }
            val canExpand = if (visitedOnly) children.isNotEmpty() else true
            out.add(
                DirectoryTreeRow(
                    holder = node,
                    depth = depth,
                    isExpanded = isExpanded,
                    isCurrent = isCurrent,
                    isLoading = isLoading,
                    canExpand = canExpand
                )
            )
            if (isExpanded) {
                for (child in children) {
                    visit(child, depth + 1, seen)
                }
            }
        }

        visit(rootHolder, 0, HashSet())
        out
    }

    val internalStoragePath = remember { Environment.getExternalStorageDirectory().absolutePath }
    val internalStorageLabel = stringResource(R.string.internal_storage)
    val motionScheme = MaterialTheme.motionScheme
    val toggleColors = ToggleButtonDefaults.colors(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountTree,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Folder Tree",
                style = MaterialTheme.typography.labelLargeEmphasized,
                modifier = Modifier.weight(1f)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ToggleButton(
                    checked = !visitedOnly,
                    onCheckedChange = { if (it) tab.treeVisitedOnly = false },
                    shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                    colors = toggleColors,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 32.dp),
                ) {
                    Text("All folders", style = MaterialTheme.typography.labelSmall)
                }
                ToggleButton(
                    checked = visitedOnly,
                    onCheckedChange = { if (it) tab.treeVisitedOnly = true },
                    shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                    colors = toggleColors,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(min = 32.dp),
                ) {
                    Text("Browsed", style = MaterialTheme.typography.labelSmall)
                }
            }
            IconButton(
                onClick = { tab.isTreeViewEnabled = false },
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close tree view",
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        HorizontalDivider(
            thickness = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )

        val floatingBottomPadding = rememberFloatingBottomBarPadding(tab)
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = floatingBottomPadding),
        ) {
            items(rows, key = { it.holder.uniquePath }) { row ->
                val indentDp = (row.depth * 18).dp
                val rowBackground by animateColorAsState(
                    targetValue = if (row.isCurrent) {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    } else {
                        Color.Transparent
                    },
                    animationSpec = motionScheme.fastEffectsSpec(),
                    label = "treeRowBackground"
                )
                val chevronRotation by animateFloatAsState(
                    targetValue = if (row.isExpanded) 90f else 0f,
                    animationSpec = motionScheme.fastSpatialSpec(),
                    label = "treeChevronRotation"
                )
                Row(
                    modifier = Modifier
                        .animateItem(
                            fadeInSpec = motionScheme.fastEffectsSpec(),
                            placementSpec = motionScheme.defaultSpatialSpec(),
                            fadeOutSpec = motionScheme.fastEffectsSpec(),
                        )
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .clip(MaterialTheme.shapes.small)
                        .background(rowBackground)
                        .clickable {
                            tab.openFolder(row.holder)
                        }
                        .padding(start = indentDp + 4.dp, end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (row.isLoading) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            LoadingIndicator(modifier = Modifier.size(18.dp))
                        }
                    } else if (row.canExpand) {
                        IconButton(
                            onClick = {
                                val key = row.holder.uniquePath
                                val next = !(expandedPaths[key] ?: false)
                                expandedPaths[key] = next
                                if (next && !visitedOnly) {
                                    scope.launch { loadChildren(row.holder) }
                                }
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowRight,
                                contentDescription = if (row.isExpanded) "Collapse" else "Expand",
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer { rotationZ = chevronRotation }
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(48.dp))
                    }

                    Icon(
                        imageVector = if (row.isCurrent || row.isExpanded) Icons.Rounded.FolderOpen else Icons.Rounded.Folder,
                        contentDescription = null,
                        tint = if (row.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    val displayName = if (
                        row.holder.uniquePath == internalStoragePath ||
                        row.holder.uniquePath == "/storage/emulated/0"
                    ) {
                        internalStorageLabel
                    } else {
                        row.holder.displayName
                    }
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.bodyMediumEmphasized,
                        fontWeight = if (row.isCurrent) FontWeight.SemiBold else FontWeight.Medium,
                        color = if (row.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}
