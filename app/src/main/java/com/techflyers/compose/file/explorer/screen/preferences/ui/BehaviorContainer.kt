package com.techflyers.compose.file.explorer.screen.preferences.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FlipToBack
import androidx.compose.material.icons.rounded.Gesture
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.LowPriority
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.SelectAll
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SwipeVertical
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.MaterialTheme
import com.techflyers.compose.file.explorer.common.ui.ExpressiveSliderRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.screen.main.misc.GestureSensitivity
import com.techflyers.compose.file.explorer.screen.preferences.constant.DragDropAction

@Composable
fun BehaviorContainer() {
    val prefs = globalClass.preferencesManager

    val defaultOpeningMethodsList = remember(prefs.defaultOpeningMethods) {
        prefs.getDefaultOpeningMethodsList()
    }
    var showDefaultAppsDialog by remember { mutableStateOf(false) }

    if (showDefaultAppsDialog) {
        DefaultAppsDialog(
            show = true,
            onDismissRequest = { showDefaultAppsDialog = false }
        )
    }

    val searchQuery = LocalPreferenceSearchQuery.current.trim()
    val isSearching = searchQuery.isNotEmpty()
    val inheritedMatch = LocalContainerSearchMatch.current

    val interactionItemsMatch = matchesPreferenceQuery(
        searchQuery,
        stringResource(R.string.default_opening_methods),
        stringResource(R.string.show_files_options_menu_on_long_click),
        "Rename: do not focus extension field on Enter",
        "Range selection using long presses",
        stringResource(R.string.drag_and_drop_action),
        "Directory comparison hash algorithm",
        stringResource(R.string.auto_start_comparison),
        stringResource(R.string.disable_pull_down_to_refresh),
        "Disable navigation gestures",
        if (!prefs.disableNavigationGestures) "Gesture Sensitivity" else null,
        if (!prefs.disableNavigationGestures) "Middle Swipe Area Width" else null,
        "Disable spring / bounce effect",
        stringResource(R.string.haptic_feedback),
        "haptics",
        "vibration",
        "swipe",
        "bounce",
    )
    val interactionTitleMatches = matchesPreferenceQuery(searchQuery, "Interaction & Gestures")
    val showInteractionCard = !isSearching || inheritedMatch || interactionItemsMatch || interactionTitleMatches
    val expandInteractionCard = isSearching && !inheritedMatch && interactionTitleMatches && !interactionItemsMatch

    val tabsNavItemsMatch = matchesPreferenceQuery(
        searchQuery,
        stringResource(R.string.auto_open_system_files_restricted),
        "After closing a tab",
        stringResource(R.string.skip_home_when_tab_closed),
        stringResource(R.string.close_tab_on_back_nav),
        stringResource(R.string.remember_last_session),
        stringResource(R.string.confirm_before_exit),
        "back",
        "session",
    )
    val tabsNavTitleMatches = matchesPreferenceQuery(searchQuery, "Tabs & Navigation")
    val showTabsNavCard = !isSearching || inheritedMatch || tabsNavItemsMatch || tabsNavTitleMatches
    val expandTabsNavCard = isSearching && !inheritedMatch && tabsNavTitleMatches && !tabsNavItemsMatch

    val searchOcrItemsMatch = matchesPreferenceQuery(
        searchQuery,
        "Position search bar at bottom",
        "Use OCR in In-Content & Semantic Search",
        stringResource(R.string.disable_magika_ext_override),
        stringResource(R.string.disable_magika_ext_override_desc),
        "OCR",
        "Magika",
    )
    val searchOcrTitleMatches = matchesPreferenceQuery(searchQuery, "Search & OCR")
    val showSearchOcrCard = !isSearching || inheritedMatch || searchOcrItemsMatch || searchOcrTitleMatches
    val expandSearchOcrCard = isSearching && !inheritedMatch && searchOcrTitleMatches && !searchOcrItemsMatch

    val privacyItemsMatch = matchesPreferenceQuery(
        searchQuery,
        stringResource(R.string.hide_root_storage),
        stringResource(R.string.hide_root_storage_desc),
        "Disable key for offline web sharing",
        "Convertio API Key",
        "web sharing",
    )
    val privacyTitleMatches = matchesPreferenceQuery(searchQuery, "Privacy & Network")
    val showPrivacyNetworkCard = !isSearching || inheritedMatch || privacyItemsMatch || privacyTitleMatches
    val expandPrivacyNetworkCard = isSearching && !inheritedMatch && privacyTitleMatches && !privacyItemsMatch

    if (showInteractionCard) Container(
        sectionId = "behavior",
        title = "Interaction & Gestures",
        icon = Icons.Rounded.TouchApp,
        expandSearchMatch = expandInteractionCard,
    ) {
        PreferenceItem(
            label = stringResource(R.string.default_opening_methods),
            supportingText = if (defaultOpeningMethodsList.isNotEmpty()) {
                stringResource(R.string.default_opening_methods_count, defaultOpeningMethodsList.size)
            } else {
                stringResource(R.string.no_default_opening_methods)
            },
            icon = Icons.AutoMirrored.Rounded.OpenInNew,
            onClick = { showDefaultAppsDialog = true }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.show_files_options_menu_on_long_click),
            supportingText = "Open the file actions menu when long-pressing an already-selected item",
            icon = Icons.Rounded.TouchApp,
            switchState = prefs.showFileOptionMenuOnLongClick,
            onSwitchChange = { prefs.showFileOptionMenuOnLongClick = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Rename: do not focus extension field on Enter",
            supportingText = "When renaming a file, pressing Enter in the filename field confirms rename instead of moving focus to the extension field",
            icon = Icons.Rounded.Gesture,
            switchState = prefs.disableEnterFocusExtension,
            onSwitchChange = { prefs.disableEnterFocusExtension = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Range selection using long presses",
            supportingText = "Long-press one item and then long-press another item to select all items between them",
            icon = Icons.Rounded.SelectAll,
            switchState = prefs.twoTapLongPressRangeSelection,
            onSwitchChange = { prefs.twoTapLongPressRangeSelection = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.drag_and_drop_action),
            supportingText = when (prefs.dragDropAction) {
                DragDropAction.ALWAYS_MOVE.ordinal -> stringResource(R.string.drag_drop_move)
                DragDropAction.ALWAYS_COPY.ordinal -> stringResource(R.string.drag_drop_copy)
                else -> stringResource(R.string.drag_drop_ask)
            },
            icon = Icons.Rounded.LowPriority,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = globalClass.getString(R.string.drag_and_drop_action),
                    description = globalClass.getString(R.string.drag_and_drop_action_desc),
                    choices = listOf(
                        globalClass.getString(R.string.drag_drop_ask),
                        globalClass.getString(R.string.drag_drop_copy),
                        globalClass.getString(R.string.drag_drop_move)
                    ),
                    selectedChoice = prefs.dragDropAction,
                    onSelect = { prefs.dragDropAction = it }
                )
            }
        )

        PreferenceDivider()

        val hashChoices = listOf(
            "xxHash3 (Fast non-cryptographic comparison)",
            "SHA-256 (Cryptographic integrity verification)",
            "MD5 (Legacy compatibility checksum)"
        )
        val hashKeys = listOf("xxHash3", "SHA-256", "MD5")
        val currentHashIdx = hashKeys.indexOf(prefs.comparisonHashAlgorithm).takeIf { it >= 0 } ?: 0

        PreferenceItem(
            label = "Directory comparison hash algorithm",
            supportingText = hashChoices[currentHashIdx],
            icon = Icons.AutoMirrored.Rounded.CompareArrows,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Directory Comparison Hash Algorithm",
                    description = "xxHash3 is recommended for fast routine comparisons. SHA-256 is always available on demand for cryptographic integrity checks.",
                    choices = hashChoices,
                    selectedChoice = currentHashIdx,
                    onSelect = { idx ->
                        prefs.comparisonHashAlgorithm = hashKeys.getOrElse(idx) { "xxHash3" }
                    }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.auto_start_comparison),
            supportingText = stringResource(R.string.auto_start_comparison_desc),
            icon = Icons.Rounded.PlayArrow,
            switchState = prefs.autoStartComparison,
            onSwitchChange = { prefs.autoStartComparison = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.disable_pull_down_to_refresh),
            supportingText = "Disable the pull-down gesture that reloads the current directory",
            icon = Icons.Rounded.Refresh,
            switchState = prefs.disablePullDownToRefresh,
            onSwitchChange = { prefs.disablePullDownToRefresh = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Disable navigation gestures",
            supportingText = "Turn off swipe shortcuts in the file list and tab bar",
            icon = Icons.Rounded.Gesture,
            switchState = prefs.disableNavigationGestures,
            onSwitchChange = { prefs.disableNavigationGestures = it }
        )

        val containerMatched = LocalContainerSearchMatch.current
        if (!prefs.disableNavigationGestures &&
            (searchQuery.isEmpty() || containerMatched || matchesPreferenceQuery(searchQuery, "Gesture Sensitivity", "gesture", "sensitivity", "swipe", "tabs", "new tab"))
        ) {
            PreferenceDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .preferenceRowSurface()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                ExpressiveSliderRow(
                    label = "Gesture Sensitivity",
                    value = prefs.gestureSensitivityPercent.toFloat(),
                    onValueChange = {
                        prefs.gestureSensitivityPercent = GestureSensitivity.roundPercent(it)
                    },
                    valueRange = GestureSensitivity.MIN_PERCENT.toFloat()..
                        GestureSensitivity.MAX_PERCENT.toFloat(),
                    valueLabel = "${prefs.gestureSensitivityPercent}%",
                    supportingText = "Lower values require longer, more deliberate swipes for switching tabs, opening new tabs, drawer edge swipe, categories, and closing tabs",
                    stepSize = 5f,
                    showSteppers = true
                )
            }
        }

        if (!prefs.disableNavigationGestures &&
            (searchQuery.isEmpty() || containerMatched || matchesPreferenceQuery(searchQuery, "Middle Swipe Area Width", "swipe", "sub-categories"))
        ) {
            PreferenceDivider()

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .preferenceRowSurface()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                ExpressiveSliderRow(
                    label = "Middle Swipe Area Width",
                    value = prefs.middleSwipeZoneWidthPercent.toFloat(),
                    onValueChange = { prefs.middleSwipeZoneWidthPercent = it.toInt().coerceIn(20, 70) },
                    valueRange = 20f..70f,
                    valueLabel = "${prefs.middleSwipeZoneWidthPercent}%",
                    supportingText = "Center zone swipes between sub-categories; left and right zones swipe between main tabs",
                    stepSize = 5f,
                    showSteppers = true
                )
            }
        }

        PreferenceDivider()

        PreferenceItem(
            label = "Disable spring / bounce effect",
            supportingText = "Disable elastic bounce in lists and pull-to-refresh, and reduce bounce in controls and transitions",
            icon = Icons.Rounded.SwipeVertical,
            switchState = prefs.disableSpringEffect,
            onSwitchChange = { prefs.disableSpringEffect = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.haptic_feedback),
            supportingText = stringResource(R.string.haptic_feedback_desc),
            icon = Icons.Rounded.Vibration,
            switchState = prefs.hapticFeedbackEnabled,
            onSwitchChange = { prefs.hapticFeedbackEnabled = it }
        )
    }

    if (showTabsNavCard) Container(
        sectionId = "behavior",
        title = "Tabs & Navigation",
        icon = Icons.Rounded.FlipToBack,
        expandSearchMatch = expandTabsNavCard,
    ) {
        PreferenceItem(
            label = stringResource(R.string.auto_open_system_files_restricted),
            supportingText = stringResource(R.string.auto_open_system_files_restricted_desc),
            icon = Icons.AutoMirrored.Rounded.OpenInNew,
            switchState = prefs.autoOpenSystemFilesForRestrictedFolders,
            onSwitchChange = { prefs.autoOpenSystemFilesForRestrictedFolders = it }
        )

        PreferenceDivider()

        val tabCloseTargetChoices = listOf(
            "Switch to left-adjacent tab",
            "Switch to most recently used tab",
            "Return to Home tab"
        )
        PreferenceItem(
            label = "After closing a tab",
            supportingText = tabCloseTargetChoices.getOrElse(prefs.tabCloseTarget) { tabCloseTargetChoices[0] },
            icon = Icons.Rounded.FlipToBack,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "After closing a tab",
                    description = "Choose which tab becomes active when you close the currently open tab",
                    choices = tabCloseTargetChoices,
                    selectedChoice = prefs.tabCloseTarget.coerceIn(0, tabCloseTargetChoices.lastIndex),
                    onSelect = { prefs.tabCloseTarget = it }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.skip_home_when_tab_closed),
            supportingText = "When you press Back at the start of a tab's history, don't replace the tab with a Home tab. Back then closes the tab (if \"Back navigation to close tabs\" is on) or leaves the app. The tab close button is not affected.",
            icon = Icons.Rounded.Home,
            switchState = prefs.skipHomeWhenTabClosed,
            onSwitchChange = { prefs.skipHomeWhenTabClosed = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.close_tab_on_back_nav),
            supportingText = "Close the current tab when pressing Back at the root of its navigation history",
            icon = Icons.Rounded.FlipToBack,
            switchState = prefs.closeTabOnBackPress,
            onSwitchChange = { prefs.closeTabOnBackPress = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.remember_last_session),
            supportingText = stringResource(R.string.remember_last_session_desc),
            icon = Icons.Rounded.Restore,
            switchState = prefs.rememberLastSession,
            onSwitchChange = { prefs.rememberLastSession = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.confirm_before_exit),
            supportingText = "Prompt for confirmation before closing Prism when pressing Back on the final tab",
            icon = Icons.Rounded.Warning,
            switchState = prefs.confirmBeforeAppClose,
            onSwitchChange = { prefs.confirmBeforeAppClose = it }
        )
    }

    if (showSearchOcrCard) Container(
        sectionId = "behavior",
        title = "Search & OCR",
        icon = Icons.Rounded.ImageSearch,
        expandSearchMatch = expandSearchOcrCard,
    ) {
        PreferenceItem(
            label = "Position search bar at bottom",
            supportingText = "Display the search input bar at the bottom of the Search screen for easier one-handed reach",
            icon = Icons.Rounded.FindReplace,
            switchState = prefs.searchAtBottom,
            onSwitchChange = { prefs.searchAtBottom = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Use OCR in In-Content & Semantic Search",
            supportingText = "Extract text from images and scanned PDFs during In-Content and Semantic Search. Results are cached, but the first scan can be slow on folders with many images or PDFs.",
            icon = Icons.Rounded.ImageSearch,
            switchState = prefs.ocrInContentSearch,
            onSwitchChange = { prefs.ocrInContentSearch = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.disable_magika_ext_override),
            supportingText = stringResource(R.string.disable_magika_ext_override_desc),
            icon = Icons.Rounded.FindReplace,
            switchState = prefs.disableMagikaExtOverride,
            onSwitchChange = { prefs.disableMagikaExtOverride = it }
        )
    }

    if (showPrivacyNetworkCard) Container(
        sectionId = "behavior",
        title = "Privacy & Network",
        icon = Icons.Rounded.VpnKey,
        expandSearchMatch = expandPrivacyNetworkCard,
    ) {
        PreferenceItem(
            label = stringResource(R.string.hide_root_storage),
            supportingText = stringResource(R.string.hide_root_storage_desc),
            icon = Icons.Rounded.Storage,
            switchState = prefs.hideRootStorage,
            onSwitchChange = { prefs.hideRootStorage = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Disable key for offline web sharing",
            supportingText = "Allow Local Wi-Fi web sharing without requiring an access key in the URL",
            icon = Icons.Rounded.VpnKey,
            switchState = prefs.disableKeyForOfflineWebSharing,
            onSwitchChange = { prefs.disableKeyForOfflineWebSharing = it }
        )

        PreferenceDivider()

        val showApiKeyDialogState = remember { mutableStateOf(false) }

        PreferenceItem(
            label = "Convertio API Key",
            supportingText = if (prefs.convertioApiKey.isBlank()) "Configure API key for online document and PDF conversion" else "Key configured: " + "•".repeat(prefs.convertioApiKey.length.coerceAtMost(8)),
            icon = Icons.Rounded.VpnKey,
            onClick = { showApiKeyDialogState.value = true }
        )

        if (showApiKeyDialogState.value) {
            com.techflyers.compose.file.explorer.common.ConvertioApiKeyDialog(
                onDismiss = { showApiKeyDialogState.value = false },
                onConfirm = { key ->
                    prefs.convertioApiKey = key
                    showApiKeyDialogState.value = false
                }
            )
        }
    }
}
