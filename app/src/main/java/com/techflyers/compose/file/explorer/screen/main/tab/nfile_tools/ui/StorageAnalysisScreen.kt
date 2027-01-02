package com.techflyers.compose.file.explorer.screen.main.tab.nfile_tools.ui

import android.content.ContentResolver
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.InsertDriveFile
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.toFormattedSize
import com.techflyers.compose.file.explorer.common.ui.ExpressiveBackButton
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.StorageDevice
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.VirtualFileHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.provider.StorageProvider
import com.techflyers.compose.file.explorer.screen.main.tab.nfile_tools.StorageAnalysisTab
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

data class StorageCategoryItem(
    val id: String,
    val title: String,
    val size: Long,
    val count: Int,
    val icon: ImageVector,
    val onClick: (() -> Unit)? = null
)

data class FolderSizeEntry(
    val file: File,
    val name: String,
    val size: Long,
    val isDirectory: Boolean,
    val itemCount: Int
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StorageAnalysisScreen(tab: StorageAnalysisTab) {
    val context = LocalContext.current
    val manager = globalClass.mainActivityManager
    val scope = rememberCoroutineScope()

    var storageDevices by remember { mutableStateOf<List<StorageDevice>>(emptyList()) }
    var selectedDeviceIndex by remember { mutableIntStateOf(0) }
    var selectedViewTab by remember { mutableIntStateOf(0) } // 0: Categories, 1: Folder Breakdown

    // Category breakdown state
    var isAnalyzingCategories by remember { mutableStateOf(true) }
    var categories by remember { mutableStateOf<List<StorageCategoryItem>>(emptyList()) }

    // Folder breakdown state
    var currentFolder by remember { mutableStateOf(Environment.getExternalStorageDirectory()) }
    var folderHistory by remember { mutableStateOf<List<File>>(emptyList()) }
    var folderEntries by remember { mutableStateOf<List<FolderSizeEntry>>(emptyList()) }
    var isAnalyzingFolders by remember { mutableStateOf(false) }
    val folderSizeCache = remember { mutableMapOf<String, Long>() }

    // Load storage devices (local and OS-mounted removable volumes)
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val devices = StorageProvider.getStorageDevices(context)
                .filter { it.contentHolder is LocalFileHolder && it.pendingUsbDeviceKey == null }
            storageDevices = devices
        }
    }

    val activeDevice = storageDevices.getOrNull(selectedDeviceIndex)
        ?: StorageProvider.getPrimaryInternalStorage(context)
    val deviceRootFile = (activeDevice.contentHolder as? LocalFileHolder)?.file
        ?: Environment.getExternalStorageDirectory()

    // Function to calculate categories via MediaStore
    val refreshCategories: () -> Unit = {
        isAnalyzingCategories = true
        scope.launch {
            val result = withContext(Dispatchers.IO) {
                calculateStorageCategories(context, activeDevice)
            }
            categories = result
            isAnalyzingCategories = false
        }
    }

    // Function to calculate folder entries
    val refreshFolderBreakdown: (File) -> Unit = { folder ->
        isAnalyzingFolders = true
        scope.launch {
            val entries = withContext(Dispatchers.IO) {
                calculateFolderSizes(folder, folderSizeCache)
            }
            folderEntries = entries
            isAnalyzingFolders = false
        }
    }

    // Trigger categories scan on device change
    LaunchedEffect(activeDevice) {
        refreshCategories()
        currentFolder = deviceRootFile
        folderHistory = emptyList()
        refreshFolderBreakdown(deviceRootFile)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Storage Overview Card
        StorageOverviewCard(
            device = activeDevice,
            categories = categories,
            devices = storageDevices,
            selectedDeviceIndex = selectedDeviceIndex,
            onSelectDevice = { selectedDeviceIndex = it }
        )

        // Connected ButtonGroup Selector: Categories vs Folder Breakdown
        val toggleColors = ToggleButtonDefaults.colors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToggleButton(
                checked = selectedViewTab == 0,
                onCheckedChange = { if (it) selectedViewTab = 0 },
                shapes = ButtonGroupDefaults.connectedLeadingButtonShapes(),
                colors = toggleColors,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
            ) {
                Icon(Icons.Rounded.PieChart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.storage_breakdown),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            ToggleButton(
                checked = selectedViewTab == 1,
                onCheckedChange = { if (it) selectedViewTab = 1 },
                shapes = ButtonGroupDefaults.connectedTrailingButtonShapes(),
                colors = toggleColors,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 44.dp)
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.folder_analysis),
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (selectedViewTab == 0) {
            // Category Breakdown List
            if (isAnalyzingCategories) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        LoadingIndicator(modifier = Modifier.size(56.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = stringResource(R.string.calculating),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                ) {
                    itemsIndexed(categories) { index, category ->
                        CategoryCard(
                            category = category,
                            totalUsed = activeDevice.usedSize,
                            index = index,
                            count = categories.size
                        )
                    }
                }
            }
        } else {
            // Folder Breakdown Explorer
            Column(modifier = Modifier.fillMaxSize()) {
                // Navigation Bar / Breadcrumb
                FolderNavigationBar(
                    currentFolder = currentFolder,
                    rootFolder = deviceRootFile,
                    canGoBack = folderHistory.isNotEmpty(),
                    onGoBack = {
                        if (folderHistory.isNotEmpty()) {
                            val previous = folderHistory.last()
                            folderHistory = folderHistory.dropLast(1)
                            currentFolder = previous
                            refreshFolderBreakdown(previous)
                        }
                    },
                    onOpenInFiles = {
                        manager.addTabAndSelect(FilesTab(LocalFileHolder(currentFolder)))
                    }
                )

                if (isAnalyzingFolders) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            LoadingIndicator(modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = stringResource(R.string.calculating),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (folderEntries.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(R.string.no_subfolders_found),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    val maxEntrySize = folderEntries.firstOrNull()?.size?.coerceAtLeast(1L) ?: 1L
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                    ) {
                        itemsIndexed(folderEntries) { index, entry ->
                            FolderSizeRow(
                                entry = entry,
                                maxEntrySize = maxEntrySize,
                                index = index,
                                count = folderEntries.size,
                                onClick = {
                                    if (entry.isDirectory) {
                                        folderHistory = folderHistory + currentFolder
                                        currentFolder = entry.file
                                        refreshFolderBreakdown(entry.file)
                                    } else {
                                        manager.addTabAndSelect(FilesTab(LocalFileHolder(entry.file)))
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
private fun StorageOverviewCard(
    device: StorageDevice,
    categories: List<StorageCategoryItem>,
    devices: List<StorageDevice>,
    selectedDeviceIndex: Int,
    onSelectDevice: (Int) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Header: Device name & selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Storage,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = device.title,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (devices.size > 1) {
                    var expanded by remember { mutableStateOf(false) }
                    Box {
                        TextButton(onClick = { expanded = true }) {
                            Text(stringResource(R.string.storage_device))
                            Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                        }
                        DropdownMenuPopup(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuGroup(
                                shapes = MenuDefaults.groupShape(0, 1)
                            ) {
                                devices.forEachIndexed { index, d ->
                                    SelectableDropdownMenuItem(
                                        selected = index == selectedDeviceIndex,
                                        shapes = MenuDefaults.itemShape(index, devices.size),
                                        text = { Text(d.title) },
                                        leadingIcon = if (index == selectedDeviceIndex) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                        } else null,
                                        onClick = {
                                            onSelectDevice(index)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Capacity summary: "64 GB of 128 GB used" + "64 GB free"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = stringResource(
                            R.string.used_of_total,
                            device.usedSize.toFormattedSize(),
                            device.totalSize.toFormattedSize()
                        ),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFeatureSettings = "tnum"
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = stringResource(R.string.free_storage, (device.totalSize - device.usedSize).coerceAtLeast(0L).toFormattedSize()),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Proportional Multi-colored Segmented Bar
            val totalSize = device.totalSize.coerceAtLeast(1L)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(14.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            ) {
                if (categories.isNotEmpty()) {
                    for (cat in categories) {
                        val weight = (cat.size.toFloat() / totalSize.toFloat()).coerceAtLeast(0f)
                        if (weight > 0.005f) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .weight(weight)
                                    .background(harmonizedCategoryColor(cat.id))
                            )
                        }
                    }
                    val freeWeight = ((device.totalSize - device.usedSize).toFloat() / totalSize.toFloat()).coerceAtLeast(0f)
                    if (freeWeight > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(freeWeight)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                } else {
                    val usedFraction = (device.usedSize.toFloat() / totalSize.toFloat()).coerceIn(0f, 1f)
                    if (usedFraction > 0f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(usedFraction)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                    if (usedFraction < 1f) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .weight(1f - usedFraction)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCard(
    category: StorageCategoryItem,
    totalUsed: Long,
    index: Int,
    count: Int
) {
    val pct = if (totalUsed > 0L) {
        ((category.size.toDouble() / totalUsed.toDouble()) * 100).toInt()
    } else 0
    val cardShape = segmentedCardShape(index, count)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clipSegmented(cardShape)
            .clickable {
                category.onClick?.invoke()
            },
        shape = cardShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon with theme-harmonized tonal background
            val catColor = harmonizedCategoryColor(category.id)
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(catColor.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = catColor,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${category.count} files • $pct%",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = category.size.toFormattedSize(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFeatureSettings = "tnum"
                ),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (category.onClick != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun FolderNavigationBar(
    currentFolder: File,
    rootFolder: File,
    canGoBack: Boolean,
    onGoBack: () -> Unit,
    onOpenInFiles: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (canGoBack) {
            ExpressiveBackButton(
                onClick = onGoBack,
                contentDescription = "Back"
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Folder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(8.dp).size(24.dp)
            )
        }

        Text(
            text = if (currentFolder == rootFolder) "Root: ${currentFolder.name.ifEmpty { "Storage" }}" else currentFolder.name,
            style = MaterialTheme.typography.titleMediumEmphasized,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        FilledTonalIconButton(
            onClick = onOpenInFiles,
            shapes = IconButtonDefaults.shapes()
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = stringResource(R.string.explore_in_files),
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

@Composable
private fun FolderSizeRow(
    entry: FolderSizeEntry,
    maxEntrySize: Long,
    index: Int,
    count: Int,
    onClick: () -> Unit
) {
    val relativeFraction = (entry.size.toFloat() / maxEntrySize.toFloat()).coerceIn(0f, 1f)
    val rowShape = segmentedCardShape(index, count)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clipSegmented(rowShape)
            .clickable { onClick() },
        shape = rowShape,
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (entry.isDirectory) Icons.Rounded.Folder else Icons.AutoMirrored.Rounded.InsertDriveFile,
                    contentDescription = null,
                    tint = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = entry.size.toFormattedSize(),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Percentage bar
            LinearProgressIndicator(
                progress = { relativeFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (entry.isDirectory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
            )
        }
    }
}

/**
 * Resolves a theme-harmonized tonal color for a storage category: softer ~80-tone pastels on dark
 * surfaces and deeper ~35-tone hues on light surfaces, subtly harmonized toward [MaterialTheme.colorScheme.primary].
 */
@Composable
private fun harmonizedCategoryColor(categoryId: String): Color {
    val scheme = MaterialTheme.colorScheme
    val isDark = scheme.surface.luminance() < 0.5f
    val base = when (categoryId) {
        "images" -> if (isDark) Color(0xFF9AD89B) else Color(0xFF2E6B32)
        "videos" -> if (isDark) Color(0xFFFFB978) else Color(0xFF934E00)
        "audio" -> if (isDark) Color(0xFFFFB0C8) else Color(0xFF9A2F58)
        "documents" -> if (isDark) Color(0xFF9FC9FF) else Color(0xFF1A5DA8)
        "apks" -> if (isDark) Color(0xFF7FD6DF) else Color(0xFF006874)
        "archives" -> if (isDark) Color(0xFFD8B8FF) else Color(0xFF6B3AA3)
        "other" -> if (isDark) Color(0xFFE7CA74) else Color(0xFF785A00)
        else -> if (isDark) Color(0xFFB4C5CE) else Color(0xFF455A64)
    }
    return lerp(base, scheme.primary, 0.12f)
}

/**
 * Queries MediaStore to aggregate files by category.
 */
private fun calculateStorageCategories(
    context: Context,
    device: StorageDevice
): List<StorageCategoryItem> {
    val manager = globalClass.mainActivityManager
    var imagesSize = 0L; var imagesCount = 0
    var videosSize = 0L; var videosCount = 0
    var audioSize = 0L; var audioCount = 0
    var docsSize = 0L; var docsCount = 0
    var apksSize = 0L; var apksCount = 0
    var archivesSize = 0L; var archivesCount = 0
    var otherSize = 0L; var otherCount = 0

    val docExtensions = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "epub", "rtf", "odt")
    val archiveExtensions = setOf("zip", "rar", "7z", "tar", "gz", "tgz", "bz2")

    try {
        val uri: Uri = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.MIME_TYPE,
            MediaStore.Files.FileColumns.DATA
        )

        val cursor: Cursor? = context.contentResolver.query(
            uri,
            projection,
            "${MediaStore.Files.FileColumns.SIZE} > 0",
            null,
            null
        )

        cursor?.use { c ->
            val sizeCol = c.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
            val mimeCol = c.getColumnIndex(MediaStore.Files.FileColumns.MIME_TYPE)
            val dataCol = c.getColumnIndex(MediaStore.Files.FileColumns.DATA)

            while (c.moveToNext()) {
                val size = if (sizeCol >= 0) c.getLong(sizeCol) else 0L
                val mime = if (mimeCol >= 0) c.getString(mimeCol)?.lowercase() ?: "" else ""
                val path = if (dataCol >= 0) c.getString(dataCol) ?: "" else ""
                val ext = File(path).extension.lowercase()

                when {
                    mime.startsWith("image/") -> {
                        imagesSize += size
                        imagesCount++
                    }
                    mime.startsWith("video/") -> {
                        videosSize += size
                        videosCount++
                    }
                    mime.startsWith("audio/") -> {
                        audioSize += size
                        audioCount++
                    }
                    mime == "application/vnd.android.package-archive" || ext in setOf("apk", "xapk", "apks") -> {
                        apksSize += size
                        apksCount++
                    }
                    ext in docExtensions || mime.startsWith("text/") || mime.contains("pdf") || mime.contains("document") -> {
                        docsSize += size
                        docsCount++
                    }
                    ext in archiveExtensions || mime.contains("zip") || mime.contains("tar") || mime.contains("compressed") -> {
                        archivesSize += size
                        archivesCount++
                    }
                    else -> {
                        otherSize += size
                        otherCount++
                    }
                }
            }
        }
    } catch (_: Exception) {}

    val catalogedSum = imagesSize + videosSize + audioSize + docsSize + apksSize + archivesSize + otherSize
    val systemSize = max(0L, device.usedSize - catalogedSum)

    return listOf(
        StorageCategoryItem(
            id = "images",
            title = context.getString(R.string.images),
            size = imagesSize,
            count = imagesCount,
            icon = Icons.Rounded.Image,
            onClick = { manager.addTabAndSelect(FilesTab(VirtualFileHolder(VirtualFileHolder.IMAGE))) }
        ),
        StorageCategoryItem(
            id = "videos",
            title = context.getString(R.string.videos),
            size = videosSize,
            count = videosCount,
            icon = Icons.Rounded.VideoFile,
            onClick = { manager.addTabAndSelect(FilesTab(VirtualFileHolder(VirtualFileHolder.VIDEO))) }
        ),
        StorageCategoryItem(
            id = "audio",
            title = context.getString(R.string.audios),
            size = audioSize,
            count = audioCount,
            icon = Icons.Rounded.AudioFile,
            onClick = { manager.addTabAndSelect(FilesTab(VirtualFileHolder(VirtualFileHolder.AUDIO))) }
        ),
        StorageCategoryItem(
            id = "documents",
            title = context.getString(R.string.documents),
            size = docsSize,
            count = docsCount,
            icon = Icons.Rounded.Description,
            onClick = { manager.addTabAndSelect(FilesTab(VirtualFileHolder(VirtualFileHolder.DOCUMENT))) }
        ),
        StorageCategoryItem(
            id = "apks",
            title = context.getString(R.string.apks_and_apps),
            size = apksSize,
            count = apksCount,
            icon = Icons.Rounded.Android,
            onClick = null
        ),
        StorageCategoryItem(
            id = "archives",
            title = context.getString(R.string.archives),
            size = archivesSize,
            count = archivesCount,
            icon = Icons.Rounded.Archive,
            onClick = { manager.addTabAndSelect(FilesTab(VirtualFileHolder(VirtualFileHolder.ARCHIVE))) }
        ),
        StorageCategoryItem(
            id = "other",
            title = context.getString(R.string.other_files),
            size = otherSize,
            count = otherCount,
            icon = Icons.Rounded.FolderZip,
            onClick = null
        ),
        StorageCategoryItem(
            id = "system",
            title = context.getString(R.string.system_and_apps),
            size = systemSize,
            count = 1,
            icon = Icons.Rounded.Dns,
            onClick = null
        )
    )
}

/**
 * Calculates sizes of direct children of [folder].
 */
private fun calculateFolderSizes(
    folder: File,
    cache: MutableMap<String, Long>
): List<FolderSizeEntry> {
    if (!folder.exists() || !folder.canRead()) return emptyList()

    val children = folder.listFiles() ?: return emptyList()
    val entries = mutableListOf<FolderSizeEntry>()

    for (child in children) {
        if (child.isDirectory) {
            val cachedSize = cache[child.absolutePath]
            val totalSize = if (cachedSize != null) {
                cachedSize
            } else {
                var sum = 0L
                try {
                    child.walkTopDown()
                        .maxDepth(12)
                        .onFail { _, _ -> }
                        .forEach { f ->
                            if (f.isFile) sum += f.length()
                        }
                } catch (_: Exception) {}
                cache[child.absolutePath] = sum
                sum
            }
            val subCount = child.list()?.size ?: 0
            entries.add(FolderSizeEntry(child, child.name, totalSize, true, subCount))
        } else {
            entries.add(FolderSizeEntry(child, child.name, child.length(), false, 0))
        }
    }

    return entries.sortedByDescending { it.size }
}
