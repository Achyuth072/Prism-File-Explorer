package com.techflyers.compose.file.explorer.screen.preferences

import android.annotation.SuppressLint
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.base.BaseActivity
import com.techflyers.compose.file.explorer.common.ui.LocalAdaptiveLayout
import com.techflyers.compose.file.explorer.common.ui.ProvideAdaptiveLayout
import com.techflyers.compose.file.explorer.common.ui.SafeSurface
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.fastScrollbar
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.techflyers.compose.file.explorer.screen.preferences.ui.AboutContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.AppInfoContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.AppearanceContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.BehaviorContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.FileListContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.FileOperationContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.LocalContainerSearchMatch
import com.techflyers.compose.file.explorer.screen.preferences.ui.LocalPreferenceSearchQuery
import com.techflyers.compose.file.explorer.screen.preferences.ui.PluginsEnginesContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.RecentFilesContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.ShizukuContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.SingleChoiceDialog
import com.techflyers.compose.file.explorer.screen.preferences.ui.TerminalContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.TextEditorContainer
import com.techflyers.compose.file.explorer.screen.preferences.ui.ViewersMediaContainer
import com.techflyers.compose.file.explorer.theme.FileExplorerTheme

class PreferencesActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableTransparentEdgeToEdge()
        checkPermissions()
    }

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    @SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
    override fun onPermissionGranted() {
        setContent {
            FileExplorerTheme {
                SafeSurface {
                    ProvideAdaptiveLayout {
                        val adaptive = LocalAdaptiveLayout.current
                        val prefs = globalClass.preferencesManager
                        var isSearchOpen by rememberSaveable { mutableStateOf(false) }
                        var searchQuery by rememberSaveable { mutableStateOf("") }
                        var activePhoneCategoryId by rememberSaveable { mutableStateOf<String?>(null) }
                        var selectedCategoryId by rememberSaveable {
                            mutableStateOf(
                                SettingsCategoryRegistry.resolveCategoryId(prefs.prefsLastSelectedCategory)
                            )
                        }
                        LaunchedEffect(selectedCategoryId) {
                            prefs.prefsLastSelectedCategory = selectedCategoryId
                        }

                        val isSearching = searchQuery.isNotBlank()
                        val searchResults = remember(searchQuery) {
                            SettingsCategoryRegistry.search(searchQuery)
                        }
                        val activePhoneCategory = activePhoneCategoryId?.let {
                            SettingsCategoryRegistry.findById(it)
                        }
                        val topBarTitle = if (!adaptive.isLargeScreenLandscape && activePhoneCategory != null) {
                            activePhoneCategory.title
                        } else {
                            stringResource(id = R.string.preferences)
                        }

                        BackHandler(enabled = isSearchOpen) {
                            isSearchOpen = false
                            searchQuery = ""
                        }
                        BackHandler(
                            enabled = !isSearchOpen && !adaptive.isLargeScreenLandscape && activePhoneCategoryId != null
                        ) {
                            activePhoneCategoryId = null
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                                    .background(color = colorScheme.surface)
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isSearchOpen) {
                                    val focusRequester = remember { FocusRequester() }
                                    LaunchedEffect(Unit) {
                                        focusRequester.requestFocus()
                                    }
                                    IconButton(onClick = {
                                        isSearchOpen = false
                                        searchQuery = ""
                                    }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = stringResource(id = R.string.back)
                                        )
                                    }
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier
                                            .weight(1f)
                                            .focusRequester(focusRequester),
                                        placeholder = {
                                            Text(
                                                text = "Search settings…",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = colorScheme.onSurfaceVariant
                                            )
                                        },
                                        singleLine = true,
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent,
                                            disabledIndicatorColor = Color.Transparent
                                        ),
                                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                        keyboardActions = KeyboardActions(onSearch = { })
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear search"
                                            )
                                        }
                                    }
                                } else {
                                    IconButton(
                                        onClick = {
                                            if (!adaptive.isLargeScreenLandscape && activePhoneCategoryId != null) {
                                                activePhoneCategoryId = null
                                            } else {
                                                onBackPressedDispatcher.onBackPressed()
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = stringResource(id = R.string.back)
                                        )
                                    }
                                    Text(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(start = 8.dp),
                                        text = topBarTitle,
                                        style = MaterialTheme.typography.titleLargeEmphasized,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(onClick = { isSearchOpen = true }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = stringResource(id = R.string.search)
                                        )
                                    }
                                }
                            }

                            SingleChoiceDialog()

                            CompositionLocalProvider(LocalPreferenceSearchQuery provides searchQuery) {
                                if (adaptive.isLargeScreenLandscape) {
                                    LargeScreenPreferencesContent(
                                        sidebarWidth = adaptive.sidebarWidth,
                                        selectedCategoryId = selectedCategoryId,
                                        onSelectCategory = {
                                            selectedCategoryId = it
                                            if (isSearchOpen) {
                                                isSearchOpen = false
                                                searchQuery = ""
                                            }
                                        },
                                        isSearching = isSearching,
                                        searchQuery = searchQuery,
                                        searchResults = searchResults,
                                        onClearSearch = { searchQuery = "" },
                                    )
                                } else if (isSearching) {
                                    SettingsSearchResultsPane(
                                        searchQuery = searchQuery,
                                        searchResults = searchResults,
                                        onClearSearch = { searchQuery = "" },
                                    )
                                } else if (activePhoneCategoryId == null) {
                                    PhoneSettingsIndex(
                                        onSelectCategory = { activePhoneCategoryId = it }
                                    )
                                } else {
                                    val phoneCategoryId = activePhoneCategoryId
                                    if (phoneCategoryId != null) {
                                        val detailListState = rememberLazyListState()
                                        LaunchedEffect(phoneCategoryId) {
                                            detailListState.scrollToItem(0)
                                        }
                                        LazyColumn(
                                            state = detailListState,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .fastScrollbar(detailListState),
                                            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            item(key = phoneCategoryId) {
                                                SettingsCategoryContent(phoneCategoryId)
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
    }
}

@Composable
private fun PhoneSettingsIndex(
    onSelectCategory: (String) -> Unit,
) {
    val listState = rememberLazyListState()
    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .fastScrollbar(listState),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(
            items = SettingsCategoryRegistry.indexGroups,
            key = { group -> group.joinToString("-") }
        ) { groupIds ->
            val groupCategories = groupIds.mapNotNull { SettingsCategoryRegistry.findById(it) }
            Column(verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)) {
                groupCategories.forEachIndexed { index, category ->
                    SettingsIndexRow(
                        category = category,
                        shape = segmentedCardShape(index = index, count = groupCategories.size),
                        onClick = { onSelectCategory(category.id) },
                    )
                }
            }
        }
        item(key = "bottom_spacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SettingsIndexRow(
    category: SettingsCategory,
    shape: RoundedCornerShape,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .pressMorphClip(
                interactionSource = interactionSource,
                shape = shape,
                pressedRadius = 12.dp,
            )
            .background(colorScheme.surfaceContainer)
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.medium)
                .background(colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                tint = colorScheme.onPrimaryContainer,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.title,
                style = MaterialTheme.typography.titleMedium,
                color = colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = category.summary,
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SettingsSearchResultsPane(
    searchQuery: String,
    searchResults: List<SettingsSearchGroup>,
    onClearSearch: () -> Unit,
) {
    if (searchResults.isEmpty()) {
        SettingsEmptySearchState(
            query = searchQuery,
            onClear = onClearSearch,
        )
        return
    }

    val resultsListState = rememberLazyListState()
    LaunchedEffect(searchQuery) {
        resultsListState.scrollToItem(0)
    }
    LazyColumn(
        state = resultsListState,
        modifier = Modifier
            .fillMaxSize()
            .fastScrollbar(resultsListState),
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(
            items = searchResults,
            key = { it.category.id }
        ) { group ->
            val showAllInCategory = group.titleMatched || (group.summaryMatched && group.matchedItems.isEmpty())
            CompositionLocalProvider(LocalContainerSearchMatch provides showAllInCategory) {
                SettingsCategoryContent(group.category.id)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SettingsEmptySearchState(
    query: String,
    onClear: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(MaterialTheme.shapes.large)
                    .background(colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.SearchOff,
                    contentDescription = null,
                    tint = colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = "No settings found",
                style = MaterialTheme.typography.titleLargeEmphasized,
                color = colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "No preferences match \"${query.trim()}\"",
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            FilledTonalButton(onClick = onClear) {
                Text(text = "Clear search")
            }
        }
    }
}

@Composable
private fun LargeScreenPreferencesContent(
    sidebarWidth: Dp,
    selectedCategoryId: String,
    onSelectCategory: (String) -> Unit,
    isSearching: Boolean,
    searchQuery: String,
    searchResults: List<SettingsSearchGroup>,
    onClearSearch: () -> Unit,
) {
    val detailListState = rememberLazyListState()
    var lastCategory by rememberSaveable { mutableStateOf(selectedCategoryId) }

    LaunchedEffect(selectedCategoryId) {
        if (selectedCategoryId != lastCategory) {
            lastCategory = selectedCategoryId
            detailListState.scrollToItem(0)
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        Surface(
            modifier = Modifier
                .width(sidebarWidth)
                .fillMaxHeight(),
            color = colorScheme.surfaceContainerLow
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                SettingsCategoryRegistry.categories.forEach { category ->
                    val isSelected = !isSearching && category.id == selectedCategoryId
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.medium)
                            .background(
                                if (isSelected) colorScheme.secondaryContainer
                                else Color.Transparent
                            )
                            .clickable { onSelectCategory(category.id) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            tint = if (isSelected) colorScheme.onSecondaryContainer
                            else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = category.title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isSelected) colorScheme.onSecondaryContainer
                            else colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        VerticalDivider(
            thickness = 1.dp,
            color = colorScheme.outlineVariant.copy(alpha = 0.5f)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .background(colorScheme.surface)
        ) {
            if (isSearching) {
                SettingsSearchResultsPane(
                    searchQuery = searchQuery,
                    searchResults = searchResults,
                    onClearSearch = onClearSearch,
                )
            } else {
                LazyColumn(
                    state = detailListState,
                    modifier = Modifier
                        .fillMaxSize()
                        .fastScrollbar(detailListState),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = selectedCategoryId) {
                        SettingsCategoryContent(selectedCategoryId)
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsCategoryContent(categoryId: String) {
    when (categoryId) {
        "appearance" -> AppearanceContainer()
        "file_list" -> FileListContainer()
        "file_operation" -> FileOperationContainer()
        "behavior" -> BehaviorContainer()
        "viewers_media" -> ViewersMediaContainer()
        "plugins_engines" -> PluginsEnginesContainer()
        "shizuku" -> ShizukuContainer()
        "recent_files" -> RecentFilesContainer()
        "text_editor" -> TextEditorContainer()
        "terminal" -> TerminalContainer()
        "app_info" -> AppInfoContainer()
        "about" -> AboutContainer()
        else -> AppearanceContainer()
    }
}
