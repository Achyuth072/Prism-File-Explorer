package com.techflyers.compose.file.explorer.screen.preferences.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FilterNone
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.shape.RoundedCornerShape
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.RecentFilesExclusionMatcher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.Space
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.ui.platform.LocalContext
import com.techflyers.compose.file.explorer.common.showMsg
import com.techflyers.compose.file.explorer.screen.preferences.misc.DevicePerformanceTuner
import com.techflyers.compose.file.explorer.screen.main.tab.files.provider.StorageProvider
import com.techflyers.compose.file.explorer.screen.main.tab.home.HomeTab

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun RecentFilesContainer() {
    val prefs = globalClass.preferencesManager
    val context = LocalContext.current
    var showExcludedPathsDialog by remember { mutableStateOf(false) }
    var showCustomLimitDialog by remember { mutableStateOf(false) }
    var showAutoTuneDialog by remember { mutableStateOf(false) }
    val hardwareSpecs = remember(context) { DevicePerformanceTuner.inspectHardware(context) }
    val recommendedProfile = remember(hardwareSpecs) { DevicePerformanceTuner.recommendProfile(hardwareSpecs) }

    val recentFilesLimits = remember {
        arrayListOf("0", "5", "10", "15", "25", "50", "100", "250", "500", "1000", "Dynamic", "Unlimited", "Custom…")
    }

    val refreshHomeRecentFiles = {
        StorageProvider.invalidateRecentFilesCache()
        globalClass.mainActivityManager.state.value.tabs
            .filterIsInstance<HomeTab>()
            .forEach { it.refreshRecentFiles() }
    }

    if (showCustomLimitDialog) {
        var customLimitInput by remember {
            mutableStateOf(if (prefs.recentFilesLimit >= 0) prefs.recentFilesLimit.toString() else "25")
        }
        AlertDialog(
            onDismissRequest = { showCustomLimitDialog = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.FilterNone,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.recent_files_limit),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Column {
                    Text(
                        text = "Enter a custom maximum number of recent files (0 disables recent files loading):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    OutlinedTextField(
                        value = customLimitInput,
                        onValueChange = { input ->
                            customLimitInput = input.filter { it.isDigit() }
                        },
                        label = { Text("Limit (0 or higher)") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = customLimitInput.toIntOrNull()
                        if (parsed != null && parsed >= 0) {
                            prefs.recentFilesLimit = parsed
                            refreshHomeRecentFiles()
                        }
                        showCustomLimitDialog = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.apply))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCustomLimitDialog = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showExcludedPathsDialog) {
        BottomSheetDialog(
            onDismissRequest = { showExcludedPathsDialog = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                SheetTitle(
                    text = stringResource(R.string.excluded_paths),
                    modifier = Modifier
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                )

                Space(size = 16.dp)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    var newPathText by remember { mutableStateOf("") }
                    var isRegexMode by remember { mutableStateOf(false) }
                    val trimmedInput = newPathText.trim()
                    val regexError = if (isRegexMode && trimmedInput.isNotEmpty()) {
                        RecentFilesExclusionMatcher.validateRegexPattern(trimmedInput)
                    } else null
                    val isAddButtonEnabled = trimmedInput.isNotEmpty() && regexError == null

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = !isRegexMode,
                            onClick = { isRegexMode = false },
                            label = { Text("Path prefix") }
                        )
                        FilterChip(
                            selected = isRegexMode,
                            onClick = { isRegexMode = true },
                            label = { Text("Regex (name / ext)") }
                        )
                    }

                    OutlinedTextField(
                        value = newPathText,
                        onValueChange = { newPathText = it },
                        label = {
                            Text(
                                if (isRegexMode) "Filename or extension regex"
                                else stringResource(R.string.add_new_path)
                            )
                        },
                        placeholder = {
                            Text(
                                text = if (isRegexMode) """\.(log|tmp)$ or ^IMG_2020""" else "/storage/emulated/0/example",
                                modifier = Modifier.alpha(0.4f)
                            )
                        },
                        isError = regexError != null,
                        supportingText = if (regexError != null) {
                            { Text(regexError) }
                        } else if (isRegexMode) {
                            { Text("Matches filename (case-insensitive); include '/' to match full path") }
                        } else null,
                        leadingIcon = {
                            Icon(
                                imageVector = if (isRegexMode) Icons.Rounded.Block else Icons.Rounded.CreateNewFolder,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = {
                                    if (isAddButtonEnabled) {
                                        val entry = if (isRegexMode) {
                                            RecentFilesExclusionMatcher.formatRegexRule(trimmedInput)
                                        } else {
                                            trimmedInput
                                        }
                                        val currentPaths =
                                            prefs.excludedPathsFromRecentFiles.toMutableSet()
                                        currentPaths.add(entry)
                                        prefs.excludedPathsFromRecentFiles = currentPaths
                                        refreshHomeRecentFiles()
                                        newPathText = ""
                                    }
                                },
                                enabled = isAddButtonEnabled,
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = if (isAddButtonEnabled) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                                    }
                                )
                            }
                        },
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        singleLine = true
                    )

                    val excludedPathsList = prefs.excludedPathsFromRecentFiles.toList()

                    if (excludedPathsList.isNotEmpty()) {
                        Text(
                            text = stringResource(R.string.excluded_paths),
                            style = MaterialTheme.typography.titleSmallEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
                        )

                        LazyColumn(
                            modifier = Modifier.heightIn(max = 300.dp),
                            verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                        ) {
                            itemsIndexed(excludedPathsList) { index, path ->
                                val isRegexEntry = RecentFilesExclusionMatcher.isRegexRule(path)
                                val displayLabel = if (isRegexEntry) {
                                    RecentFilesExclusionMatcher.rawRegexPattern(path)
                                } else {
                                    path
                                }
                                val shape = segmentedCardShape(index, excludedPathsList.size)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clipSegmented(shape),
                                    shape = shape,
                                    color = MaterialTheme.colorScheme.surfaceContainer
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isRegexEntry) Icons.Rounded.Block else Icons.Rounded.Folder,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(end = 12.dp)
                                        )

                                        Column(modifier = Modifier.weight(1f)) {
                                            if (isRegexEntry) {
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = RoundedCornerShape(4.dp),
                                                    modifier = Modifier.padding(bottom = 2.dp)
                                                ) {
                                                    Text(
                                                        text = "REGEX",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = displayLabel,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        IconButton(
                                            onClick = {
                                                val currentPaths =
                                                    prefs.excludedPathsFromRecentFiles.toMutableSet()
                                                currentPaths.remove(path)
                                                prefs.excludedPathsFromRecentFiles = currentPaths
                                                refreshHomeRecentFiles()
                                            },
                                            shapes = IconButtonDefaults.shapes()
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.large,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 28.dp, horizontal = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOff,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .padding(bottom = 12.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
                                )

                                Text(
                                    text = stringResource(R.string.no_excluded_paths),
                                    style = MaterialTheme.typography.titleMediumEmphasized,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center
                                )

                                Text(
                                    text = stringResource(R.string.add_paths_to_exclude_desc),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val canDisableOnHome = prefs.showRecentInSidebar || prefs.showRecentInCategories

    Container(
        sectionId = "recent_files",
        title = stringResource(R.string.recent_files),
        icon = Icons.Rounded.History
    ) {
        if (showAutoTuneDialog) {
            AlertDialog(
                onDismissRequest = { showAutoTuneDialog = false },
                shape = MaterialTheme.shapes.largeIncreased,
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Speed,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = {
                    Text(
                        text = "Auto-tune for this device",
                        style = MaterialTheme.typography.headlineSmallEmphasized
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Tier: ${recommendedProfile.tier.label}",
                                    style = MaterialTheme.typography.titleSmallEmphasized,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                Text(
                                    text = DevicePerformanceTuner.formatHardwareSummary(hardwareSpecs),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        val rows = remember(recommendedProfile) {
                            listOf(
                                "Recent files limit" to recommendedProfile.recentFilesLimit.toString(),
                                "Folder tint scan" to if (recommendedProfile.folderScanForTint) "On" else "Off",
                                "Folder item counts" to if (recommendedProfile.showFolderContentCount) "On" else "Off",
                                "Extensive hidden scan" to if (recommendedProfile.extensiveRecentScan) "On" else "Off",
                                "Deep empty folder check" to if (recommendedProfile.deepEmptyFolderCheck) "On" else "Off",
                                "Viewer offscreen pages" to recommendedProfile.viewerOffscreenPages.toString(),
                                "Thumbnail decode cap" to "${recommendedProfile.thumbnailDecodePxCap}px"
                            )
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rows.forEach { (label, value) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = value,
                                            style = MaterialTheme.typography.labelMediumEmphasized.copy(
                                                fontFeatureSettings = "tnum"
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            DevicePerformanceTuner.applyProfile(prefs, recommendedProfile)
                            refreshHomeRecentFiles()
                            showMsg("Applied ${recommendedProfile.tier.label} profile")
                            showAutoTuneDialog = false
                        },
                        shapes = ButtonDefaults.shapes()
                    ) { Text("Apply") }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showAutoTuneDialog = false },
                        shapes = ButtonDefaults.shapes()
                    ) { Text("Cancel") }
                }
            )
        }

        PreferenceItem(
            label = "Auto-tune performance & limits",
            supportingText = if (prefs.dynamicPerformanceTier.isNotEmpty()) {
                "Last profile: ${prefs.dynamicPerformanceTier} • Tap to inspect & re-tune (${recommendedProfile.tier.label})"
            } else {
                "Recommended: ${recommendedProfile.tier.label} (${recommendedProfile.recentFilesLimit} recent files)"
            },
            icon = Icons.Rounded.Speed,
            onClick = { showAutoTuneDialog = true }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.recent_files_limit),
            supportingText = when (prefs.recentFilesLimit) {
                -1 -> "Unlimited (lists all recent files ordered from newest to oldest)"
                0 -> "0 (Recent files disabled)"
                else -> "Show up to ${prefs.recentFilesLimit} most recently modified files"
            },
            icon = Icons.Rounded.FilterNone,
            onClick = {
                val unlimitedIndex = recentFilesLimits.indexOf("Unlimited")
                val customIndex = recentFilesLimits.lastIndex
                val selectedIdx = if (prefs.recentFilesLimit == -1) {
                    unlimitedIndex
                } else {
                    recentFilesLimits.indexOf(prefs.recentFilesLimit.toString())
                        .takeIf { it >= 0 } ?: customIndex
                }
                prefs.singleChoiceDialog.show(
                    title = globalClass.getString(R.string.recent_files_limit),
                    description = "Maximum number of recent files to list (0 disables loading, Unlimited lists all files from newer to older)",
                    choices = recentFilesLimits,
                    selectedChoice = selectedIdx,
                    onSelect = { idx ->
                        val chosen = recentFilesLimits[idx]
                        when (chosen) {
                            "Unlimited" -> {
                                prefs.recentFilesLimit = -1
                                refreshHomeRecentFiles()
                            }
                            "Dynamic" -> {
                                prefs.recentFilesLimit = recommendedProfile.recentFilesLimit
                                refreshHomeRecentFiles()
                                showMsg("Set recent files limit to ${recommendedProfile.recentFilesLimit} (${recommendedProfile.tier.label})")
                            }
                            "Custom…" -> {
                                showCustomLimitDialog = true
                            }
                            else -> {
                                prefs.recentFilesLimit = chosen.toIntOrNull() ?: 500
                                refreshHomeRecentFiles()
                            }
                        }
                    }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Show Recent files in sidebar",
            supportingText = "Add a quick Recent files shortcut inside the navigation drawer",
            icon = Icons.Rounded.Menu,
            switchState = prefs.showRecentInSidebar,
            onSwitchChange = { enabled ->
                prefs.showRecentInSidebar = enabled
                if (!enabled && !prefs.showRecentInCategories) {
                    prefs.disableRecentOnHomeTab = false
                    refreshHomeRecentFiles()
                }
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Show Recent files under Categories",
            supportingText = "Display a Recent files tile inside the Home Categories grid",
            icon = Icons.Rounded.Category,
            switchState = prefs.showRecentInCategories,
            onSwitchChange = { enabled ->
                prefs.showRecentInCategories = enabled
                if (!enabled && !prefs.showRecentInSidebar) {
                    prefs.disableRecentOnHomeTab = false
                    refreshHomeRecentFiles()
                }
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Disable Recent files on Home tab",
            supportingText = if (canDisableOnHome) {
                "Hide the Recent files carousel from the Home tab"
            } else {
                "Enable Recent files in Sidebar or Categories first to disable it on the Home tab"
            },
            icon = Icons.Rounded.Home,
            enabled = canDisableOnHome,
            onDisabledClick = {
                globalClass.showMsg("Enable Recent files in Sidebar or Categories first to disable it on the Home tab")
            },
            switchState = prefs.disableRecentOnHomeTab && canDisableOnHome,
            onSwitchChange = { enabled ->
                if (canDisableOnHome) {
                    prefs.disableRecentOnHomeTab = enabled
                    if (!enabled) {
                        refreshHomeRecentFiles()
                    }
                }
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.extensive_recent_files_scan),
            supportingText = stringResource(R.string.scan_hidden_files_and_folders),
            icon = Icons.AutoMirrored.Rounded.ManageSearch,
            switchState = !prefs.removeHiddenPathsFromRecentFiles,
            onSwitchChange = { enabled ->
                prefs.removeHiddenPathsFromRecentFiles = !enabled
                if (enabled) {
                    StorageProvider.triggerRecentFilesIndexingIfNeeded(forceRebuild = false) {
                        refreshHomeRecentFiles()
                    }
                } else {
                    refreshHomeRecentFiles()
                }
            }
        )

        if (!prefs.removeHiddenPathsFromRecentFiles) {
            PreferenceDivider()

            val isIndexing = StorageProvider.isIndexingRecentFiles
            val indexedCount = StorageProvider.indexedRecentFilesCount
            PreferenceItem(
                label = "Recent files index",
                supportingText = if (isIndexing) {
                    "Indexing device files… ($indexedCount files indexed)"
                } else if (indexedCount > 0) {
                    "$indexedCount files indexed • Tap to rebuild index"
                } else {
                    "Tap to build recent files index now"
                },
                icon = Icons.Rounded.History,
                enabled = !isIndexing,
                onDisabledClick = {
                    globalClass.showMsg("Recent files indexing is already in progress")
                },
                onClick = {
                    StorageProvider.triggerRecentFilesIndexingIfNeeded(forceRebuild = true) {
                        refreshHomeRecentFiles()
                    }
                }
            )
        }

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.hide_temp_and_db_files),
            supportingText = stringResource(R.string.hide_temp_and_db_files_desc),
            icon = Icons.Rounded.DeleteSweep,
            switchState = prefs.hideTempAndDbFilesFromRecentFiles,
            onSwitchChange = {
                prefs.hideTempAndDbFilesFromRecentFiles = it
                refreshHomeRecentFiles()
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.excluded_paths),
            supportingText = stringResource(R.string.manage_excluded_paths),
            icon = Icons.Rounded.Block,
            onClick = { showExcludedPathsDialog = true }
        )
    }
}
