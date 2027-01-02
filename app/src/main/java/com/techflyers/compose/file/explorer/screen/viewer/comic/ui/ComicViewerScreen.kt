package com.techflyers.compose.file.explorer.screen.viewer.comic.ui

import com.techflyers.compose.file.explorer.common.ui.ExpressiveSlider

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.FitScreen
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog.ExtendedMetadataSheet
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenu
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.screen.viewer.comic.ComicFitMode
import com.techflyers.compose.file.explorer.screen.viewer.comic.ComicReadingDirection
import com.techflyers.compose.file.explorer.screen.viewer.comic.ComicViewerInstance
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import me.saket.telephoto.zoomable.coil3.ZoomableAsyncImage

internal enum class ComicViewerScreenState {
    Loading,
    Error,
    Empty,
    Content,
}

internal fun resolveComicViewerScreenState(
    isLoading: Boolean,
    errorMessage: String?,
    pageCount: Int,
): ComicViewerScreenState = when {
    isLoading -> ComicViewerScreenState.Loading
    errorMessage != null -> ComicViewerScreenState.Error
    pageCount <= 0 -> ComicViewerScreenState.Empty
    else -> ComicViewerScreenState.Content
}

internal enum class ComicTapZone {
    Previous,
    ToggleControls,
    Next,
}

internal fun resolveComicTapZone(xRatio: Float): ComicTapZone = when {
    xRatio < 0.33f -> ComicTapZone.Previous
    xRatio > 0.67f -> ComicTapZone.Next
    else -> ComicTapZone.ToggleControls
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ComicViewerScreen(
    instance: ComicViewerInstance,
    onBackPress: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(instance.uri) {
        instance.load(context)
    }

    val screenState = resolveComicViewerScreenState(
        isLoading = instance.isLoading,
        errorMessage = instance.errorMessage,
        pageCount = instance.pageCount,
    )

    if (screenState == ComicViewerScreenState.Loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            ContainedLoadingIndicator()
        }
        return
    }

    if (screenState == ComicViewerScreenState.Error) {
        ComicViewerStatusPlaceholder(
            title = instance.errorMessage ?: "Unknown error",
            onBackPress = onBackPress,
        )
        return
    }

    if (screenState == ComicViewerScreenState.Empty) {
        ComicViewerStatusPlaceholder(
            icon = Icons.AutoMirrored.Rounded.MenuBook,
            title = stringResource(R.string.comic_no_pages_found),
            subtitle = stringResource(R.string.comic_no_pages_found_desc),
            onBackPress = onBackPress,
        )
        return
    }

    val pageCount = instance.pageCount

    val pagerState = rememberPagerState(
        initialPage = instance.currentPage.coerceIn(0, pageCount - 1),
        pageCount = { pageCount }
    )

    var showControls by remember { mutableStateOf(true) }
    var showFitMenu by remember { mutableStateOf(false) }
    var showBookmarksMenu by remember { mutableStateOf(false) }
    var showJumpDialog by remember { mutableStateOf(false) }
    var showThumbnailsSheet by remember { mutableStateOf(false) }
    var showMetadataSheet by remember { mutableStateOf(false) }

    // Sync pager position with instance state
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .distinctUntilChanged()
            .collect { page ->
                instance.currentPage = page
            }
    }

    val isRtl = instance.readingDirection == ComicReadingDirection.RTL
    var containerWidthPx by remember { mutableIntStateOf(0) }

    fun handleViewerTap(offset: Offset) {
        val xRatio = if (containerWidthPx > 0) {
            (offset.x / containerWidthPx.toFloat()).coerceIn(0f, 1f)
        } else {
            0.5f
        }
        when (resolveComicTapZone(xRatio)) {
            ComicTapZone.Previous -> {
                val targetPage = if (isRtl) pagerState.currentPage + 1 else pagerState.currentPage - 1
                if (targetPage in 0 until pageCount) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(targetPage)
                    }
                }
            }
            ComicTapZone.Next -> {
                val targetPage = if (isRtl) pagerState.currentPage - 1 else pagerState.currentPage + 1
                if (targetPage in 0 until pageCount) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(targetPage)
                    }
                }
            }
            ComicTapZone.ToggleControls -> {
                showControls = !showControls
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { containerWidthPx = it.width }
    ) {
        // Main Horizontal Pager
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            reverseLayout = isRtl,
            beyondViewportPageCount = 1,
            key = { it }
        ) { pageIndex ->
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                val pageData = remember(pageIndex) {
                    instance.getPageBytes(pageIndex)
                }

                val contentScale = when (instance.fitMode) {
                    ComicFitMode.FIT_WIDTH -> ContentScale.FillWidth
                    ComicFitMode.FIT_HEIGHT -> ContentScale.FillHeight
                    ComicFitMode.FIT_WHOLE -> ContentScale.Fit
                }

                if (pageData != null) {
                    ZoomableAsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(pageData)
                            .build(),
                        contentDescription = "Page ${pageIndex + 1}",
                        contentScale = contentScale,
                        onClick = { offset -> handleViewerTap(offset) },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(pageCount, isRtl, containerWidthPx) {
                                detectTapGestures(onTap = { offset -> handleViewerTap(offset) })
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        LoadingIndicator(
                            modifier = Modifier.size(36.dp),
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }
        }

        // Floating Top App Bar
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically { -it } + fadeIn(),
            exit = slideOutVertically { -it } + fadeOut(),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.75f),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = instance.title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White
                            )
                            Text(
                                text = "Page ${pagerState.currentPage + 1} of $pageCount",
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBackPress) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White
                            )
                        }
                    },
                    actions = {
                        // Fit Mode Toggle
                        Box {
                            IconButton(onClick = { showFitMenu = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.FitScreen,
                                    contentDescription = "Fit Mode",
                                    tint = Color.White
                                )
                            }
                            SegmentedDropdownMenu(
                                expanded = showFitMenu,
                                onDismissRequest = { showFitMenu = false }
                            ) {
                                ComicFitMode.entries.forEachIndexed { index, mode ->
                                    SegmentedDropdownMenuItem(
                                        text = {
                                            Text(
                                                text = mode.label,
                                                fontWeight = if (instance.fitMode == mode) FontWeight.Bold else FontWeight.Normal
                                            )
                                        },
                                        index = index,
                                        count = ComicFitMode.entries.size,
                                        selected = instance.fitMode == mode,
                                        onClick = {
                                            instance.fitMode = mode
                                            showFitMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // Reading Direction Toggle (LTR vs RTL)
                        IconButton(onClick = {
                            instance.readingDirection = if (isRtl) ComicReadingDirection.LTR else ComicReadingDirection.RTL
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.SwapHoriz,
                                contentDescription = "Reading Direction: ${instance.readingDirection.label}",
                                tint = if (isRtl) MaterialTheme.colorScheme.primary else Color.White
                            )
                        }

                        // Bookmarks Menu (if available)
                        if (instance.bookmarks.isNotEmpty()) {
                            Box {
                                IconButton(onClick = { showBookmarksMenu = true }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Bookmark,
                                        contentDescription = "Bookmarks",
                                        tint = Color.White
                                    )
                                }
                                SegmentedDropdownMenu(
                                    expanded = showBookmarksMenu,
                                    onDismissRequest = { showBookmarksMenu = false }
                                ) {
                                    instance.bookmarks.forEachIndexed { index, bookmark ->
                                        SegmentedDropdownMenuItem(
                                            text = {
                                                Text(
                                                    text = "${bookmark.title} (Page ${bookmark.pageIndex + 1})"
                                                )
                                            },
                                            index = index,
                                            count = instance.bookmarks.size,
                                            onClick = {
                                                coroutineScope.launch {
                                                    pagerState.scrollToPage(bookmark.pageIndex)
                                                }
                                                showBookmarksMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        // Extended Metadata Info
                        IconButton(onClick = { showMetadataSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "Extended Metadata",
                                tint = Color.White
                            )
                        }

                        // Open With external app
                        IconButton(onClick = {
                            val openUri = com.techflyers.compose.file.explorer.common.IntentUriHelper.toShareableUri(context, instance.uri)
                            val mimeType = com.techflyers.compose.file.explorer.common.IntentUriHelper.resolveMimeType(context, openUri, "application/octet-stream")
                            val openIntent = com.techflyers.compose.file.explorer.common.IntentUriHelper.buildViewIntent(openUri, mimeType)
                            context.startActivity(
                                com.techflyers.compose.file.explorer.common.IntentUriHelper.createGrantingChooser(
                                    openIntent,
                                    context.getString(R.string.open_with)
                                )
                            )
                        }) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNew,
                                contentDescription = "Open With",
                                tint = Color.White
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    modifier = Modifier.statusBarsPadding()
                )
            }
        }
        if (showMetadataSheet) {
            ExtendedMetadataSheet(
                uri = instance.uri,
                displayNameHint = instance.title,
                onDismiss = { showMetadataSheet = false }
            )
        }

        // Floating Bottom Scrubber Bar
        AnimatedVisibility(
            visible = showControls,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                color = Color.Black.copy(alpha = 0.75f),
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    var sliderPosition by remember(pagerState.currentPage) {
                        mutableFloatStateOf(pagerState.currentPage.toFloat())
                    }

                    // Scrubber row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Previous Page button
                        IconButton(
                            onClick = {
                                val prev = pagerState.currentPage - 1
                                if (prev >= 0) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(prev) }
                                }
                            },
                            enabled = pagerState.currentPage > 0
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateBefore,
                                contentDescription = "Previous Page",
                                tint = if (pagerState.currentPage > 0) Color.White else Color.White.copy(alpha = 0.3f)
                            )
                        }

                        // Slider
                        ExpressiveSlider(
                            value = sliderPosition,
                            onValueChange = { sliderPosition = it },
                            onValueChangeFinished = {
                                val target = sliderPosition.toInt().coerceIn(0, pageCount - 1)
                                coroutineScope.launch {
                                    pagerState.scrollToPage(target)
                                }
                            },
                            valueRange = 0f..(pageCount - 1).toFloat(),
                            stepSize = 1f,
                            modifier = Modifier.weight(1f)
                        )

                        // Next Page button
                        IconButton(
                            onClick = {
                                val next = pagerState.currentPage + 1
                                if (next < pageCount) {
                                    coroutineScope.launch { pagerState.animateScrollToPage(next) }
                                }
                            },
                            enabled = pagerState.currentPage < pageCount - 1
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.NavigateNext,
                                contentDescription = "Next Page",
                                tint = if (pagerState.currentPage < pageCount - 1) Color.White else Color.White.copy(alpha = 0.3f)
                            )
                        }

                        // Grid overview button
                        IconButton(onClick = { showThumbnailsSheet = true }) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Page Grid",
                                tint = Color.White
                            )
                        }
                    }

                    // Page indicator & jump button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / $pageCount",
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier
                                .clickable { showJumpDialog = true }
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        )

                        Spacer(Modifier.weight(1f))

                        Text(
                            text = if (isRtl) "Manga (RTL)" else "Standard (LTR)",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Jump to Page Dialog
        if (showJumpDialog) {
            var inputPage by remember { mutableStateOf("${pagerState.currentPage + 1}") }
            val parsedPage = inputPage.toIntOrNull()
            val isValidPage = parsedPage != null && parsedPage in 1..pageCount
            val submitJump = {
                if (isValidPage && parsedPage != null) {
                    coroutineScope.launch { pagerState.scrollToPage(parsedPage - 1) }
                    showJumpDialog = false
                }
            }
            AlertDialog(
                onDismissRequest = { showJumpDialog = false },
                shape = RoundedCornerShape(28.dp),
                title = {
                    Text(
                        text = "Jump to Page",
                        style = MaterialTheme.typography.headlineSmall
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "Enter a page number between 1 and $pageCount.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = inputPage,
                            onValueChange = { inputPage = it },
                            label = { Text("Page (1 - $pageCount)") },
                            shape = RoundedCornerShape(16.dp),
                            isError = inputPage.isNotEmpty() && !isValidPage,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            keyboardActions = KeyboardActions(onDone = { submitJump() })
                        )
                    }
                },
                confirmButton = {
                    Button(
                        enabled = isValidPage,
                        onClick = submitJump
                    ) {
                        Text("Jump")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showJumpDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Page Grid Overview Sheet
        if (showThumbnailsSheet) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showThumbnailsSheet = false },
                sheetState = sheetState
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "Pages ($pageCount)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 64.dp),
                        modifier = Modifier.height(380.dp)
                    ) {
                        items(pageCount) { index ->
                            val isSelected = index == pagerState.currentPage
                            Box(
                                modifier = Modifier
                                    .padding(4.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    )
                                    .clickable {
                                        coroutineScope.launch {
                                            pagerState.scrollToPage(index)
                                            sheetState.hide()
                                            showThumbnailsSheet = false
                                        }
                                    }
                                    .height(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${index + 1}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComicViewerStatusPlaceholder(
    title: String,
    onBackPress: () -> Unit,
    icon: ImageVector? = null,
    subtitle: String? = null,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(16.dp))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            if (subtitle != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(20.dp))
            FilledTonalButton(onClick = onBackPress) {
                Text(stringResource(R.string.go_back))
            }
        }
    }
}
