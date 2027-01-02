package com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.emptyString
import com.techflyers.compose.file.explorer.common.fromJson
import com.techflyers.compose.file.explorer.common.toJson
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.DynamicSelectTextField
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.Space
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.OpenWithActivityHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.DefaultOpeningMethods
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.FileMimeType.anyFileType
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.OpeningMethod
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.RecentOpenWithApps
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.ItemRow
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.ItemRowIcon
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

private enum class OpenWithSort {
    RECENT,
    NAME_ASC,
    NAME_DESC,
    PACKAGE
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OpenWithAppListDialog(
    show: Boolean,
    tab: FilesTab,
    onDismissRequest: () -> Unit
) {
    if (show) {
        val rawTarget = tab.targetFile ?: return
        var stagedHolder by remember(rawTarget.uniquePath) {
            mutableStateOf<LocalFileHolder?>(
                when (rawTarget) {
                    is LocalFileHolder -> rawTarget
                    is com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuFileHolder -> {
                        val directFile = java.io.File(rawTarget.uniquePath)
                        if (directFile.exists() && directFile.canRead()) LocalFileHolder(directFile) else null
                    }
                    else -> null
                }
            )
        }
        val loading = remember {
            mutableStateOf(true)
        }
        val appsList = remember {
            mutableStateListOf<OpenWithActivityHolder>()
        }
        val scope = rememberCoroutineScope()
        fun loadActivitiesFor(holder: LocalFileHolder, mimeType: String) {
            loading.value = true
            scope.launch(Dispatchers.IO) {
                val list = holder.getAppsHandlingFile(mimeType)
                kotlinx.coroutines.withContext(Dispatchers.Main) {
                    appsList.clear()
                    appsList.addAll(list)
                    loading.value = false
                }
            }
        }
        LaunchedEffect(rawTarget.uniquePath) {
            if (stagedHolder == null &&
                rawTarget is com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuFileHolder
            ) {
                val safeName = rawTarget.displayName.substringAfterLast('/').replace('/', '_').ifBlank { "file" }
                val copied = kotlinx.coroutines.withContext(Dispatchers.IO) {
                    val tempFile = java.io.File(
                        globalClass.cleanOnExitDir.file,
                        "${System.currentTimeMillis()}_$safeName"
                    )
                    if (com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuManager.copyToLocal(
                            rawTarget.uniquePath,
                            tempFile
                        )
                    ) LocalFileHolder(tempFile) else null
                }
                if (copied != null) {
                    stagedHolder = copied
                } else {
                    globalClass.showMsg(R.string.file_not_found)
                    onDismissRequest()
                    return@LaunchedEffect
                }
            }
            stagedHolder?.let { loadActivitiesFor(it, emptyString) }
        }
        val contentHolder = stagedHolder
        if (contentHolder == null) {
            BottomSheetDialog(onDismissRequest = onDismissRequest) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = stringResource(R.string.open_with),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Space(size = 12.dp)
                    androidx.compose.material3.LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                }
            }
            return
        }
        val context = LocalContext.current
        val extension = rawTarget.extension.lowercase()

        var searchQuery by remember { mutableStateOf("") }
        var sortOption by remember { mutableStateOf(OpenWithSort.RECENT) }
        val rememberChoice = remember {
            mutableStateOf(false)
        }

        fun loadActivities(mimeType: String) {
            loadActivitiesFor(contentHolder, mimeType)
        }

        val recentHistory: RecentOpenWithApps =
            fromJson(globalClass.preferencesManager.recentOpenWithApps) ?: RecentOpenWithApps()
        val recentForExt = remember(recentHistory.history, extension) {
            recentHistory.history
                .filter { it.extension == extension }
                .mapIndexed { index, entry -> Pair(entry.packageName + "/" + entry.className, index) }
                .toMap()
        }
        val recentKeys = remember(recentForExt) {
            recentForExt.keys
        }

        val filteredAndSortedApps = remember(appsList.toList(), searchQuery, sortOption, recentForExt) {
            val baseList = if (searchQuery.isBlank()) {
                appsList.toList()
            } else {
                val query = searchQuery.trim().lowercase()
                appsList.filter {
                    it.label.lowercase().contains(query) ||
                    it.packageName.lowercase().contains(query) ||
                    it.name.lowercase().contains(query)
                }
            }

            when (sortOption) {
                OpenWithSort.RECENT -> {
                    baseList.sortedWith(
                        compareBy { item ->
                            recentForExt[item.packageName + "/" + item.name] ?: Int.MAX_VALUE
                        }
                    )
                }
                OpenWithSort.NAME_ASC -> baseList.sortedBy { it.label.lowercase() }
                OpenWithSort.NAME_DESC -> baseList.sortedByDescending { it.label.lowercase() }
                OpenWithSort.PACKAGE -> baseList.sortedBy { it.packageName.lowercase() }
            }
        }

        BottomSheetDialog(
            onDismissRequest = onDismissRequest
        ) {
            Column(Modifier.animateContentSize()) {
                SheetTitle(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    text = stringResource(id = R.string.open_with),
                    textAlign = TextAlign.Center
                )

                Space(size = 8.dp)

                DynamicSelectTextField(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .fillMaxWidth(),
                    initValue = 0,
                    options = arrayListOf(
                        Pair(contentHolder.mimeType, contentHolder.mimeType),
                        Pair("image", "image/*"),
                        Pair("Video", "video/*"),
                        Pair("Audio", "audio/*"),
                        Pair("Text", "text/plain"),
                        Pair("Archive", "application/zip"),
                        Pair("Any", anyFileType)
                    ),
                    label = stringResource(R.string.mime_type),
                    onValueChangedEvent = {
                        loadActivities(it.second)
                    }
                )

                Space(size = 8.dp)

                // Search field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                // Combined Sort & Remember strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clickable(onClick = { rememberChoice.value = !rememberChoice.value })
                            .padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = rememberChoice.value,
                            onCheckedChange = { rememberChoice.value = it },
                            modifier = Modifier.size(32.dp)
                        )
                        Space(4.dp)
                        Text(
                            text = stringResource(id = R.string.remember_this_choice),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    var showSortMenu by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { showSortMenu = true }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Sort,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Space(4.dp)
                            Text(
                                text = when (sortOption) {
                                    OpenWithSort.RECENT -> "Recent"
                                    OpenWithSort.NAME_ASC -> stringResource(R.string.name_a_z)
                                    OpenWithSort.NAME_DESC -> "Name (Z-A)"
                                    OpenWithSort.PACKAGE -> stringResource(R.string.package_name)
                                },
                                fontSize = 12.sp
                            )
                        }

                        DropdownMenuPopup(
                            expanded = showSortMenu,
                            onDismissRequest = { showSortMenu = false }
                        ) {
                            val sortOptions = listOf(
                                OpenWithSort.RECENT to "Recent",
                                OpenWithSort.NAME_ASC to stringResource(R.string.name_a_z),
                                OpenWithSort.NAME_DESC to "Name (Z-A)",
                                OpenWithSort.PACKAGE to stringResource(R.string.package_name)
                            )
                            DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                                sortOptions.forEachIndexed { idx, (opt, label) ->
                                    SelectableDropdownMenuItem(
                                        selected = sortOption == opt,
                                        shapes = MenuDefaults.itemShape(idx, sortOptions.size),
                                        text = { Text(label) },
                                        onClick = {
                                            sortOption = opt
                                            showSortMenu = false
                                        },
                                        leadingIcon = if (sortOption == opt) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        } else null
                                    )
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = loading.value
                ) {
                    LinearWavyProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(top = 4.dp)
                    )
                }

                val currentDefault = remember(extension, globalClass.preferencesManager.defaultOpeningMethods) {
                    globalClass.preferencesManager.getDefaultOpeningMethod(extension)
                }

                val defaultApp = remember(currentDefault, appsList.toList()) {
                    currentDefault?.let { def ->
                        appsList.firstOrNull { it.packageName == def.packageName && it.name == def.className }
                    }
                }
                val defaultLabel = defaultApp?.label ?: currentDefault?.packageName

                AnimatedVisibility(visible = currentDefault != null && defaultLabel != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Space(8.dp)
                                Column {
                                    Text(
                                        text = stringResource(R.string.current_default_app, defaultLabel ?: ""),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = stringResource(R.string.default_for_extension, extension),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            TextButton(
                                onClick = {
                                    globalClass.preferencesManager.clearDefaultOpeningMethod(extension)
                                    rememberChoice.value = false
                                    globalClass.showMsg(context.getString(R.string.default_cleared_for, extension))
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Space(4.dp)
                                Text(
                                    text = stringResource(R.string.clear_default),
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                val showHeaders = sortOption == OpenWithSort.RECENT && searchQuery.isBlank()
                val recentCount = remember(filteredAndSortedApps, recentKeys, showHeaders) {
                    if (showHeaders) filteredAndSortedApps.count { (it.packageName + "/" + it.name) in recentKeys } else 0
                }
                val otherCount = filteredAndSortedApps.size - recentCount

                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 16.dp
                    )
                ) {
                    itemsIndexed(filteredAndSortedApps, key = { _, item -> item.id }) { index, item ->
                        val itemKey = item.packageName + "/" + item.name
                        val isRecent = itemKey in recentKeys
                        val isDefault = currentDefault?.let {
                            it.packageName == item.packageName && it.className == item.name
                        } == true

                        if (showHeaders && index == 0 && isRecent) {
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 6.dp),
                                text = "Recent",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        val prevIsRecent = filteredAndSortedApps.getOrNull(index - 1)
                            ?.let { (it.packageName + "/" + it.name) in recentKeys } == true
                        if (showHeaders && !isRecent && index > 0 && prevIsRecent) {
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 4.dp, end = 4.dp, top = 12.dp, bottom = 6.dp),
                                text = "All apps",
                                style = MaterialTheme.typography.labelLargeEmphasized,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        val sectionIndex = if (showHeaders && !isRecent) index - recentCount else index
                        val sectionCount = if (showHeaders) {
                            if (isRecent) recentCount else otherCount
                        } else {
                            filteredAndSortedApps.size
                        }
                        val rowShape = segmentedCardShape(sectionIndex, sectionCount)

                        var showOptionsMenu by remember(item.id) {
                            mutableStateOf(false)
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItem()
                                .clipSegmented(rowShape)
                                .combinedClickable(
                                    onClick = {
                                        if (rememberChoice.value) {
                                            globalClass.preferencesManager.setDefaultOpeningMethod(
                                                extension = extension,
                                                packageName = item.packageName,
                                                className = item.name
                                            )
                                        }
                                        globalClass.preferencesManager.recordOpenWith(
                                            extension = extension,
                                            packageName = item.packageName,
                                            className = item.name
                                        )
                                        contentHolder.openFileWithPackage(
                                            context,
                                            item.packageName,
                                            item.name
                                        )
                                        onDismissRequest()
                                    },
                                    onLongClick = {
                                        showOptionsMenu = true
                                    }
                                ),
                            shape = rowShape,
                            color = MaterialTheme.colorScheme.surfaceContainer,
                        ) {
                            ItemRow(
                                title = item.label,
                                subtitle = if (isDefault) "${item.name} • ${stringResource(R.string.default_tag)}" else item.name,
                                ignoreSizePreferences = true,
                                icon = {
                                    ItemRowIcon(
                                        icon = item.icon,
                                        placeholder = R.drawable.apk_file_placeholder,
                                        ignoreSizePreferences = true
                                    )
                                }
                            )

                            DropdownMenuPopup(
                                expanded = showOptionsMenu,
                                onDismissRequest = { showOptionsMenu = false }
                            ) {
                                DropdownMenuGroup(shapes = MenuDefaults.groupShape(0, 1)) {
                                    if (isDefault) {
                                        SelectableDropdownMenuItem(
                                            selected = false,
                                            shapes = MenuDefaults.itemShape(0, 1),
                                            text = { Text(text = stringResource(R.string.remove_default_opening_method)) },
                                            onClick = {
                                                globalClass.preferencesManager.clearDefaultOpeningMethod(extension)
                                                globalClass.showMsg(context.getString(R.string.default_cleared_for, extension))
                                                showOptionsMenu = false
                                            }
                                        )
                                    } else {
                                        SelectableDropdownMenuItem(
                                            selected = false,
                                            shapes = MenuDefaults.itemShape(0, 1),
                                            text = { Text(text = stringResource(R.string.set_as_default_for_this_type)) },
                                            onClick = {
                                                globalClass.preferencesManager.setDefaultOpeningMethod(
                                                    extension = extension,
                                                    packageName = item.packageName,
                                                    className = item.name
                                                )
                                                globalClass.preferencesManager.recordOpenWith(
                                                    extension = extension,
                                                    packageName = item.packageName,
                                                    className = item.name
                                                )
                                                contentHolder.openFileWithPackage(
                                                    context,
                                                    item.packageName,
                                                    item.name
                                                )
                                                showOptionsMenu = false
                                                onDismissRequest()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
