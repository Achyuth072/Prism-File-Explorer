package com.techflyers.compose.file.explorer.screen.preferences.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.office.OfficeEngine
import com.techflyers.compose.file.explorer.office.OfficeEngineMode
import com.techflyers.compose.file.explorer.screen.preferences.constant.ImageDecoderMode
import com.techflyers.compose.file.explorer.screen.preferences.constant.VideoDecoderMode
import com.techflyers.compose.file.explorer.screen.preferences.constant.ViewerOrientationMode

@Composable
fun ViewersMediaContainer() {
    val prefs = globalClass.preferencesManager
    val context = LocalContext.current

    val searchQuery = LocalPreferenceSearchQuery.current.trim()
    val isSearching = searchQuery.isNotEmpty()
    val inheritedMatch = LocalContainerSearchMatch.current

    val viewersItemsMatch = matchesPreferenceQuery(
        searchQuery,
        stringResource(R.string.use_builtin_viewers),
        stringResource(R.string.use_builtin_viewers_desc),
        "Default Office Document Engine",
        "office",
        "docx",
        "Image Viewer & Editor Engine",
        "ImageMagick folder thumbnails",
        "PSD",
        "TIFF",
    )
    val viewersTitleMatches = matchesPreferenceQuery(searchQuery, "Viewers & Documents")
    val showViewersCard = !isSearching || inheritedMatch || viewersItemsMatch || viewersTitleMatches
    val expandViewersCard = isSearching && !inheritedMatch && viewersTitleMatches && !viewersItemsMatch

    val videoMediaItemsMatch = matchesPreferenceQuery(
        searchQuery,
        stringResource(R.string.show_video_duration),
        stringResource(R.string.show_video_duration_desc),
        stringResource(R.string.auto_hide_video_controls),
        stringResource(R.string.auto_hide_video_controls_summary),
        "Control system brightness",
        "Autoplay media queue",
        "Media Decoder Mode",
        "MediaCodec",
        "LibVLC",
    )
    val videoMediaTitleMatches = matchesPreferenceQuery(searchQuery, "Video & Media")
    val showVideoMediaCard = !isSearching || inheritedMatch || videoMediaItemsMatch || videoMediaTitleMatches
    val expandVideoMediaCard = isSearching && !inheritedMatch && videoMediaTitleMatches && !videoMediaItemsMatch

    val orientationItemsMatch = matchesPreferenceQuery(
        searchQuery,
        "Video player orientation",
        "Image viewer orientation",
        "Image viewer edge-tap navigation",
        "rotation",
        "edge-tap",
    )
    val orientationTitleMatches = matchesPreferenceQuery(searchQuery, "Orientation & Navigation")
    val showOrientationCard = !isSearching || inheritedMatch || orientationItemsMatch || orientationTitleMatches
    val expandOrientationCard = isSearching && !inheritedMatch && orientationTitleMatches && !orientationItemsMatch

    if (showViewersCard) Container(
        sectionId = "viewers_media",
        title = "Viewers & Documents",
        icon = Icons.Rounded.OpenInBrowser,
        expandSearchMatch = expandViewersCard,
    ) {
        PreferenceItem(
            label = stringResource(R.string.use_builtin_viewers),
            supportingText = stringResource(R.string.use_builtin_viewers_desc),
            icon = Icons.Rounded.OpenInBrowser,
            switchState = prefs.useBuiltInViewer,
            onSwitchChange = { prefs.useBuiltInViewer = it }
        )

        PreferenceDivider()

        val pdfRetentionPresets = listOf(
            0 to "Disabled (don't keep)",
            1 to "1 hour",
            6 to "6 hours",
            24 to "24 hours (1 day)",
            72 to "3 days",
            168 to "7 days",
            720 to "30 days",
            -1 to "Forever (until cache cleared)"
        )
        var showCustomPdfRetentionDialog by remember { mutableStateOf(false) }
        val currentPdfRetention = prefs.pdfClosedTabHistoryRetentionHours
        val currentPdfRetentionLabel = pdfRetentionPresets.firstOrNull { it.first == currentPdfRetention }?.second
            ?: "$currentPdfRetention hours (custom)"

        if (showCustomPdfRetentionDialog) {
            var hoursInput by remember(currentPdfRetention) {
                mutableStateOf(if (currentPdfRetention > 0) currentPdfRetention.toString() else "24")
            }
            AlertDialog(
                onDismissRequest = { showCustomPdfRetentionDialog = false },
                title = { Text("Custom retention (hours)") },
                text = {
                    OutlinedTextField(
                        value = hoursInput,
                        onValueChange = { s -> hoursInput = s.filter { it.isDigit() }.take(5) },
                        label = { Text("Hours to keep closed PDF tabs") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val parsed = hoursInput.toIntOrNull()?.coerceAtLeast(1) ?: return@TextButton
                            prefs.pdfClosedTabHistoryRetentionHours = parsed
                            com.techflyers.compose.file.explorer.screen.viewer.pdf.PdfDocumentSessionManager.pruneExpiredHistory(context)
                            showCustomPdfRetentionDialog = false
                        }
                    ) { Text(stringResource(R.string.apply)) }
                },
                dismissButton = {
                    TextButton(onClick = { showCustomPdfRetentionDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        PreferenceItem(
            label = "Closed PDF tab history retention",
            supportingText = "Stored in app cache • $currentPdfRetentionLabel",
            icon = Icons.Rounded.History,
            onClick = {
                val choices = pdfRetentionPresets.map { it.second } + "Custom hours…"
                val selectedIdx = pdfRetentionPresets.indexOfFirst { it.first == currentPdfRetention }
                    .let { if (it >= 0) it else pdfRetentionPresets.size }
                prefs.singleChoiceDialog.show(
                    title = "Closed PDF tab history retention",
                    description = "Choose how long recently closed PDF and Office document tabs remain cached before expiring",
                    choices = choices,
                    selectedChoice = selectedIdx,
                    onSelect = { idx ->
                        if (idx == pdfRetentionPresets.size) {
                            showCustomPdfRetentionDialog = true
                        } else {
                            prefs.pdfClosedTabHistoryRetentionHours = pdfRetentionPresets[idx].first
                            com.techflyers.compose.file.explorer.screen.viewer.pdf.PdfDocumentSessionManager.pruneExpiredHistory(context)
                        }
                    }
                )
            }
        )

        PreferenceDivider()

        var currentEngineModeOrd by remember {
            mutableIntStateOf(OfficeEngine.getEngineMode(context).ordinal)
        }
        val engineModeChoices = listOf(
            "Ask on demand (use LibreOffice when installed)",
            "Prefer LibreOffice Engine (high fidelity)",
            "Always use Built-in Viewer (fast fallback)"
        )

        PreferenceItem(
            label = "Default Office Document Engine",
            supportingText = engineModeChoices.getOrElse(currentEngineModeOrd) { engineModeChoices[0] },
            icon = Icons.Rounded.Description,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Default Office Document Engine",
                    description = "Choose which rendering engine to use when opening Office documents (.docx, .pptx, .xlsx, .doc, .ppt, .xls)",
                    choices = engineModeChoices,
                    selectedChoice = currentEngineModeOrd,
                    onSelect = { selected ->
                        currentEngineModeOrd = selected
                        val mode = OfficeEngineMode.entries.getOrElse(selected) { OfficeEngineMode.ASK }
                        OfficeEngine.setEngineMode(context, mode)
                    }
                )
            }
        )

        PreferenceDivider()

        val imageEngineChoices = listOf(
            "Auto (Built-in first, fallback to ImageMagick SW on error)",
            "ImageMagick (Software / broad format priority)",
            "Built-in (Android Bitmap / Coil only)"
        )
        val currentImageModeIdx = prefs.imageDecoderMode.coerceIn(0, imageEngineChoices.lastIndex)

        PreferenceItem(
            label = "Image Viewer & Editor Engine",
            supportingText = imageEngineChoices[currentImageModeIdx],
            icon = Icons.Rounded.AutoFixHigh,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Image Viewer & Editor Engine",
                    description = "Auto uses Android's hardware/built-in decoders for speed and falls back to ImageMagick (libMagickWand) for unsupported formats like PSD, XCF, TIFF, TGA, DDS, JP2, QOI, PCX, and HDR.",
                    choices = imageEngineChoices,
                    selectedChoice = currentImageModeIdx,
                    onSelect = { idx ->
                        prefs.imageDecoderMode = ImageDecoderMode.fromOrdinal(idx).ordinal
                    }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "ImageMagick folder thumbnails",
            supportingText = when {
                prefs.imageDecoderMode == ImageDecoderMode.BUILTIN.ordinal ->
                    "Inactive while Image Engine is set to Built-in only"
                prefs.imageDecoderMode != ImageDecoderMode.MAGICK.ordinal && prefs.magickFallbackPolicy == 2 ->
                    "Inactive while fallback policy is set to Manual only"
                else ->
                    "Preview verified specialty formats (PSD, TIFF, XCF, TGA, DDS, HDR, QOI, PNM, ICO) in file lists when ImageMagick is installed"
            },
            icon = Icons.Rounded.AutoFixHigh,
            switchState = prefs.magickThumbnailPreviews,
            onSwitchChange = { prefs.magickThumbnailPreviews = it }
        )
    }

    if (showVideoMediaCard) Container(
        sectionId = "viewers_media",
        title = "Video & Media",
        icon = Icons.Rounded.VideoFile,
        expandSearchMatch = expandVideoMediaCard,
    ) {
        PreferenceItem(
            label = stringResource(R.string.show_video_duration),
            supportingText = stringResource(R.string.show_video_duration_desc),
            icon = Icons.Rounded.VideoFile,
            switchState = prefs.showVideoDuration,
            onSwitchChange = { prefs.showVideoDuration = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.auto_hide_video_controls),
            supportingText = stringResource(R.string.auto_hide_video_controls_summary),
            icon = Icons.Rounded.SmartDisplay,
            switchState = prefs.autoHideVideoControls,
            onSwitchChange = { prefs.autoHideVideoControls = it }
        )

        PreferenceDivider()

        val lifecycleOwner = LocalLifecycleOwner.current
        var hasWriteSettings by remember {
            mutableStateOf(runCatching { Settings.System.canWrite(context) }.getOrDefault(false))
        }
        DisposableEffect(lifecycleOwner, context) {
            val observer = LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_RESUME) {
                    hasWriteSettings = runCatching { Settings.System.canWrite(context) }.getOrDefault(false)
                }
            }
            lifecycleOwner.lifecycle.addObserver(observer)
            onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
        }
        PreferenceItem(
            label = "Control system brightness",
            supportingText = if (prefs.useSystemBrightness && !hasWriteSettings) {
                "Permission needed — toggle off/on or grant 'Modify system settings' for full system max brightness"
            } else {
                "Image & video brightness swipes adjust system brightness directly so peak/Extra Brightness applies"
            },
            icon = Icons.Rounded.SettingsBrightness,
            switchState = prefs.useSystemBrightness,
            onSwitchChange = { enabled ->
                prefs.useSystemBrightness = enabled
                if (enabled && !Settings.System.canWrite(context)) {
                    runCatching {
                        context.startActivity(
                            Intent(
                                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                                Uri.parse("package:${context.packageName}")
                            )
                        )
                    }.onFailure {
                        globalClass.showMsg("Could not open Modify system settings")
                    }
                }
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.autoplay_media_queue),
            supportingText = stringResource(R.string.autoplay_media_queue_desc),
            icon = Icons.Rounded.PlayArrow,
            switchState = prefs.mediaQueueAutoplay,
            onSwitchChange = { prefs.mediaQueueAutoplay = it }
        )

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.resume_video_playback),
            supportingText = stringResource(R.string.resume_video_playback_desc),
            icon = Icons.Rounded.PlayArrow,
            switchState = prefs.resumeVideoPlayback,
            onSwitchChange = { prefs.resumeVideoPlayback = it }
        )

        PreferenceDivider()

        val decoderChoices = listOf(
            "Auto (Hardware first, fallback to LibVLC on error)",
            "LibVLC (Software / broad codec priority)",
            "Hardware (MediaCodec / GPU only)"
        )
        val currentDecoderIdx = prefs.videoDecoderMode.coerceIn(0, decoderChoices.lastIndex)

        PreferenceItem(
            label = "Media Decoder Mode",
            supportingText = decoderChoices[currentDecoderIdx],
            icon = Icons.Rounded.VideoFile,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Media Decoder Mode",
                    description = "Auto starts with Hardware (MediaCodec) for high performance and power efficiency, and falls back to LibVLC when a codec or container is unsupported.",
                    choices = decoderChoices,
                    selectedChoice = currentDecoderIdx,
                    onSelect = { idx ->
                        prefs.videoDecoderMode = VideoDecoderMode.fromOrdinal(idx).ordinal
                    }
                )
            }
        )
    }

    if (showOrientationCard) Container(
        sectionId = "viewers_media",
        title = "Orientation & Navigation",
        icon = Icons.Rounded.ScreenRotation,
        expandSearchMatch = expandOrientationCard,
    ) {
        val orientationModes = ViewerOrientationMode.entries
        val orientationLabels = orientationModes.map { it.label }
        val currentVideoOrientIdx = orientationModes.indexOfFirst { it.value == prefs.videoPlayerOrientationMode }.coerceAtLeast(0)
        PreferenceItem(
            label = "Video player orientation",
            supportingText = orientationLabels[currentVideoOrientIdx],
            icon = Icons.Rounded.SmartDisplay,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Video player orientation",
                    description = "Override rotation behavior for the video player independently from the rest of the app.",
                    choices = orientationLabels,
                    selectedChoice = currentVideoOrientIdx,
                    onSelect = { idx ->
                        prefs.videoPlayerOrientationMode = orientationModes[idx].value
                    }
                )
            }
        )

        PreferenceDivider()

        val currentImageOrientIdx = orientationModes.indexOfFirst { it.value == prefs.imageViewerOrientationMode }.coerceAtLeast(0)
        PreferenceItem(
            label = "Image viewer orientation",
            supportingText = orientationLabels[currentImageOrientIdx],
            icon = Icons.Rounded.ViewInAr,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "Image viewer orientation",
                    description = "Override rotation behavior for the image viewer independently from the rest of the app.",
                    choices = orientationLabels,
                    selectedChoice = currentImageOrientIdx,
                    onSelect = { idx ->
                        prefs.imageViewerOrientationMode = orientationModes[idx].value
                    }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Image viewer edge-tap navigation",
            supportingText = "Tap left or right 20% edge to navigate previous/next image; center toggles controls",
            icon = Icons.AutoMirrored.Rounded.OpenInNew,
            switchState = prefs.imageViewerEdgeTapNavigation,
            onSwitchChange = { prefs.imageViewerEdgeTapNavigation = it }
        )
    }
}
