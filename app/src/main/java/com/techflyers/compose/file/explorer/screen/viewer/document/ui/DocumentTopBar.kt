package com.techflyers.compose.file.explorer.screen.viewer.document.ui

import com.techflyers.compose.file.explorer.R
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenu
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.CheckBoxOutlineBlank
import androidx.compose.material.icons.rounded.Compress
import androidx.compose.material.icons.rounded.Draw
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DocumentTopBar(
    title: String,
    pageCount: Int,
    currentPage: Int,
    renderedByLibreOffice: Boolean,
    isBookmarked: Boolean,
    visible: Boolean,
    hasUnsavedChanges: Boolean = false,
    isHorizontalScrollLocked: Boolean = false,
    isVerticalScrollLocked: Boolean = false,
    isZoomLocked: Boolean = false,
    onToggleHorizontalScrollLock: (() -> Unit)? = null,
    onToggleVerticalScrollLock: (() -> Unit)? = null,
    onToggleZoomLock: (() -> Unit)? = null,
    onBack: () -> Unit,
    onSearchClick: () -> Unit,
    onBookmarkToggle: () -> Unit,
    onAskAiClick: () -> Unit,
    onOpenWithClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: (() -> Unit)? = null,
    onAnnotateClick: (() -> Unit)? = null,
    onSignClick: (() -> Unit)? = null,
    onAddImageClick: (() -> Unit)? = null,
    onCompressClick: (() -> Unit)? = null,
    onConvertToImagesClick: (() -> Unit)? = null,
    onExportMarkdownClick: (() -> Unit)? = null,
    onOrganizePagesClick: (() -> Unit)? = null,
    onWatermarkClick: (() -> Unit)? = null,
    onPageNumbersClick: (() -> Unit)? = null,
    onSplitClick: (() -> Unit)? = null,
    onProtectClick: (() -> Unit)? = null,
    onContentsClick: (() -> Unit)? = null,
    onInfoClick: () -> Unit,
    onPrintClick: () -> Unit,
    onMenuVisibilityChange: ((Boolean) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { -it },
        exit = fadeOut() + slideOutVertically { -it },
        modifier = modifier
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.94f),
            tonalElevation = 6.dp,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Back Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Title Pill
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.8f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Description,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (pageCount > 0) {
                                    Text(
                                        text = "Page ${currentPage + 1} of $pageCount",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (renderedByLibreOffice) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = "LibreOffice",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                                if (isHorizontalScrollLocked || isVerticalScrollLocked || isZoomLocked) {
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            val lockText = buildList {
                                                if (isHorizontalScrollLocked) add("H")
                                                if (isVerticalScrollLocked) add("V")
                                                if (isZoomLocked) add("Z")
                                            }.joinToString("+")
                                            Text(
                                                text = lockText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Search Action
                IconButton(
                    onClick = onSearchClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Share Action
                IconButton(
                    onClick = onShareClick,
                    modifier = Modifier.size(38.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Save button (shown directly when unsaved changes exist)
                if (hasUnsavedChanges && onSaveClick != null) {
                    IconButton(
                        onClick = onSaveClick,
                        modifier = Modifier
                            .size(38.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Save,
                            contentDescription = "Save",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // More Menu
                Box {
                    IconButton(
                        onClick = {
                            showMenu = true
                            onMenuVisibilityChange?.invoke(true)
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = "More",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    SegmentedDropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = {
                            showMenu = false
                            onMenuVisibilityChange?.invoke(false)
                        }
                    ) {
                        val dismissMenu = {
                            showMenu = false
                            onMenuVisibilityChange?.invoke(false)
                        }
                        val docActions = listOfNotNull<@Composable (Int, Int) -> Unit>(
                            onSaveClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Save Document") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Save, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onCompressClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Compress PDF") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Compress, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onConvertToImagesClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Convert to Images") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Image, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onExportMarkdownClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text(stringResource(R.string.export_to_markdown)) },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Description, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onOrganizePagesClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Organize Pages") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.ViewCarousel, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onWatermarkClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Watermark PDF") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Draw, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onPageNumbersClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Add Page Numbers") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Pin, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onSplitClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Split / Extract Pages") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.ContentCut, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onProtectClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Protect with Password") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Lock, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onAnnotateClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Annotate (Draw)") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Draw, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onSignClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Sign Document") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                            onAddImageClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Add Image / Stamp") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Image, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                        )
                        val lockActions = listOfNotNull<@Composable (Int, Int) -> Unit>(
                            onToggleHorizontalScrollLock?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Lock Horizontal Scrolling") },
                                    index = i, count = c,
                                    selected = isHorizontalScrollLocked,
                                    leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null) },
                                    onClick = { cb() }
                                )
                            } },
                            onToggleVerticalScrollLock?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Lock Vertical Scrolling") },
                                    index = i, count = c,
                                    selected = isVerticalScrollLocked,
                                    leadingIcon = { Icon(Icons.Rounded.SwapVert, null) },
                                    onClick = { cb() }
                                )
                            } },
                            onToggleZoomLock?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Lock Zoom") },
                                    index = i, count = c,
                                    selected = isZoomLocked,
                                    leadingIcon = { Icon(Icons.Rounded.ZoomOutMap, null) },
                                    onClick = { cb() }
                                )
                            } },
                        )
                        val extraActions = listOfNotNull<@Composable (Int, Int) -> Unit>(
                            { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Ask AI (ChatGPT, Grok…)") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, null) },
                                    onClick = { dismissMenu(); onAskAiClick() }
                                )
                            },
                            { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text(if (isBookmarked) "Remove Bookmark" else "Bookmark Page") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(if (isBookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, null) },
                                    onClick = { dismissMenu(); onBookmarkToggle() }
                                )
                            },
                            onContentsClick?.let { cb -> { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Contents & Bookmarks") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Bookmarks, null) },
                                    onClick = { dismissMenu(); cb() }
                                )
                            } },
                        )
                        val systemActions = listOf<@Composable (Int, Int) -> Unit>(
                            { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text(stringResource(R.string.open_with)) },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.OpenInNew, null) },
                                    onClick = { dismissMenu(); onOpenWithClick() }
                                )
                            },
                            { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Document Info") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Info, null) },
                                    onClick = { dismissMenu(); onInfoClick() }
                                )
                            },
                            { i, c ->
                                SegmentedDropdownMenuItem(
                                    text = { Text("Print") },
                                    index = i, count = c,
                                    leadingIcon = { Icon(Icons.Rounded.Print, null) },
                                    onClick = { dismissMenu(); onPrintClick() }
                                )
                            },
                        )
                        val groups = listOf(docActions, lockActions, extraActions, systemActions).filter { it.isNotEmpty() }
                        groups.forEachIndexed { groupIdx, group ->
                            if (groupIdx > 0) Spacer(modifier = Modifier.height(6.dp))
                            group.forEachIndexed { idx, render -> render(idx, group.size) }
                        }
                    }
                }
            }
        }
    }
}
