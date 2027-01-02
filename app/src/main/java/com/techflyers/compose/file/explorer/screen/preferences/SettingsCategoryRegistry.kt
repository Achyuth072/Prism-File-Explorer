package com.techflyers.compose.file.explorer.screen.preferences

import com.techflyers.compose.file.explorer.BuildConfig
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.SettingsBackupRestore
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.graphics.vector.ImageVector

data class SettingsCategory(
    val id: String,
    val title: String,
    val summary: String,
    val icon: ImageVector,
    val searchItems: List<String> = emptyList(),
)

data class SettingsSearchGroup(
    val category: SettingsCategory,
    val matchedItems: List<String>,
    val titleMatched: Boolean,
    val summaryMatched: Boolean = false,
)

/**
 * Single source of truth for Settings categories, display metadata, and pure search/grouping logic
 * shared across phone (two-level index → detail) and large-screen master–detail layouts.
 */
object SettingsCategoryRegistry {
    const val DEFAULT_CATEGORY_ID = "appearance"

    val categories: List<SettingsCategory> = buildCategories(
        allowRuntimeEngineDownload = BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD,
        isGithubDistribution = BuildConfig.DISTRIBUTION_FLAVOR == "github",
    )

    internal fun buildCategories(
        allowRuntimeEngineDownload: Boolean,
        isGithubDistribution: Boolean = true,
    ): List<SettingsCategory> = listOf(
        SettingsCategory(
            id = "appearance",
            title = "Appearance",
            summary = "Theme, dynamic color, language, toolbars, drawer & dates",
            icon = Icons.Rounded.Palette,
            searchItems = listOf(
                "Theme & Language",
                "Theme",
                "Dynamic color (Material You)",
                "Enable translucent blur",
                "Language",
                "Custom launcher app name",
                "Launcher app name",
                "Toolbars & Tabs",
                "Customize empty-area context menu",
                "Show directory path bar",
                "Multiline wrap in path bar",
                "Drawer & Home",
                "Hide Home tab search bar",
                "Disable tab bar (Single-row top bar)",
                "Tab bar '+' button position",
                "Show tabs in sidebar",
                "Show bookmarks in sidebar",
                "Show Settings in sidebar",
                "Show About in sidebar",
                "Always open sidebar at top",
                "Show Home pinned items as rows",
                "Compact storage devices in sidebar",
                "Dates & Formatting",
                "Date time format",
                "12-hour time format",
                "Hide main toolbar",
                "Auto-hide toolbars on scroll (Portrait)",
                "Auto-hide toolbars on scroll (Landscape)",
                "Move toolbar to bottom",
                "Move tabs to bottom",
                "Customize top toolbar",
                "Customize bottom toolbar",
                "Bottom toolbar",
                "Show bottom options bar labels",
                "Two-row selection ribbon",
                "Customize selection ribbon",
            ),
        ),
        SettingsCategory(
            id = "file_list",
            title = "File List",
            summary = "Sizes, hidden files, filters, badges & directory loading",
            icon = Icons.AutoMirrored.Rounded.FormatListBulleted,
            searchItems = listOf(
                "File list size",
                "Show hidden files",
                "Show folder's content count",
                "Show folder sizes in list",
                "Show \"..\" parent folder entry",
                "Show directory type filters",
                "Customize filters & extensions",
                "Position filter buttons at bottom",
                "Deep empty folder check",
                "Hide file extensions",
                "Use decimal file sizes (KB/MB/GB)",
                "Filename wrap lines",
                "Filename end characters",
                "Show source folder badges",
                "Show file list separator",
                "File size tint",
                "Scan folder sizes for size tint",
                "Deep scan for categories",
                "Stabilize directory loading",
                "Only refresh sort icon on navigation",
                "Disable auto-scroll on bottom selection",
                "Manually hidden items",
            ),
        ),
        SettingsCategory(
            id = "file_operation",
            title = "File Operations",
            summary = "Conflicts, Recycle Bin, temp files & folder encryption",
            icon = Icons.Rounded.FolderSpecial,
            searchItems = listOf(
                "Auto-rename on file conflict",
                "Auto sign merged APK bundle files",
                "Disable Recycle Bin",
                "Move to Recycle Bin",
                "Auto-empty Recycle Bin",
                "Recycle Bin retention period",
                "Empty Recycle Bin",
                "Clear temporary files",
                "Folder Security & Encryption",
                "Encrypt locked folders",
                "Automatic encryption for large folders (≥ 100 MB)",
                "Reset Folder Locks",
                "Reset Vault",
            ),
        ),
        SettingsCategory(
            id = "behavior",
            title = "Behavior",
            summary = "Gestures, tabs, navigation, search, OCR & privacy",
            icon = Icons.Rounded.Tune,
            searchItems = listOf(
                "Interaction & Gestures",
                "Haptic feedback",
                "Default apps",
                "Long click to show file's options menu",
                "Rename: do not focus extension field on Enter",
                "Range selection using long presses",
                "Drag & drop action",
                "Directory comparison hash algorithm",
                "Auto-start directory comparison",
                "Disable pull down to refresh",
                "Disable navigation gestures",
                "Gesture Sensitivity",
                "Middle Swipe Area Width",
                "Disable spring / bounce effect",
                "Tabs & Navigation",
                "Auto-open System Files for restricted folders",
                "After closing a tab",
                "Skip Home tab on Back",
                "Back navigation to close tabs",
                "Remember last session",
                "Confirm before exiting the app",
                "Search & OCR",
                "Position search bar at bottom",
                "Use OCR in In-Content & Semantic Search",
                "Disable Magika extension override",
                "Privacy & Network",
                "Hide root storage",
                "Disable key for offline web sharing",
                "Convertio API Key",
            ),
        ),
        SettingsCategory(
            id = "viewers_media",
            title = "Viewers & Media",
            summary = "Built-in viewers, decoders, brightness, autoplay & orientation",
            icon = Icons.Rounded.PlayCircle,
            searchItems = listOf(
                "Viewers & Documents",
                "Use built-in viewers",
                "Default Office Document Engine",
                "Image Viewer & Editor Engine",
                "ImageMagick folder thumbnails",
                "Video & Media",
                "Show Video Duration",
                "Auto-hide video controls",
                "Control system brightness",
                "Autoplay media queue",
                "Media Decoder Mode",
                "Orientation & Navigation",
                "Video player orientation",
                "Image viewer orientation",
                "Image viewer edge-tap navigation",
            ),
        ),
        SettingsCategory(
            id = "plugins_engines",
            title = "Plugins & Engines",
            summary = "Companion plugins, LibreOffice, LibVLC, LaTeX, 3D & ImageMagick",
            icon = Icons.Rounded.Extension,
            searchItems = buildList {
                add("Companion Plugins")
                add("Prism LaTeX Plugin")
                add("Prism ImageMagick Plugin")
                add("Prism LibVLC Plugin")
                add("Prism Office Plugin")
                if (allowRuntimeEngineDownload) {
                    add("On-Demand Engines")
                    add("LibreOffice Document Engine")
                    add("Reset LibreOffice Engine")
                } else {
                    add("Engines & Fallbacks")
                    add("LibreOffice Document Engine")
                }
                add("LibVLC Engine")
                add("LibVLC on HW Decoder Error")
                add("Filament 3D Engine (Bundled)")
                add("Tectonic LaTeX Engine")
                add("ImageMagick Engine")
                add("ImageMagick on Decode/Save Error")
            },
        ),
        SettingsCategory(
            id = "shizuku",
            title = "Privileged Access",
            summary = "Shizuku, Shevery & Root access for restricted folders",
            icon = Icons.Rounded.AdminPanelSettings,
            searchItems = listOf(
                "Privileged access status",
                "Shizuku",
                "Shevery",
                "Root",
                "Android/data",
                "Switch privileged access mode",
            ),
        ),
        SettingsCategory(
            id = "recent_files",
            title = "Recent Files",
            summary = "Limits, sidebar visibility, indexing & exclusions",
            icon = Icons.Rounded.History,
            searchItems = listOf(
                "Auto-tune performance & limits",
                "Recent files limit",
                "Show Recent files in sidebar",
                "Show Recent files under Categories",
                "Disable Recent files on Home tab",
                "Extensive recent files scan",
                "Recent files index",
                "Hide temporary and database files",
                "Excluded paths",
            ),
        ),
        SettingsCategory(
            id = "text_editor",
            title = "Text Editor",
            summary = "Theme, indentation, completion, line numbers & formatting",
            icon = Icons.Rounded.EditNote,
            searchItems = listOf(
                "Editor theme",
                "Recent files limit",
                "Always open read-only",
                "Pin Numbers line",
                "Auto symbol pair",
                "Auto indentation",
                "Magnifier",
                "Use ICU selection",
                "Delete empty lines",
                "Delete tabs",
                "Code completion",
                "Snippet suggestions",
                "Auto close HTML/XML tags",
                "Markdown list continuation",
                "Auto-detect code language",
                "Pretty print indent",
            ),
        ),
        SettingsCategory(
            id = "terminal",
            title = "Terminal",
            summary = "Termux integration, custom runners & shell settings",
            icon = Icons.Rounded.Terminal,
            searchItems = listOf(
                "Terminal application",
                "Termux integration",
                "Command execution permission",
                "Custom terminal package",
                "Command template",
                "Installation status",
                "Custom code runners",
                "Uninstall terminal",
            ),
        ),
        SettingsCategory(
            id = "app_info",
            title = "Backup & Restore",
            summary = "Export and import preferences and filter configurations",
            icon = Icons.Rounded.SettingsBackupRestore,
            searchItems = listOf(
                "Export preferences",
                "Import Preferences",
            ),
        ),
        SettingsCategory(
            id = "about",
            title = "About",
            summary = if (isGithubDistribution) {
                "Updates, changelog, FAQ, licenses & bug report"
            } else {
                "Changelog, FAQ, licenses & bug report"
            },
            icon = Icons.Rounded.Info,
            searchItems = buildList {
                if (isGithubDistribution) {
                    add("Check for Updates")
                }
                add("Changelog")
                add("FAQ")
                add("Open-Source Libraries")
                add("Privacy Policy")
                add("Source Code")
                add("Bug Report")
            },
        ),
    )

    val indexGroups: List<List<String>> = listOf(
        listOf("appearance", "file_list", "file_operation", "behavior"),
        listOf("viewers_media", "plugins_engines"),
        listOf("shizuku", "recent_files", "text_editor", "terminal"),
        listOf("app_info", "about"),
    )

    private val categoriesById: Map<String, SettingsCategory> = categories.associateBy { it.id }

    fun findById(id: String): SettingsCategory? = categoriesById[id]

    fun resolveCategoryId(id: String): String =
        if (categoriesById.containsKey(id)) id else DEFAULT_CATEGORY_ID

    fun search(
        query: String,
        source: List<SettingsCategory> = categories,
    ): List<SettingsSearchGroup> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            return source.map { category ->
                SettingsSearchGroup(
                    category = category,
                    matchedItems = emptyList(),
                    titleMatched = true,
                    summaryMatched = false,
                )
            }
        }
        return source.mapNotNull { category ->
            val titleMatched = category.title.contains(trimmed, ignoreCase = true)
            val summaryMatched = category.summary.contains(trimmed, ignoreCase = true)
            val matchedItems = category.searchItems.filter { it.contains(trimmed, ignoreCase = true) }
            if (titleMatched || summaryMatched || matchedItems.isNotEmpty()) {
                SettingsSearchGroup(
                    category = category,
                    matchedItems = matchedItems,
                    titleMatched = titleMatched,
                    summaryMatched = summaryMatched,
                )
            } else {
                null
            }
        }
    }
}
