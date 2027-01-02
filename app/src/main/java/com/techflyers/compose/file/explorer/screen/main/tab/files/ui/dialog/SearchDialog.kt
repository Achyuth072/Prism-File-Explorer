package com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FileCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenu
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenuItem
import com.techflyers.compose.file.explorer.common.ui.SegmentedPicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.techflyers.compose.file.explorer.common.ui.DialogStatusBar
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.block
import com.techflyers.compose.file.explorer.common.copyToClipboard
import com.techflyers.compose.file.explorer.common.showMsg
import com.techflyers.compose.file.explorer.common.ui.Space
import com.techflyers.compose.file.explorer.common.ui.fastScrollbar
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.ContentHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.VirtualFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.VirtualFileHolder.Companion.SEARCH
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.SearchFileFilter
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.SearchManager
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.SearchOptions
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.SearchResult
import com.techflyers.compose.file.explorer.screen.main.tab.files.search.SearchScope
import com.techflyers.compose.file.explorer.screen.main.tab.files.task.CopyTask
import com.techflyers.compose.file.explorer.screen.main.tab.files.task.CopyTaskParameters
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.FileItemRow
import com.techflyers.compose.file.explorer.screen.main.ui.TooltipIconButton
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun SearchDialog(
    show: Boolean,
    tab: FilesTab,
    onDismissRequest: () -> Unit
) {
    val searchManager = globalClass.searchManager
    val scope = rememberCoroutineScope()

    if (show) {
        val context = LocalContext.current
        val useDarkIcons = !isSystemInDarkTheme()
        var showAdvancedOptions by remember { mutableStateOf(false) }
        val prefs = globalClass.preferencesManager
        val filterAtBottom = prefs.filterBarAtBottom

        // Auto-trigger search on type or filter change with debounce
        LaunchedEffect(
            searchManager.searchQuery,
            searchManager.searchOptions.selectedFormats,
            searchManager.searchOptions.selectedFilterIds,
            prefs.filterConfigVersion
        ) {
            val hasFormats = searchManager.searchOptions.hasActiveFilters()
            val hasQuery = searchManager.searchQuery.length >= 2
            if ((hasQuery || hasFormats) && !searchManager.isAiMode) {
                if (searchManager.isSearching) {
                    searchManager.stopSearch()
                }
                delay(300)
                searchManager.startSearch(tab)
            } else if (!hasQuery && !hasFormats) {
                searchManager.stopSearch()
                searchManager.clearResults()
            }
        }

        val searchAtBottom = globalClass.preferencesManager.searchAtBottom

        LaunchedEffect(show, tab.isHomeSearchTab) {
            val savedScope = SearchScope.fromStored(globalClass.preferencesManager.searchScope)
            val effectiveScope = if (tab.isHomeSearchTab && globalClass.preferencesManager.searchExternalStorageFromHome) {
                SearchScope.ALL_STORAGE
            } else {
                savedScope
            }
            if (searchManager.searchScope != effectiveScope) {
                searchManager.searchScope = effectiveScope
            }
        }

        var userChangedScope by remember { mutableStateOf(false) }

        // Persist scope preferences on close instead of on each tap so the underlying
        // HomeTabContentView does not recompose mid-animation while the dialog is open.
        DisposableEffect(Unit) {
            val initialScope = globalClass.preferencesManager.searchScope
            val initialExternalFromHome = globalClass.preferencesManager.searchExternalStorageFromHome
            onDispose {
                if (!userChangedScope) return@onDispose
                val chosenScope = searchManager.searchScope
                val chosenExternalFromHome = chosenScope == SearchScope.ALL_STORAGE
                if (initialScope != chosenScope.name) {
                    globalClass.preferencesManager.searchScope = chosenScope.name
                }
                if (initialExternalFromHome != chosenExternalFromHome) {
                    globalClass.preferencesManager.searchExternalStorageFromHome = chosenExternalFromHome
                }
            }
        }

        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(
                dismissOnClickOutside = false,
                decorFitsSystemWindows = false,
                usePlatformDefaultWidth = false
            )
        ) {
            // Status bar color fix
            val color = MaterialTheme.colorScheme.surface
            DialogStatusBar(color = color, darkIcons = useDarkIcons)

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .background(
                        MaterialTheme.colorScheme.surface,
                        RoundedCornerShape(0.dp)
                    )
            ) {
                if (!searchAtBottom) {
                    // Search Header
                    SearchHeader(
                        searchManager = searchManager,
                        onBackClick = onDismissRequest,
                        onSearchClick = { searchManager.startSearch(tab) },
                        onAdvancedToggle = { showAdvancedOptions = !showAdvancedOptions },
                        onAiToggle = { searchManager.toggleAiMode(tab) }
                    )

                    // Format Tag Filters (Top position)
                    if (!filterAtBottom) {
                        SearchFilterTagsRow(
                            selectedFilterIds = searchManager.searchOptions.selectedFilterIds,
                            onFilterIdToggled = { filterId ->
                                val current = searchManager.searchOptions.selectedFilterIds
                                val next = if (current.contains(filterId)) current - filterId else current + filterId
                                searchManager.searchOptions = searchManager.searchOptions.copy(selectedFilterIds = next)
                            },
                            onClearAll = {
                                searchManager.searchOptions = searchManager.searchOptions.copy(
                                    selectedFormats = emptySet(),
                                    selectedFilterIds = emptySet()
                                )
                            }
                        )
                    }

                    // Advanced Options
                    AnimatedVisibility(
                        visible = showAdvancedOptions,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        AdvancedOptionsPanel(
                            options = searchManager.searchOptions,
                            onOptionsChange = { searchManager.searchOptions = it },
                            scopeSection = {
                                SearchScopeSection(
                                    searchManager = searchManager,
                                    onScopeSelected = { userChangedScope = true }
                                )
                            }
                        )
                    }
                } else if (!filterAtBottom) {
                    SearchFilterTagsRow(
                        selectedFilterIds = searchManager.searchOptions.selectedFilterIds,
                        onFilterIdToggled = { filterId ->
                            val current = searchManager.searchOptions.selectedFilterIds
                            val next = if (current.contains(filterId)) current - filterId else current + filterId
                            searchManager.searchOptions = searchManager.searchOptions.copy(selectedFilterIds = next)
                        },
                        onClearAll = {
                            searchManager.searchOptions = searchManager.searchOptions.copy(
                                selectedFormats = emptySet(),
                                selectedFilterIds = emptySet()
                            )
                        }
                    )
                }

                // Search Progress
                AnimatedVisibility(
                    visible = searchManager.isSearching || searchManager.isIndexing,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    SearchProgressPanel(searchManager = searchManager)
                }

                // Results Section
                Box(modifier = Modifier.weight(1f)) {
                    SearchResultsSection(
                        searchManager = searchManager,
                        tab = tab,
                        context = context,
                        onExpandClick = { selectedHolders ->
                            val expandedTab = FilesTab(VirtualFileHolder(SEARCH))
                            if (selectedHolders.isNotEmpty()) {
                                selectedHolders.forEach { holder ->
                                    expandedTab.selectedFiles[holder.uniquePath] = holder
                                }
                                expandedTab.selectedFilesCount = expandedTab.selectedFiles.size
                                expandedTab.updateSelectedFilesSize()
                            }
                            globalClass.mainActivityManager.addTabAndSelect(expandedTab)
                            onDismissRequest()
                        },
                        onDismissRequest = onDismissRequest
                    )
                }

                // Format Tag Filters (Bottom position)
                if (filterAtBottom) {
                    HorizontalDivider(thickness = 0.5.dp)
                    SearchFilterTagsRow(
                        selectedFilterIds = searchManager.searchOptions.selectedFilterIds,
                        onFilterIdToggled = { filterId ->
                            val current = searchManager.searchOptions.selectedFilterIds
                            val next = if (current.contains(filterId)) current - filterId else current + filterId
                            searchManager.searchOptions = searchManager.searchOptions.copy(selectedFilterIds = next)
                        },
                        onClearAll = {
                            searchManager.searchOptions = searchManager.searchOptions.copy(
                                selectedFormats = emptySet(),
                                selectedFilterIds = emptySet()
                            )
                        },
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (searchAtBottom) {
                    AnimatedVisibility(
                        visible = showAdvancedOptions,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        AdvancedOptionsPanel(
                            options = searchManager.searchOptions,
                            onOptionsChange = { searchManager.searchOptions = it },
                            scopeSection = {
                                SearchScopeSection(
                                    searchManager = searchManager,
                                    onScopeSelected = { userChangedScope = true }
                                )
                            }
                        )
                    }
                    HorizontalDivider(thickness = 0.5.dp)
                    SearchHeader(
                        searchManager = searchManager,
                        onBackClick = onDismissRequest,
                        onSearchClick = { searchManager.startSearch(tab) },
                        onAdvancedToggle = { showAdvancedOptions = !showAdvancedOptions },
                        onAiToggle = { searchManager.toggleAiMode(tab) }
                    )
                }
            }

            // AI Model Choice and Download Dialogs
            if (com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.showModelChoiceDialog) {
                com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelChoiceDialog(
                    onChoose = { variant ->
                        com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.showModelChoiceDialog = false
                        scope.launch {
                            com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.downloadModel(context, variant)
                        }
                    },
                    onDismiss = {
                        com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.showModelChoiceDialog = false
                        searchManager.isAiMode = false
                    }
                )
            }

            if (com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.isDownloading) {
                com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadProgressDialog(
                    onCancel = {
                        com.techflyers.compose.file.explorer.screen.main.tab.files.search.ai.ModelDownloadManager.cancelDownload()
                        searchManager.isAiMode = false
                    }
                )
            }
        }
    }
}

@Composable
private fun SearchHeader(
    searchManager: SearchManager,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onAdvancedToggle: () -> Unit,
    onAiToggle: () -> Unit
) {
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        keyboardController?.show()
    }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .block(
                    borderSize = 0.dp,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                value = searchManager.searchQuery,
                onValueChange = { searchManager.searchQuery = it },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                ),
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_query),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                },
                leadingIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (searchManager.searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchManager.searchQuery = ""
                                    searchManager.stopSearch()
                                    if (!searchManager.searchOptions.hasActiveFilters()) {
                                        searchManager.clearResults()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search query"
                                )
                            }
                        }
                        if (searchManager.isSearching) {
                            IconButton(
                                onClick = {
                                    if (searchManager.isSearching) {
                                        searchManager.stopSearch()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Stop,
                                    contentDescription = stringResource(R.string.stop),
                                )
                            }
                        } else {
                            IconButton(onClick = onSearchClick) {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.search),
                                )
                            }
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearchClick() }),
                singleLine = true,
            )

            if (searchManager.isAiMode) {
                FilledTonalIconButton(
                    onClick = onAiToggle,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Mode"
                    )
                }
            } else {
                IconButton(onClick = onAiToggle) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "AI Mode",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            IconButton(onClick = onAdvancedToggle) {
                Icon(
                    imageVector = Icons.Rounded.Tune,
                    contentDescription = stringResource(R.string.advanced_options),
                )
            }
        }
    }
}

@Composable
private fun SearchScopeSection(
    searchManager: SearchManager,
    onScopeSelected: () -> Unit,
) {
    Column {
        Text(
            text = "Search scope",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Space(size = 6.dp)
        SegmentedPicker(
            items = SearchScope.entries,
            selected = searchManager.searchScope,
            onSelect = { scopeOption ->
                searchManager.searchScope = scopeOption
                onScopeSelected()
            },
            label = { it.label },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AdvancedOptionsPanel(
    options: SearchOptions,
    onOptionsChange: (SearchOptions) -> Unit,
    scopeSection: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 14.dp)
        ) {
            Text(
                text = stringResource(R.string.advanced_options),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary
            )

            Space(size = 12.dp)

            // Search Options Row 1
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OptionSwitch(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.ignore_case),
                    checked = options.ignoreCase,
                    onCheckedChange = { onOptionsChange(options.copy(ignoreCase = it)) },
                    icon = Icons.Rounded.TextFields
                )

                OptionSwitch(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.use_regex),
                    checked = options.useRegex,
                    onCheckedChange = { onOptionsChange(options.copy(useRegex = it)) },
                    icon = Icons.Rounded.Code
                )
            }

            Space(size = 8.dp)

            // Search Options Row 2
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OptionSwitch(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.by_extension),
                    checked = options.searchByExtension,
                    onCheckedChange = { onOptionsChange(options.copy(searchByExtension = it)) },
                    icon = Icons.Rounded.Extension
                )

                OptionSwitch(
                    modifier = Modifier.weight(1f),
                    label = stringResource(R.string.in_content),
                    checked = options.searchInFileContent,
                    onCheckedChange = { onOptionsChange(options.copy(searchInFileContent = it)) },
                    icon = Icons.Rounded.Description
                )
            }

            Space(size = 12.dp)

            // Search Scope (Folder / Subfolders / All) — isolated so taps only recompose this picker
            scopeSection()

            Space(size = 12.dp)

            // Max Results Options
            Column {
                Text(
                    text = stringResource(
                        R.string.max_results,
                        if (options.maxResults == -1) globalClass.getString(R.string.unlimited) else options.maxResults.toString()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Space(size = 8.dp)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val maxResultsOptions = listOf(10, 100, 1000, 5000, 10000)
                    val labels = listOf("10", "100", "1K", "5K", "10K")

                    maxResultsOptions.forEachIndexed { index, value ->
                        val isSelected = options.maxResults == value
                        TextButton(
                            onClick = { onOptionsChange(options.copy(maxResults = value)) },
                            modifier = Modifier.weight(1f),
                            shape = CircleShape,
                            colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                                containerColor = if (isSelected)
                                    MaterialTheme.colorScheme.secondaryContainer
                                else MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = if (isSelected)
                                    MaterialTheme.colorScheme.onSecondaryContainer
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Text(
                                text = labels[index],
                                style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OptionSwitch(
    modifier: Modifier = Modifier,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector
) {
    Surface(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .clickable { onCheckedChange(!checked) },
        color = if (checked) {
            MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (checked) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = if (checked) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.weight(1f))

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.graphicsLayer { scaleX = 0.8f; scaleY = 0.8f },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = MaterialTheme.colorScheme.primary,
                    checkedTrackColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SearchProgressPanel(searchManager: SearchManager) {
    val title = if (searchManager.isIndexing) {
        "AI Semantic Indexing: ${searchManager.indexingPhase}"
    } else {
        stringResource(R.string.searching)
    }

    val progress = if (searchManager.isIndexing) {
        if (searchManager.indexingTotal > 0) {
            searchManager.indexingCurrent.toFloat() / searchManager.indexingTotal.toFloat()
        } else {
            -1f
        }
    } else {
        searchManager.searchProgress
    }

    val currentFile = if (searchManager.isIndexing) {
        if (searchManager.indexingTotal > 0) {
            "File ${searchManager.indexingCurrent} of ${searchManager.indexingTotal}"
        } else {
            ""
        }
    } else {
        searchManager.currentSearchingFile
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (progress <= -1f) {
                    LoadingIndicator(modifier = Modifier.size(20.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            if (progress > 0) {
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        if (progress > -1f) {
            Space(size = 8.dp)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }

        if (currentFile.isNotEmpty()) {
            Space(size = 8.dp)
            Text(
                text = currentFile,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SearchResultsSection(
    searchManager: SearchManager,
    tab: FilesTab,
    context: android.content.Context,
    onExpandClick: (List<ContentHolder>) -> Unit,
    onDismissRequest: () -> Unit
) {
    val selectedSearchFiles = remember { mutableStateMapOf<String, ContentHolder>() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPropertiesDialog by remember { mutableStateOf(false) }

    val distinctResultHolders = remember(searchManager.searchResults.size, searchManager.searchResults.toList()) {
        searchManager.searchResults.map { it.file }.distinctBy { it.uniquePath }
    }

    LaunchedEffect(searchManager.searchResults.size) {
        if (searchManager.searchResults.isEmpty()) {
            selectedSearchFiles.clear()
        }
    }

    val isSelectionMode = selectedSearchFiles.isNotEmpty()
    val allSelected = distinctResultHolders.isNotEmpty() && selectedSearchFiles.size == distinctResultHolders.size

    fun toggleSelectItem(holder: ContentHolder) {
        if (selectedSearchFiles.containsKey(holder.uniquePath)) {
            selectedSearchFiles.remove(holder.uniquePath)
        } else {
            selectedSearchFiles[holder.uniquePath] = holder
        }
    }

    fun toggleSelectAll() {
        if (allSelected) {
            selectedSearchFiles.clear()
        } else {
            distinctResultHolders.forEach { holder ->
                selectedSearchFiles[holder.uniquePath] = holder
            }
        }
    }

    DeleteConfirmationDialog(
        show = showDeleteDialog,
        tab = tab,
        customFiles = selectedSearchFiles.values.toList(),
        onDeleted = { deletedHolders ->
            val deletedSet = deletedHolders.map { it.uniquePath }.toSet()
            searchManager.searchResults.removeAll { it.file.uniquePath in deletedSet }
            selectedSearchFiles.clear()
        },
        onDismissRequest = { showDeleteDialog = false }
    )

    FilePropertiesDialog(
        show = showPropertiesDialog,
        tab = tab,
        customSelection = selectedSearchFiles.values.toList(),
        onDismissRequest = { showPropertiesDialog = false }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
    ) {
        // Results Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.surface)
                .padding(top = 12.dp, bottom = if (searchManager.searchResults.isEmpty()) 12.dp else 8.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelectionMode) {
                val foldersCount = selectedSearchFiles.values.count { it.isFolder }
                val filesCount = selectedSearchFiles.size - foldersCount
                IconButton(
                    onClick = { selectedSearchFiles.clear() },
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.deselect_all),
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Space(6.dp)
                Text(
                    text = "${selectedSearchFiles.size} selected ($foldersCount folders, $filesCount files)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Text(
                    text = stringResource(R.string.search_results, searchManager.searchResults.size),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (searchManager.searchResults.isNotEmpty()) {
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { toggleSelectAll() }
                ) {
                    Text(
                        stringResource(
                            if (allSelected) R.string.deselect_all else R.string.select_all
                        )
                    )
                }
                if (!isSelectionMode) {
                    TextButton(
                        onClick = { searchManager.clearResults() }
                    ) {
                        Text(stringResource(R.string.clear))
                    }
                }
                if (!searchManager.isSearching) {
                    Space(4.dp)
                    TextButton(onClick = { onExpandClick(selectedSearchFiles.values.toList()) }) {
                        Text(stringResource(R.string.expand))
                    }
                }
            }
        }

        // Results List
        val resultsListState = rememberLazyListState()
        if (searchManager.searchResults.isEmpty() && !searchManager.isSearching &&
            (searchManager.searchQuery.isNotEmpty() || searchManager.searchOptions.selectedFormats.isNotEmpty())
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Space(12.dp)
                Text(
                    text = stringResource(R.string.no_results_found),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                state = resultsListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .fastScrollbar(resultsListState),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                itemsIndexed(
                    searchManager.searchResults,
                    key = { index, item -> "${item.file.uniquePath}_${item.matchType}_$index" }
                ) { _, searchResult ->
                    val isItemSelected = selectedSearchFiles.containsKey(searchResult.file.uniquePath)
                    SearchResultItem(
                        searchResult = searchResult,
                        isSelected = isItemSelected,
                        isSelectionMode = isSelectionMode,
                        onToggleSelect = { toggleSelectItem(searchResult.file) },
                        onItemClick = {
                            if (isSelectionMode) {
                                toggleSelectItem(searchResult.file)
                            } else if (searchResult.file.isFile()) {
                                tab.openFile(context, searchResult.file)
                            } else {
                                val activeTab = globalClass.mainActivityManager.getActiveTab()
                                if (activeTab !== tab) {
                                    onDismissRequest()
                                    globalClass.mainActivityManager.replaceCurrentTabWith(
                                        FilesTab(searchResult.file),
                                        keepCurrentTabAsParent = true
                                    )
                                } else {
                                    onDismissRequest()
                                    tab.openFolder(searchResult.file, rememberListState = false)
                                }
                            }
                        },
                        onLocateClick = {
                            onDismissRequest()
                            globalClass.mainActivityManager.replaceCurrentTabWith(
                                tab = FilesTab(source = searchResult.file)
                            )
                        },
                        onCopyPathClick = {
                            searchResult.file.uniquePath.copyToClipboard()
                            globalClass.showMsg(globalClass.getString(R.string.copied_to_clipboard))
                        }
                    )
                }
            }
        }

        // Bottom Multi-Select Action Bar for Search Results
        AnimatedVisibility(visible = isSelectionMode) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TooltipIconButton(
                        tooltip = stringResource(if (allSelected) R.string.deselect_all else R.string.select_all),
                        onClick = { toggleSelectAll() }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SelectAll,
                            contentDescription = stringResource(R.string.select_all)
                        )
                    }
                    TooltipIconButton(
                        tooltip = stringResource(R.string.copy),
                        onClick = {
                            val items = selectedSearchFiles.values.toList()
                            val copyHereTarget = tab.copyHereTargetFolder
                                ?: globalClass.mainActivityManager.state.value.tabs
                                    .filterIsInstance<FilesTab>()
                                    .firstOrNull { it.copyHereTargetFolder != null }
                                    ?.copyHereTargetFolder
                            if (copyHereTarget != null) {
                                tab.requestCopyHereTransfer(
                                    items = items,
                                    targetFolder = copyHereTarget,
                                    deleteSourceFiles = false,
                                    onConfirmed = { selectedSearchFiles.clear() }
                                )
                            } else {
                                globalClass.taskManager.addTask(
                                    CopyTask(items, deleteSourceFiles = false)
                                )
                                showMsg("Copied ${items.size} item(s) to task clipboard")
                                selectedSearchFiles.clear()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FileCopy,
                            contentDescription = stringResource(R.string.copy)
                        )
                    }
                    TooltipIconButton(
                        tooltip = stringResource(R.string.cut),
                        onClick = {
                            val items = selectedSearchFiles.values.toList()
                            val copyHereTarget = tab.copyHereTargetFolder
                                ?: globalClass.mainActivityManager.state.value.tabs
                                    .filterIsInstance<FilesTab>()
                                    .firstOrNull { it.copyHereTargetFolder != null }
                                    ?.copyHereTargetFolder
                            if (copyHereTarget != null) {
                                tab.requestCopyHereTransfer(
                                    items = items,
                                    targetFolder = copyHereTarget,
                                    deleteSourceFiles = true,
                                    onConfirmed = { selectedSearchFiles.clear() }
                                )
                            } else {
                                globalClass.taskManager.addTask(
                                    CopyTask(items, deleteSourceFiles = true)
                                )
                                showMsg("Cut ${items.size} item(s) to task clipboard")
                                selectedSearchFiles.clear()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCut,
                            contentDescription = stringResource(R.string.cut)
                        )
                    }
                    TooltipIconButton(
                        tooltip = stringResource(R.string.delete),
                        onClick = { showDeleteDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = stringResource(R.string.delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                    TooltipIconButton(
                        tooltip = stringResource(R.string.file_properties),
                        onClick = { showPropertiesDialog = true }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.file_properties)
                        )
                    }
                    TooltipIconButton(
                        tooltip = stringResource(R.string.expand),
                        onClick = { onExpandClick(selectedSearchFiles.values.toList()) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = stringResource(R.string.expand)
                        )
                    }
                }
            }
        }
    }
}

private const val COLLAPSED_MATCHES = 3

@Composable
private fun SearchResultItem(
    searchResult: SearchResult,
    isSelected: Boolean,
    isSelectionMode: Boolean,
    onToggleSelect: () -> Unit,
    onItemClick: () -> Unit,
    onLocateClick: () -> Unit,
    onCopyPathClick: () -> Unit
) {
    var showMoreOptionsMenu by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = onItemClick,
                onLongClick = {
                    if (!isSelected) {
                        onToggleSelect()
                    } else {
                        showMoreOptionsMenu = true
                    }
                }
            ),
        color = if (isSelected) {
            MaterialTheme.colorScheme.surfaceContainerHigh
        } else {
            MaterialTheme.colorScheme.surface
        },
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    // File item row (tapping the file/folder icon also toggles selection)
                    FileItemRow(
                        item = searchResult.file,
                        fileDetails = when (val file = searchResult.file) {
                            is LocalFileHolder -> file.basePath
                            is com.techflyers.compose.file.explorer.screen.main.tab.files.shizuku.ShizukuFileHolder ->
                                file.uniquePath.substringBeforeLast('/').ifEmpty { "/" }
                            else -> file.uniquePath
                        },
                        onFileIconClick = onToggleSelect
                    )
                }
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelect() },
                    colors = CheckboxDefaults.colors(
                        uncheckedColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .size(36.dp)
                )
            }

            // Content preview for content matches
            if (searchResult.matchType == SearchResult.MatchType.CONTENT && searchResult.matches.isNotEmpty()) {
                var showAll by remember(searchResult) { mutableStateOf(false) }
                val shown = if (showAll) searchResult.matches else searchResult.matches.take(COLLAPSED_MATCHES)
                shown.forEach { match ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        match.location?.let { location ->
                            Text(
                                text = stringResource(if (match.isPage) R.string.page else R.string.line, location),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(MaterialTheme.shapes.small)
                                .background(color = MaterialTheme.colorScheme.surfaceContainerHigh),
                        ) {
                            Text(
                                text = match.text,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(8.dp),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                if (searchResult.matchCount > COLLAPSED_MATCHES) {
                    Text(
                        text = when {
                            !showAll -> stringResource(R.string.show_all_matches, searchResult.matchCount)
                            searchResult.matchCount > searchResult.matches.size ->
                                stringResource(R.string.showing_first_matches, searchResult.matches.size, searchResult.matchCount)
                            else -> stringResource(R.string.show_less)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clickable { showAll = !showAll }
                            .padding(8.dp)
                    )
                }
            }
        }

        // Context menu
        SegmentedDropdownMenu(
            expanded = showMoreOptionsMenu,
            onDismissRequest = { showMoreOptionsMenu = false }
        ) {
            SegmentedDropdownMenuItem(
                text = { Text(text = if (isSelected) "Deselect" else "Select") },
                index = 0,
                count = 3,
                onClick = {
                    showMoreOptionsMenu = false
                    onToggleSelect()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null
                    )
                }
            )
            SegmentedDropdownMenuItem(
                text = { Text(text = stringResource(R.string.locate)) },
                index = 1,
                count = 3,
                onClick = {
                    showMoreOptionsMenu = false
                    onLocateClick()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.MyLocation,
                        contentDescription = null
                    )
                }
            )
            SegmentedDropdownMenuItem(
                text = { Text(text = stringResource(R.string.copy_path)) },
                index = 2,
                count = 3,
                onClick = {
                    showMoreOptionsMenu = false
                    onCopyPathClick()
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null
                    )
                }
            )
        }
    }
}

@Composable
private fun SearchFilterTagsRow(
    selectedFilterIds: Set<String>,
    onFilterIdToggled: (String) -> Unit,
    onClearAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prefs = globalClass.preferencesManager
    var showCustomizeDialog by remember { mutableStateOf(false) }
    val configuredFilters = remember(prefs.searchFiltersConfigJson, prefs.filterConfigVersion) {
        com.techflyers.compose.file.explorer.screen.main.tab.files.misc.FilterConfigManager.getSearchFilters().filter { it.isEnabled }
    }

    if (showCustomizeDialog) {
        FilterCustomizationDialog(
            initialScope = com.techflyers.compose.file.explorer.screen.main.tab.files.misc.FilterScope.SEARCH,
            onDismiss = { showCustomizeDialog = false }
        )
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 4.dp),
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item(key = "all") {
            val isAllSelected = selectedFilterIds.isEmpty()
            com.techflyers.compose.file.explorer.screen.main.tab.files.misc.CompactFilterChip(
                label = stringResource(R.string.all),
                selected = isAllSelected,
                onClick = onClearAll,
                onLongClick = { showCustomizeDialog = true }
            )
        }

        items(configuredFilters, key = { it.id }) { filterItem ->
            val isSelected = selectedFilterIds.contains(filterItem.id)
            com.techflyers.compose.file.explorer.screen.main.tab.files.misc.CompactFilterChip(
                label = filterItem.name,
                selected = isSelected,
                onClick = { onFilterIdToggled(filterItem.id) },
                onLongClick = { showCustomizeDialog = true }
            )
        }

        item(key = "customize_search_filters") {
            com.techflyers.compose.file.explorer.screen.main.tab.files.misc.CompactFilterCustomizeButton(
                onClick = { showCustomizeDialog = true }
            )
        }
    }
}
