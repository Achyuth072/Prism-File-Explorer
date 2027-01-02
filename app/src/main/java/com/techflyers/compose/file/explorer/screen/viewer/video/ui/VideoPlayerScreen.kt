package com.techflyers.compose.file.explorer.screen.viewer.video.ui

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.net.Uri
import android.os.SystemClock
import android.util.TypedValue
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenu
import com.techflyers.compose.file.explorer.common.ui.SegmentedDropdownMenuItem
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.advanceWavyPhase
import com.techflyers.compose.file.explorer.common.ui.drawWavyActiveTrack
import kotlinx.coroutines.flow.StateFlow
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import android.view.WindowManager
import com.techflyers.compose.file.explorer.screen.viewer.media.MediaQueueManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Brightness5
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPicture
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.rounded.AutoMode
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.DeveloperBoard
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.SubtitlesOff
import androidx.core.content.FileProvider
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberSliderState
import com.techflyers.compose.file.explorer.common.ui.PrismHaptics
import androidx.compose.ui.platform.LocalHapticFeedback
import kotlin.math.roundToInt
import com.techflyers.compose.file.explorer.common.ui.LocalAdaptiveLayout
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import android.graphics.SurfaceTexture
import android.view.TextureView
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.ui.PlayerView
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.showMsg
import com.techflyers.compose.file.explorer.common.toFormattedTime
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog.ExtendedMetadataSheet
import com.techflyers.compose.file.explorer.screen.main.tab.nfile_tools.ui.FileSelectionDialog
import com.techflyers.compose.file.explorer.screen.preferences.constant.VideoDecoderMode
import com.techflyers.compose.file.explorer.plugin.VlcPluginClient
import com.techflyers.compose.file.explorer.plugin.VlcPluginLauncher
import com.techflyers.compose.file.explorer.screen.viewer.media.vlc.LibVlcDownloadDialog
import com.techflyers.compose.file.explorer.screen.viewer.media.vlc.VlcEngine
import com.techflyers.compose.file.explorer.screen.viewer.video.VideoPlayerActivity
import com.techflyers.compose.file.explorer.screen.viewer.video.editor.VideoEditorActivity
import com.techflyers.compose.file.explorer.screen.viewer.video.VideoPlayerInstance
import com.techflyers.compose.file.explorer.screen.viewer.video.model.MediaTrackOption
import com.techflyers.compose.file.explorer.screen.viewer.video.model.SubtitleItem
import com.techflyers.compose.file.explorer.screen.viewer.video.model.VideoPlayerState
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.io.File
import kotlin.math.abs
import kotlin.math.sin

private val SPEED_OPTIONS = listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 2.5f, 3.0f)

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun VideoPlayerScreen(
    videoUri: Uri,
    videoPlayerInstance: VideoPlayerInstance,
    onBackPressed: () -> Unit,
    onDelete: (Uri) -> Boolean
) {
    val context = LocalContext.current
    val adaptive = LocalAdaptiveLayout.current
    val isLargeLandscape = adaptive.isLargeScreenLandscape
    val playerState by videoPlayerInstance.playerState.collectAsState()
    val vlcPluginLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val parsed = VlcPluginLauncher.parseResult(result.data) ?: return@rememberLauncherForActivityResult
        videoPlayerInstance.restoreAfterVlcActivityFallback(
            context = context,
            positionMs = parsed.positionMs,
            completed = parsed.completed
        )
    }
    val activeVideoUriForFallback = playerState.playlist.getOrNull(playerState.currentPlaylistIndex) ?: videoUri
    LaunchedEffect(playerState.pendingVlcActivityFallback) {
        if (!playerState.pendingVlcActivityFallback) return@LaunchedEffect
        videoPlayerInstance.consumeVlcActivityFallback()
        val orderedSubs = ArrayList<Uri>().apply {
            val selected = playerState.selectedSubtitleUri
            if (selected != null) add(selected)
            playerState.availableSubtitles.forEach { item ->
                if (item.uri != selected) add(item.uri)
            }
        }
        val pluginIntent = VlcPluginLauncher.buildPlayIntent(
            context = context,
            mediaUri = activeVideoUriForFallback,
            mimeType = VideoPlayerInstance.resolveVideoMimeTypeHint(activeVideoUriForFallback) ?: "video/*",
            title = playerState.title.ifBlank { activeVideoUriForFallback.lastPathSegment.orEmpty() },
            startPositionMs = videoPlayerInstance.currentPositionMs.value,
            subtitleUris = orderedSubs
        )
        if (pluginIntent != null) {
            videoPlayerInstance.getPlayer()?.pause()
            vlcPluginLauncher.launch(pluginIntent)
        } else {
            showMsg("Companion LibVLC plugin Activity could not be launched.")
        }
    }

    // Screen Dimensions for gestures
    var playerWidth by remember { mutableStateOf(0) }
    var playerHeight by remember { mutableStateOf(0) }

    // Infinite Zoom, Pan & Rotation state for the video surface
    var videoZoomScale by remember { mutableFloatStateOf(1f) }
    var videoZoomOffsetX by remember { mutableFloatStateOf(0f) }
    var videoZoomOffsetY by remember { mutableFloatStateOf(0f) }
    var videoRotationAngle by remember { mutableFloatStateOf(0f) }
    var rawVideoRotationAngle by remember { mutableFloatStateOf(0f) }
    var isHolding2xSpeed by remember { mutableStateOf(false) }
    var preHoldPlaybackSpeed by remember { mutableFloatStateOf(1.0f) }

    LaunchedEffect(videoUri, playerState.currentPlaylistIndex) {
        videoZoomScale = 1f
        videoZoomOffsetX = 0f
        videoZoomOffsetY = 0f
        videoRotationAngle = 0f
        rawVideoRotationAngle = 0f
    }

    // Keep screen on while video is playing (#196)
    DisposableEffect(playerState.isPlaying, playerState.isInPictureInPicture) {
        val window = (context as? Activity)?.window
        if (playerState.isPlaying || playerState.isInPictureInPicture) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    fun snapRotationAngle(raw: Float): Float {
        val normalized = ((raw % 360f) + 360f) % 360f
        val nearest = listOf(0f, 90f, 180f, 270f, 360f).minByOrNull { abs(normalized - it) } ?: 0f
        return if (abs(normalized - nearest) <= 6f) nearest % 360f else normalized
    }

    val mediaQueueSession = remember {
        (context as? Activity)?.intent?.let {
            MediaQueueManager.getSession(it.getStringExtra(MediaQueueManager.EXTRA_MEDIA_QUEUE_ID))
        }
    }
    val initialMediaQueueIndex = remember {
        (context as? Activity)?.intent?.getIntExtra(MediaQueueManager.EXTRA_MEDIA_QUEUE_INDEX, -1) ?: -1
    }
    val openedFromQueueViewer = remember {
        (context as? Activity)?.intent?.getBooleanExtra(MediaQueueManager.EXTRA_OPENED_FROM_QUEUE_VIEWER, false) == true
    }
    var mediaQueueIndex by remember { mutableStateOf(initialMediaQueueIndex) }
    val activePlaylistUri = playerState.playlist.getOrNull(playerState.currentPlaylistIndex) ?: videoUri
    LaunchedEffect(activePlaylistUri, mediaQueueSession) {
        val mq = mediaQueueSession ?: return@LaunchedEffect
        val matched = mq.entries.indexOfFirst { it.uri == activePlaylistUri }
        if (matched >= 0) {
            mediaQueueIndex = matched
            mq.lastActiveIndex = matched
        }
    }
    val hasMixedQueueNav = mediaQueueSession != null && mediaQueueSession.entries.size > 1

    fun applyVideoZoomTransform(zoomChange: Float, panChange: Offset, centroid: Offset) {
        if (playerWidth <= 0 || playerHeight <= 0) return
        val oldScale = videoZoomScale
        val newScale = (oldScale * zoomChange).coerceIn(1f, 1000f)
        if (newScale <= 1.001f) {
            videoZoomScale = 1f
            videoZoomOffsetX = 0f
            videoZoomOffsetY = 0f
            return
        }
        val actualZoom = newScale / oldScale
        val centerX = playerWidth / 2f
        val centerY = playerHeight / 2f
        val focusX = centroid.x - centerX
        val focusY = centroid.y - centerY

        val rawOffsetX = (videoZoomOffsetX - focusX) * actualZoom + focusX + panChange.x
        val rawOffsetY = (videoZoomOffsetY - focusY) * actualZoom + focusY + panChange.y

        val maxOffsetX = (playerWidth * (newScale - 1f)) / 2f
        val maxOffsetY = (playerHeight * (newScale - 1f)) / 2f

        videoZoomScale = newScale
        videoZoomOffsetX = rawOffsetX.coerceIn(-maxOffsetX, maxOffsetX)
        videoZoomOffsetY = rawOffsetY.coerceIn(-maxOffsetY, maxOffsetY)
    }

    fun cycleVideoDoubleTapZoom(positionX: Float) {
        val nextScale = when {
            videoZoomScale < 1.25f -> 1.5f
            videoZoomScale < 2.0f -> 2.5f
            else -> 1.0f
        }
        if (nextScale <= 1.01f) {
            videoZoomScale = 1f
            videoZoomOffsetX = 0f
            videoZoomOffsetY = 0f
        } else {
            val factor = nextScale / videoZoomScale.coerceAtLeast(1f)
            applyVideoZoomTransform(factor, Offset.Zero, Offset(positionX, playerHeight / 2f))
        }
    }

    // Lock State
    var isLocked by remember { mutableStateOf(false) }
    var showUnlockButton by remember { mutableStateOf(false) }
    var unlockInteractionCount by remember { mutableIntStateOf(0) }

    // Auto-hide controls timer
    var interactionCount by remember { mutableIntStateOf(0) }
    var isInteractingWithGestures by remember { mutableStateOf(false) }
    var isDraggingSeekSlider by remember { mutableStateOf(false) }
    var isSpeedMenuExpanded by remember { mutableStateOf(false) }

    val autoHideEnabled = globalClass.preferencesManager.autoHideVideoControls

    // ── Auto-hide control bars after 3 seconds of inactivity ──────────────────
    LaunchedEffect(
        playerState.showControls,
        isInteractingWithGestures,
        isDraggingSeekSlider,
        isSpeedMenuExpanded,
        isLocked,
        interactionCount
    ) {
        if (autoHideEnabled &&
            playerState.showControls &&
            !isInteractingWithGestures &&
            !isDraggingSeekSlider &&
            !isSpeedMenuExpanded &&
            !isLocked
        ) {
            delay(3000)
            videoPlayerInstance.setControlsVisible(false)
        }
    }

    LaunchedEffect(playerState.showControls) {
        (context as? VideoPlayerActivity)?.configureImmersiveWindow(playerState.showControls)
    }

    // ── Auto-hide floating unlock button after 3 seconds ──────────────────────
    LaunchedEffect(showUnlockButton, unlockInteractionCount) {
        if (showUnlockButton) {
            delay(3000)
            showUnlockButton = false
        }
    }

    // Back handlers: hide controls first if visible, or show unlock button if locked
    BackHandler(enabled = isLocked) {
        showUnlockButton = true
        unlockInteractionCount++
        globalClass.showMsg(R.string.controls_locked_hint)
    }

    BackHandler(enabled = !isLocked && playerState.showControls) {
        videoPlayerInstance.setControlsVisible(false)
    }

    // Gesture State HUD
    var activeGestureType by remember { mutableStateOf<String?>(null) } // "brightness", "volume", or "seek"
    var gestureValue by remember { mutableFloatStateOf(0f) }
    var gestureHudCount by remember { mutableIntStateOf(0) }

    // Horizontal seek gesture state
    var seekStartPositionMs by remember { mutableLongStateOf(0L) }
    var seekTargetPositionMs by remember { mutableLongStateOf(0L) }
    var seekDeltaMs by remember { mutableLongStateOf(0L) }
    var seekAccumulatedDragX by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(activeGestureType, gestureHudCount, isInteractingWithGestures) {
        if (activeGestureType != null && !isInteractingWithGestures) {
            delay(1000)
            activeGestureType = null
        }
    }

    // Accumulators for smooth gestures
    var gestureAccumulatedVolume by remember { mutableFloatStateOf(0f) }
    var gestureAccumulatedBrightness by remember { mutableFloatStateOf(0f) }
    var gestureSystemBrightness by remember { mutableFloatStateOf(0.5f) }
    var gestureBrightnessIsAutomatic by remember { mutableStateOf(false) }
    var gestureReachedAutomaticDuringGesture by remember { mutableStateOf(false) }

    // Playlist & subtitle bottom sheet visibility
    var showPlaylist by remember { mutableStateOf(false) }
    var showSubtitleSheet by remember { mutableStateOf(false) }
    var showSubtitleFilePicker by remember { mutableStateOf(false) }
    var showMetadataSheet by remember { mutableStateOf(false) }
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    val audioManager = remember { context.getSystemService(Context.AUDIO_SERVICE) as AudioManager }

    fun adjustBrightness(delta: Float) {
        val act = context as? Activity ?: return
        val step = com.techflyers.compose.file.explorer.screen.viewer.media.BrightnessControlHelper
            .computeNextBrightness(
                baseBrightness = gestureAccumulatedBrightness,
                deltaFraction = delta,
                systemBrightness = gestureSystemBrightness,
                wasAutomatic = gestureBrightnessIsAutomatic,
                reachedAutoDuringGesture = gestureReachedAutomaticDuringGesture
            )
        com.techflyers.compose.file.explorer.screen.viewer.media.BrightnessControlHelper
            .applyBrightness(
                activity = act,
                step = step,
                useSystemBrightness = globalClass.preferencesManager.useSystemBrightness
            )

        gestureBrightnessIsAutomatic = step.isAutomatic
        gestureReachedAutomaticDuringGesture = step.isAutomatic
        gestureAccumulatedBrightness = if (step.isAutomatic) 0f else step.hudFraction

        activeGestureType = "brightness"
        gestureValue = step.hudFraction
    }

    fun adjustVolume(delta: Float) {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        gestureAccumulatedVolume = (gestureAccumulatedVolume - delta).coerceIn(0f, 1f)
        val targetVolume = (gestureAccumulatedVolume * maxVolume).toInt()
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, targetVolume, 0)

        activeGestureType = "volume"
        gestureValue = gestureAccumulatedVolume

        if (targetVolume > 0 && videoPlayerInstance.playerState.value.isMuted) {
            videoPlayerInstance.toggleMute()
        }
    }

    fun startHorizontalSeek() {
        val liveState = videoPlayerInstance.playerState.value
        val dur = liveState.duration
        if (dur <= 0L) return
        isInteractingWithGestures = true
        val startPos = videoPlayerInstance.currentPositionMs.value.coerceIn(0L, dur)
        seekStartPositionMs = startPos
        seekTargetPositionMs = startPos
        seekDeltaMs = 0L
        seekAccumulatedDragX = 0f
        activeGestureType = "seek"
    }

    fun updateHorizontalSeek(dragDeltaX: Float) {
        val dur = videoPlayerInstance.playerState.value.duration
        if (dur <= 0L || playerWidth <= 0) return
        seekAccumulatedDragX += dragDeltaX
        val fullWidthSeekMs = when {
            dur <= 90_000L -> dur
            dur <= 600_000L -> 90_000L
            else -> 120_000L
        }
        val rawDeltaMs = ((seekAccumulatedDragX / playerWidth.toFloat()) * fullWidthSeekMs).toLong()
        val nextTarget = (seekStartPositionMs + rawDeltaMs).coerceIn(0L, dur)
        seekTargetPositionMs = nextTarget
        seekDeltaMs = nextTarget - seekStartPositionMs
        activeGestureType = "seek"
    }

    fun commitHorizontalSeek() {
        if (activeGestureType == "seek" && videoPlayerInstance.playerState.value.duration > 0L) {
            videoPlayerInstance.seekTo(seekTargetPositionMs)
        }
        isInteractingWithGestures = false
        interactionCount++
        gestureHudCount++
    }

    fun cancelHorizontalSeek() {
        if (activeGestureType == "seek") {
            activeGestureType = null
        }
        isInteractingWithGestures = false
    }

    LaunchedEffect(videoUri) {
        videoPlayerInstance.initializePlayer(context, videoUri)
    }

    DisposableEffect(Unit) {
        onDispose {
            videoPlayerInstance.onClose()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color.Black
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clipToBounds()
                .onGloballyPositioned { coordinates ->
                    playerWidth = coordinates.size.width
                    playerHeight = coordinates.size.height
                }
        ) {
            val activeVideoUri = playerState.playlist.getOrNull(playerState.currentPlaylistIndex) ?: videoUri
            if (playerState.isUsingLibVlc && playerState.isUsingVlcPlugin) {
                AndroidView(
                    factory = { ctx ->
                        TextureView(ctx).apply {
                            surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                                override fun onSurfaceTextureAvailable(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    videoPlayerInstance.attachVlcPluginTexture(surface, width, height)
                                }

                                override fun onSurfaceTextureSizeChanged(
                                    surface: SurfaceTexture,
                                    width: Int,
                                    height: Int
                                ) {
                                    videoPlayerInstance.resizeVlcPluginTexture(width, height)
                                }

                                override fun onSurfaceTextureDestroyed(surface: SurfaceTexture): Boolean {
                                    videoPlayerInstance.detachVlcPluginTexture()
                                    return true
                                }

                                override fun onSurfaceTextureUpdated(surface: SurfaceTexture) = Unit
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = videoZoomScale
                            scaleY = videoZoomScale
                            translationX = videoZoomOffsetX
                            translationY = videoZoomOffsetY
                        }
                )
            } else if (playerState.isUsingLibVlc) {
                AndroidView(
                    factory = { ctx ->
                        org.videolan.libvlc.util.VLCVideoLayout(ctx).also { layout ->
                            layout.tag = playerState.playerInstanceId
                            videoPlayerInstance.attachVlcVideoLayout(layout)
                        }
                    },
                    update = { layout ->
                        if (layout.tag != playerState.playerInstanceId) {
                            layout.tag = playerState.playerInstanceId
                            videoPlayerInstance.attachVlcVideoLayout(layout)
                        }
                    },
                    onRelease = { layout ->
                        videoPlayerInstance.detachVlcVideoLayout(layout)
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val rad = Math.toRadians(videoRotationAngle.toDouble())
                            val cosA = abs(kotlin.math.cos(rad)).toFloat()
                            val sinA = abs(kotlin.math.sin(rad)).toFloat()
                            val fitComp = if (playerWidth > 0 && playerHeight > 0 && (sinA > 0.01f)) {
                                val aspect = playerWidth.toFloat() / playerHeight.toFloat()
                                val reqScale = maxOf(cosA + sinA * aspect, cosA + sinA / aspect)
                                if (reqScale > 1f) 1f / reqScale else 1f
                            } else 1f
                            scaleX = videoZoomScale * fitComp
                            scaleY = videoZoomScale * fitComp
                            translationX = videoZoomOffsetX
                            translationY = videoZoomOffsetY
                            rotationZ = videoRotationAngle
                        }
                )
            } else if (playerState.usePlatformPlayerFallback) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.VideoView(ctx).apply {
                            setOnPreparedListener { mp ->
                                mp.isLooping = playerState.repeatMode == Player.REPEAT_MODE_ONE
                                start()
                            }
                            setOnErrorListener { _, what, extra ->
                                videoPlayerInstance.onPlatformPlayerError(what, extra)
                                true
                            }
                            setVideoURI(activeVideoUri)
                        }
                    },
                    update = { view ->
                        if (view.tag != activeVideoUri) {
                            view.tag = activeVideoUri
                            view.setVideoURI(activeVideoUri)
                            view.start()
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val rad = Math.toRadians(videoRotationAngle.toDouble())
                            val cosA = abs(kotlin.math.cos(rad)).toFloat()
                            val sinA = abs(kotlin.math.sin(rad)).toFloat()
                            val fitComp = if (playerWidth > 0 && playerHeight > 0 && (sinA > 0.01f)) {
                                val aspect = playerWidth.toFloat() / playerHeight.toFloat()
                                val reqScale = maxOf(cosA + sinA * aspect, cosA + sinA / aspect)
                                if (reqScale > 1f) 1f / reqScale else 1f
                            } else 1f
                            scaleX = videoZoomScale * fitComp
                            scaleY = videoZoomScale * fitComp
                            translationX = videoZoomOffsetX
                            translationY = videoZoomOffsetY
                            rotationZ = videoRotationAngle
                        }
                )
            } else {
                val activePlayer = remember(playerState.playerInstanceId) {
                    videoPlayerInstance.getPlayer()
                }
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            player = activePlayer
                            useController = false
                            subtitleView?.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, playerState.subtitleTextSizeSp)
                            tag = playerState.subtitleTextSizeSp
                        }
                    },
                    update = { view ->
                        val instanceVersion = playerState.playerInstanceId
                        val latestPlayer = if (instanceVersion >= 0) videoPlayerInstance.getPlayer() else activePlayer
                        if (view.player !== latestPlayer) {
                            view.player = latestPlayer
                        }
                        val targetSubtitleSize = playerState.subtitleTextSizeSp
                        if (view.tag != targetSubtitleSize) {
                            view.tag = targetSubtitleSize
                            view.subtitleView?.setFixedTextSize(TypedValue.COMPLEX_UNIT_SP, targetSubtitleSize)
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val rad = Math.toRadians(videoRotationAngle.toDouble())
                            val cosA = abs(kotlin.math.cos(rad)).toFloat()
                            val sinA = abs(kotlin.math.sin(rad)).toFloat()
                            val fitComp = if (playerWidth > 0 && playerHeight > 0 && (sinA > 0.01f)) {
                                val aspect = playerWidth.toFloat() / playerHeight.toFloat()
                                val reqScale = maxOf(cosA + sinA * aspect, cosA + sinA / aspect)
                                if (reqScale > 1f) 1f / reqScale else 1f
                            } else 1f
                            scaleX = videoZoomScale * fitComp
                            scaleY = videoZoomScale * fitComp
                            translationX = videoZoomOffsetX
                            translationY = videoZoomOffsetY
                            rotationZ = videoRotationAngle
                        }
                )
            }

            // Gesture Detector Overlay
            if (!playerState.isInPictureInPicture && playerHeight > 0 && playerWidth > 0) {
                if (isHolding2xSpeed) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 28.dp)
                    ) {
                        Text(
                            text = "2× ▸▸",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .videoPlayerGestureDetector(
                            enabled = !playerState.showControls,
                            playerWidth = playerWidth,
                            playerHeight = playerHeight,
                            isZoomed = { videoZoomScale > 1.01f },
                            onTransform = { zoomChange, panChange, centroid ->
                                if (!isLocked) {
                                    applyVideoZoomTransform(zoomChange, panChange, centroid)
                                    interactionCount++
                                }
                            },
                            onRotate = { rotationDelta ->
                                if (!isLocked) {
                                    rawVideoRotationAngle = ((rawVideoRotationAngle + rotationDelta) % 360f + 360f) % 360f
                                    videoRotationAngle = snapRotationAngle(rawVideoRotationAngle)
                                    interactionCount++
                                }
                            },
                            onQuickZoomDelta = { deltaY ->
                                if (!isLocked && playerHeight > 0) {
                                    val factor = (1f + (deltaY / (playerHeight * 0.45f))).coerceIn(0.85f, 1.18f)
                                    applyVideoZoomTransform(factor, Offset.Zero, Offset(playerWidth / 2f, playerHeight / 2f))
                                    interactionCount++
                                }
                            },
                            onLongPressSpeedStart = {
                                if (!isLocked && playerState.isPlaying && !isHolding2xSpeed) {
                                    preHoldPlaybackSpeed = playerState.playbackSpeed
                                    isHolding2xSpeed = true
                                    videoPlayerInstance.setPlaybackSpeed(2.0f)
                                    interactionCount++
                                }
                            },
                            onLongPressSpeedEnd = {
                                if (isHolding2xSpeed) {
                                    isHolding2xSpeed = false
                                    videoPlayerInstance.setPlaybackSpeed(preHoldPlaybackSpeed)
                                }
                            },
                            onTap = {
                                if (isLocked) {
                                    showUnlockButton = true
                                    unlockInteractionCount++
                                    globalClass.showMsg(R.string.controls_locked_hint)
                                } else {
                                    videoPlayerInstance.setControlsVisible(true)
                                    interactionCount++
                                }
                            },
                            onDoubleTap = { positionX ->
                                if (isLocked) {
                                    showUnlockButton = true
                                    unlockInteractionCount++
                                    globalClass.showMsg(R.string.controls_locked_hint)
                                } else {
                                    when {
                                        positionX < playerWidth * 0.30f -> videoPlayerInstance.seekBy(-10_000L)
                                        positionX > playerWidth * 0.70f -> videoPlayerInstance.seekBy(10_000L)
                                        else -> cycleVideoDoubleTapZoom(positionX)
                                    }
                                    interactionCount++
                                }
                            },
                            onDragStart = { positionX ->
                                if (!isLocked) {
                                    isInteractingWithGestures = true
                                    if (positionX < playerWidth / 2) {
                                        val act = context as? Activity
                                        val lp = act?.window?.attributes
                                        val usingSystem = com.techflyers.compose.file.explorer.screen.viewer.media.BrightnessControlHelper
                                            .canWriteSystemBrightness(context, globalClass.preferencesManager.useSystemBrightness)
                                        val systemBrightness = com.techflyers.compose.file.explorer.screen.viewer.media.BrightnessControlHelper
                                            .readSystemBrightnessFraction(context)
                                        val systemAuto = com.techflyers.compose.file.explorer.screen.viewer.media.BrightnessControlHelper
                                            .isSystemBrightnessAutomatic(context)
                                        val isAuto = if (usingSystem) systemAuto else (lp == null || lp.screenBrightness < 0f)
                                        val currentBrightness = if (usingSystem || lp == null || lp.screenBrightness < 0f) {
                                            systemBrightness
                                        } else {
                                            lp.screenBrightness.coerceIn(0f, 1f)
                                        }
                                        gestureSystemBrightness = systemBrightness
                                        gestureAccumulatedBrightness = currentBrightness
                                        gestureBrightnessIsAutomatic = isAuto
                                        gestureReachedAutomaticDuringGesture = false
                                    } else {
                                        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                        gestureAccumulatedVolume = currentVolume.toFloat() / maxVolume.toFloat()
                                    }
                                }
                            },
                            onVerticalDrag = { positionX, dragAmount ->
                                if (!isLocked) {
                                    val fraction = dragAmount / playerHeight
                                    if (positionX < playerWidth / 2) {
                                        adjustBrightness(fraction)
                                    } else {
                                        adjustVolume(fraction)
                                    }
                                }
                            },
                            onDragEnd = {
                                if (!isLocked) {
                                    isInteractingWithGestures = false
                                    interactionCount++
                                    gestureHudCount++
                                }
                            },
                            onHorizontalDragStart = {
                                if (!isLocked) startHorizontalSeek()
                            },
                            onHorizontalDrag = { dragDeltaX ->
                                if (!isLocked) updateHorizontalSeek(dragDeltaX)
                            },
                            onHorizontalDragEnd = {
                                if (!isLocked) commitHorizontalSeek()
                            },
                            onHorizontalDragCancel = {
                                if (!isLocked) cancelHorizontalSeek()
                            }
                        )
                )
            }

            // Controls Overlay
            if (!playerState.isInPictureInPicture && !isLocked) {
                VideoControls(
                    state = playerState,
                    currentPositionFlow = videoPlayerInstance.currentPositionMs,
                    visible = playerState.showControls && !playerState.isLoading,
                    isZoomed = { videoZoomScale > 1.01f },
                    onBackgroundTap = {
                        videoPlayerInstance.setControlsVisible(false)
                    },
                    onBackgroundDoubleTap = { positionX ->
                        when {
                            positionX < playerWidth * 0.30f -> videoPlayerInstance.seekBy(-10_000L)
                            positionX > playerWidth * 0.70f -> videoPlayerInstance.seekBy(10_000L)
                            else -> cycleVideoDoubleTapZoom(positionX)
                        }
                        interactionCount++
                    },
                    onBackgroundTransform = { zoomChange, panChange, centroid ->
                        applyVideoZoomTransform(zoomChange, panChange, centroid)
                        interactionCount++
                    },
                    onBackgroundRotate = { rotationDelta ->
                        rawVideoRotationAngle = ((rawVideoRotationAngle + rotationDelta) % 360f + 360f) % 360f
                        videoRotationAngle = snapRotationAngle(rawVideoRotationAngle)
                        interactionCount++
                    },
                    onBackgroundHorizontalDragStart = { startHorizontalSeek() },
                    onBackgroundHorizontalDrag = { dragDeltaX -> updateHorizontalSeek(dragDeltaX) },
                    onBackgroundHorizontalDragEnd = { commitHorizontalSeek() },
                    onBackgroundHorizontalDragCancel = { cancelHorizontalSeek() },
                    onSpeedMenuExpandedChanged = { expanded ->
                        isSpeedMenuExpanded = expanded
                        interactionCount++
                    },
                    onPlayPause = {
                        videoPlayerInstance.playPause()
                        interactionCount++
                    },
                    onSeekForward = {
                        val newPos =
                            (videoPlayerInstance.currentPositionMs.value + 10000).coerceAtMost(playerState.duration)
                        videoPlayerInstance.seekTo(newPos)
                        interactionCount++
                    },
                    onSeekBackward = {
                        val newPos = (videoPlayerInstance.currentPositionMs.value - 10000).coerceAtLeast(0)
                        videoPlayerInstance.seekTo(newPos)
                        interactionCount++
                    },
                    onSeek = { position ->
                        videoPlayerInstance.seekTo(position)
                        interactionCount++
                    },
                    onBackPressed = onBackPressed,
                    onToggleMute = {
                        videoPlayerInstance.toggleMute()
                        interactionCount++
                    },
                    onSpeedChange = { speed ->
                        videoPlayerInstance.setPlaybackSpeed(speed)
                        interactionCount++
                    },
                    onSelectDecoderMode = { mode ->
                        videoPlayerInstance.setDecoderMode(context, mode)
                        interactionCount++
                    },
                    onSelectLibVlc = {
                        videoPlayerInstance.promptOrSwitchToLibVlc(context)
                        interactionCount++
                    },
                    onRotateScreen = {
                        val act = context as? Activity
                        act?.let {
                            val currentOrientation = it.resources.configuration.orientation
                            it.requestedOrientation = if (currentOrientation == Configuration.ORIENTATION_PORTRAIT) {
                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            } else {
                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                            }
                        }
                        interactionCount++
                    },
                    onEnterPiP = {
                        val videoActivity = context as? VideoPlayerActivity
                        if (videoActivity != null) {
                            videoActivity.enterPipMode()
                        } else {
                            try {
                                val isPlayingNow = videoPlayerInstance.playerState.value.isPlaying
                                val iconId = if (isPlayingNow) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play
                                val title = if (isPlayingNow) "Pause" else "Play"

                                val intent = Intent("ACTION_MEDIA_CONTROL").apply {
                                    `package` = context.packageName
                                }
                                val pendingIntent = android.app.PendingIntent.getBroadcast(
                                    context,
                                    0,
                                    intent,
                                    android.app.PendingIntent.FLAG_UPDATE_CURRENT or android.app.PendingIntent.FLAG_IMMUTABLE
                                )

                                val icon = android.graphics.drawable.Icon.createWithResource(context, iconId)
                                val action = android.app.RemoteAction(icon, title, title, pendingIntent)

                                val pipParams = PictureInPictureParams.Builder()
                                    .setActions(listOf(action))
                                    .build()
                                (context as? Activity)?.enterPictureInPictureMode(pipParams)
                            } catch (e: Exception) {
                                android.util.Log.e("VideoPlayerScreen", "Failed to enter PiP: ${e.message}")
                            }
                        }
                    },
                    onEditVideo = {
                        val targetUri = playerState.playlist.getOrNull(playerState.currentPlaylistIndex) ?: videoUri
                        val resolvedPath = VideoPlayerActivity.resolveFilePath(context, targetUri)
                        videoPlayerInstance.playPause()
                        context.startActivity(
                            VideoEditorActivity.createIntent(context, targetUri, resolvedPath)
                        )
                        interactionCount++
                    },
                    onShare = {
                        val targetUri = playerState.playlist.getOrNull(playerState.currentPlaylistIndex) ?: videoUri
                        val shareUri = if (targetUri.scheme == "file") {
                            val file = File(targetUri.path ?: "")
                            if (file.exists()) {
                                try {
                                    FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.provider",
                                        file
                                    )
                                } catch (_: Exception) {
                                    targetUri
                                }
                            } else targetUri
                        } else targetUri
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = com.techflyers.compose.file.explorer.common.IntentUriHelper.resolveMimeType(context, shareUri, "video/*")
                            putExtra(Intent.EXTRA_STREAM, shareUri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(
                            com.techflyers.compose.file.explorer.common.IntentUriHelper.createGrantingChooser(
                                shareIntent,
                                context.getString(R.string.share)
                            )
                        )
                        interactionCount++
                    },
                    onPlaylistClick = {
                        if (isLargeLandscape) {
                            showPlaylist = !showPlaylist
                            if (showPlaylist) showSubtitleSheet = false
                        } else {
                            showPlaylist = true
                        }
                        interactionCount++
                    },
                    onSubtitleClick = {
                        if (isLargeLandscape) {
                            showSubtitleSheet = !showSubtitleSheet
                            if (showSubtitleSheet) showPlaylist = false
                        } else {
                            showSubtitleSheet = true
                        }
                        interactionCount++
                    },
                    forceHasPrevious = hasMixedQueueNav,
                    forceHasNext = hasMixedQueueNav,
                    onPlayNext = {
                        val mq = mediaQueueSession
                        if (mq != null && mediaQueueIndex >= 0 && mq.entries.isNotEmpty()) {
                            val nextIdx = (mediaQueueIndex + 1) % mq.entries.size
                            val nextEntry = mq.entries[nextIdx]
                            if (nextEntry.kind != com.techflyers.compose.file.explorer.screen.viewer.media.MediaKind.VIDEO) {
                                if (MediaQueueManager.shouldFinishToExistingQueueViewer(nextEntry.kind, openedFromQueueViewer)) {
                                    mq.lastActiveIndex = nextIdx
                                    (context as? Activity)?.let { act ->
                                        act.finish()
                                        @Suppress("DEPRECATION")
                                        act.overridePendingTransition(0, 0)
                                    }
                                } else {
                                    MediaQueueManager.openEntry(
                                        context,
                                        mq,
                                        nextIdx,
                                        replaceCurrent = true,
                                        openedFromQueueViewer = openedFromQueueViewer
                                    )
                                }
                                return@VideoControls
                            }
                            val playlistIdx = playerState.playlist.indexOfFirst { it == nextEntry.uri }
                            mediaQueueIndex = nextIdx
                            mq.lastActiveIndex = nextIdx
                            if (playlistIdx >= 0) {
                                videoPlayerInstance.playPlaylistItem(playlistIdx)
                                interactionCount++
                                return@VideoControls
                            }
                        }
                        videoPlayerInstance.playNext()
                        interactionCount++
                    },
                    onPlayPrevious = {
                        val mq = mediaQueueSession
                        if (mq != null && mediaQueueIndex >= 0 && mq.entries.isNotEmpty()) {
                            val prevIdx = ((mediaQueueIndex - 1) + mq.entries.size) % mq.entries.size
                            val prevEntry = mq.entries[prevIdx]
                            if (prevEntry.kind != com.techflyers.compose.file.explorer.screen.viewer.media.MediaKind.VIDEO) {
                                if (MediaQueueManager.shouldFinishToExistingQueueViewer(prevEntry.kind, openedFromQueueViewer)) {
                                    mq.lastActiveIndex = prevIdx
                                    (context as? Activity)?.let { act ->
                                        act.finish()
                                        @Suppress("DEPRECATION")
                                        act.overridePendingTransition(0, 0)
                                    }
                                } else {
                                    MediaQueueManager.openEntry(
                                        context,
                                        mq,
                                        prevIdx,
                                        replaceCurrent = true,
                                        openedFromQueueViewer = openedFromQueueViewer
                                    )
                                }
                                return@VideoControls
                            }
                            val playlistIdx = playerState.playlist.indexOfFirst { it == prevEntry.uri }
                            mediaQueueIndex = prevIdx
                            mq.lastActiveIndex = prevIdx
                            if (playlistIdx >= 0) {
                                videoPlayerInstance.playPlaylistItem(playlistIdx)
                                interactionCount++
                                return@VideoControls
                            }
                        }
                        videoPlayerInstance.playPrevious()
                        interactionCount++
                    },
                    onDelete = {
                        showDeleteConfirmation = true
                        interactionCount++
                    },
                    onOpenWith = {
                        val openUri = com.techflyers.compose.file.explorer.common.IntentUriHelper.toShareableUri(context, activeVideoUri)
                        val mimeType = com.techflyers.compose.file.explorer.common.IntentUriHelper.resolveMimeType(context, openUri, "video/*")
                        val openIntent = com.techflyers.compose.file.explorer.common.IntentUriHelper.buildViewIntent(openUri, mimeType)
                        context.startActivity(
                            com.techflyers.compose.file.explorer.common.IntentUriHelper.createGrantingChooser(
                                openIntent,
                                context.getString(R.string.open_with)
                            )
                        )
                        interactionCount++
                    },
                    onInfoClick = {
                        showMetadataSheet = true
                        interactionCount++
                    },
                    onLock = {
                        isLocked = true
                        videoPlayerInstance.setControlsVisible(false)
                        showUnlockButton = true
                        unlockInteractionCount++
                        globalClass.showMsg(R.string.lock_controls)
                    },
                    onToggleRepeat = {
                        val newMode = videoPlayerInstance.toggleRepeatMode()
                        val msg = when (newMode) {
                            Player.REPEAT_MODE_ONE -> context.getString(R.string.loop_one)
                            Player.REPEAT_MODE_ALL -> context.getString(R.string.loop_all)
                            else -> context.getString(R.string.loop_off)
                        }
                        globalClass.showMsg(msg)
                        interactionCount++
                    },
                    showAutoplayToggle = videoPlayerInstance.isFromMediaQueue && videoPlayerInstance.mediaQueueSize > 1,
                    onToggleAutoplay = {
                        val next = !globalClass.preferencesManager.mediaQueueAutoplay
                        videoPlayerInstance.setQueueAutoplay(next)
                        globalClass.showMsg(
                            context.getString(
                                if (next) R.string.autoplay_queue_on else R.string.autoplay_queue_off
                            )
                        )
                        interactionCount++
                    },
                    onSeekingChanged = { isDragging ->
                        isDraggingSeekSlider = isDragging
                        interactionCount++
                    },
                    onUserInteraction = {
                        interactionCount++
                    }
                )
            }

            // Floating Unlock Button when screen is locked
            androidx.compose.animation.AnimatedVisibility(
                visible = isLocked && showUnlockButton,
                enter = fadeIn(animationSpec = tween(200)),
                exit = fadeOut(animationSpec = tween(200)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(
                        WindowInsets.systemBars.union(WindowInsets.displayCutout)
                            .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
                    )
                    .padding(16.dp)
            ) {
                IconButton(
                    onClick = {
                        isLocked = false
                        showUnlockButton = false
                        videoPlayerInstance.setControlsVisible(true)
                        interactionCount++
                        globalClass.showMsg(R.string.unlock_controls)
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = stringResource(R.string.unlock_controls),
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // Gesture HUD Overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = activeGestureType != null && !playerState.isInPictureInPicture,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(
                    when (activeGestureType) {
                        "brightness" -> Alignment.CenterStart
                        "volume" -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                )
            ) {
                if (activeGestureType == "seek") {
                    val deltaPrefix = if (seekDeltaMs >= 0L) "+" else "-"
                    val absDeltaFormatted = abs(seekDeltaMs).toFormattedTime()
                    val seekProgress = if (playerState.duration > 0L) {
                        (seekTargetPositionMs.toFloat() / playerState.duration.toFloat()).coerceIn(0f, 1f)
                    } else 0f
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(14.dp))
                            .padding(horizontal = 22.dp, vertical = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (seekDeltaMs >= 0L) Icons.Rounded.FastForward else Icons.Rounded.FastRewind,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "$deltaPrefix$absDeltaFormatted",
                                color = colorScheme.primary,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${seekTargetPositionMs.toFormattedTime()} / ${playerState.duration.toFormattedTime()}",
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .width(140.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.25f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(seekProgress)
                                    .fillMaxHeight()
                                    .background(colorScheme.primary, CircleShape)
                            )
                        }
                    }
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(horizontal = 32.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Icon(
                            imageVector = if (activeGestureType == "brightness") {
                                Icons.Default.Brightness5
                            } else {
                                if (gestureValue == 0f) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (activeGestureType == "brightness" && gestureBrightnessIsAutomatic) {
                                stringResource(R.string.auto_brightness)
                            } else {
                                "${kotlin.math.round(gestureValue * 100).toInt()}%"
                            },
                            color = Color.White,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Playlist bottom sheet (compact/portrait screens)
            if (showPlaylist && !isLargeLandscape && !playerState.isInPictureInPicture) {
                VideoPlaylistSheet(
                    playlist = playerState.playlist,
                    currentIndex = playerState.currentPlaylistIndex,
                    onItemClick = { index ->
                        videoPlayerInstance.playPlaylistItem(index)
                        showPlaylist = false
                    },
                    onDismiss = { showPlaylist = false }
                )
            }

            // Subtitle selector & settings bottom sheet (compact/portrait screens)
            if (showSubtitleSheet && !isLargeLandscape && !playerState.isInPictureInPicture) {
                VideoSubtitleSheet(
                    state = playerState,
                    onToggleSubtitles = { enabled ->
                        videoPlayerInstance.toggleSubtitles(enabled)
                    },
                    onSelectSubtitle = { item ->
                        videoPlayerInstance.selectSubtitle(context, item)
                        showSubtitleSheet = false
                    },
                    onBrowseExternalSubtitle = {
                        showSubtitleSheet = false
                        showSubtitleFilePicker = true
                    },
                    onChangeTextSize = { sizeSp ->
                        videoPlayerInstance.setSubtitleTextSize(sizeSp)
                    },
                    onSelectAudioTrack = { track -> videoPlayerInstance.selectAudioTrack(track) },
                    onSelectEmbeddedSubtitle = { track ->
                        videoPlayerInstance.selectEmbeddedSubtitle(track)
                        showSubtitleSheet = false
                    },
                    onChangeSubtitleDelay = { ms -> videoPlayerInstance.setSubtitleDelay(context, ms) },
                    onDismiss = { showSubtitleSheet = false }
                )
            }

            if (showSubtitleFilePicker && !playerState.isInPictureInPicture) {
                val currentVideoUri = playerState.playlist
                    .getOrNull(playerState.currentPlaylistIndex) ?: videoUri
                val currentVideoDir = remember(currentVideoUri) {
                    val path = VideoPlayerActivity.resolveFilePath(context, currentVideoUri) ?: currentVideoUri.path
                    path?.let { File(it).parentFile }
                }
                FileSelectionDialog(
                    show = showSubtitleFilePicker,
                    title = "Select Subtitle (.srt, .vtt, .ass, .ttml)",
                    initialDirectory = currentVideoDir,
                    allowedExtensions = VideoPlayerInstance.SUBTITLE_EXTENSIONS,
                    onDismissRequest = { showSubtitleFilePicker = false },
                    onItemsSelected = { files ->
                        showSubtitleFilePicker = false
                        val chosen = files.firstOrNull()
                        if (chosen != null && chosen.isFile) {
                            videoPlayerInstance.addAndSelectExternalSubtitle(context, chosen)
                        }
                    }
                )
            }

            if (showMetadataSheet && !playerState.isInPictureInPicture) {
                val currentVideoUri = playerState.playlist
                    .getOrNull(playerState.currentPlaylistIndex) ?: videoUri
                val currentPath = remember(currentVideoUri) {
                    VideoPlayerActivity.resolveFilePath(context, currentVideoUri)
                        ?: com.techflyers.compose.file.explorer.common.resolveUriToPath(context, currentVideoUri)
                }
                ExtendedMetadataSheet(
                    uri = currentVideoUri,
                    extraFilePath = currentPath.takeIf { it.isNotBlank() },
                    displayNameHint = playerState.title,
                    onDismiss = { showMetadataSheet = false }
                )
            }

            if (showDeleteConfirmation && !playerState.isInPictureInPicture) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmation = false },
                    title = { Text(context.getString(R.string.delete_confirmation)) },
                    text = { Text(context.getString(R.string.delete_confirmation_message)) },
                    confirmButton = {
                        TextButton(onClick = {
                            showDeleteConfirmation = false
                            val deletedIndex = playerState.currentPlaylistIndex
                            val currentVideoUri = playerState.playlist
                                .getOrNull(deletedIndex) ?: videoUri
                            if (onDelete(currentVideoUri)) {
                                val remaining = videoPlayerInstance.removePlaylistItem(deletedIndex)
                                if (remaining.isEmpty()) {
                                    onBackPressed()
                                } else {
                                    videoPlayerInstance.playPlaylistItem(
                                        deletedIndex.coerceAtMost(remaining.lastIndex)
                                    )
                                }
                            }
                        }) {
                            Text(context.getString(R.string.confirm))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmation = false }) {
                            Text(context.getString(R.string.cancel))
                        }
                    }
                )
            }

            // Non-blocking track warning banner
            playerState.trackWarningMessage?.let { warning ->
                Surface(
                    color = Color(0xCC1E1E1E),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                WindowInsets.systemBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
                        .padding(horizontal = 16.dp, vertical = 72.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = warning,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { videoPlayerInstance.dismissTrackWarning() },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (playerState.showLibVlcDownloadDialog) {
                LibVlcDownloadDialog(
                    hwErrorSummary = playerState.libVlcHwErrorReason,
                    onInstalledReady = {
                        videoPlayerInstance.switchToLibVlc(context)
                    },
                    onDismiss = {
                        videoPlayerInstance.dismissLibVlcPrompt()
                    }
                )
            }

            // Codec / Playback Error Overlay (fixed button overflow with FlowRow & bounded scrollable diagnostics)
            if (playerState.playbackErrorTitle != null && !playerState.isInPictureInPicture && !playerState.showLibVlcDownloadDialog) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.88f))
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorScheme.surface,
                        tonalElevation = 6.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = colorScheme.error,
                                    modifier = Modifier.size(26.dp)
                                )
                                Text(
                                    text = playerState.playbackErrorTitle ?: "Playback Error",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = colorScheme.onSurface
                                )
                            }

                            playerState.playbackErrorDetails?.let { details ->
                                Text(
                                    text = details,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colorScheme.onSurfaceVariant
                                )
                            }

                            playerState.codecDiagnosticLog?.takeIf { it.isNotBlank() }?.let { diag ->
                                Surface(
                                    color = colorScheme.surfaceVariant.copy(alpha = 0.6f),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 180.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = diag,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontFamily = FontFamily.Monospace,
                                            color = colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }

                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(onClick = onBackPressed) {
                                    Text(
                                        text = "Close",
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                if (playerState.isUsingLibVlc) {
                                    OutlinedButton(
                                        onClick = {
                                            videoPlayerInstance.switchToLibVlc(
                                                context = context,
                                                preservePositionMs = videoPlayerInstance.currentPositionMs.value,
                                                preserveIndex = playerState.currentPlaylistIndex
                                            )
                                        }
                                    ) {
                                        Text(
                                            text = "Retry",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                if (!playerState.isUsingLibVlc) {
                                    val vlcHeadlessReady = VlcPluginClient.isHeadlessPluginAvailable(context)
                                    val vlcActivityReady = VlcPluginLauncher.isTrustedPluginAvailable(context)
                                    val vlcPluginReady = vlcHeadlessReady || vlcActivityReady
                                    val vlcInProcessReady = com.techflyers.compose.file.explorer.BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD &&
                                        VlcEngine.isInstalled(context)
                                    val vlcReady = vlcPluginReady || vlcInProcessReady
                                    OutlinedButton(
                                        onClick = {
                                            if (vlcHeadlessReady || vlcInProcessReady) {
                                                videoPlayerInstance.promptOrSwitchToLibVlc(
                                                    context = context,
                                                    hwReason = playerState.libVlcHwErrorReason
                                                        ?: playerState.playbackErrorDetails
                                                )
                                            } else if (vlcActivityReady) {
                                                val orderedSubs = ArrayList<Uri>().apply {
                                                    val selected = playerState.selectedSubtitleUri
                                                    if (selected != null) add(selected)
                                                    playerState.availableSubtitles.forEach { item ->
                                                        if (item.uri != selected) add(item.uri)
                                                    }
                                                }
                                                val pluginIntent = VlcPluginLauncher.buildPlayIntent(
                                                    context = context,
                                                    mediaUri = activeVideoUri,
                                                    mimeType = VideoPlayerInstance.resolveVideoMimeTypeHint(activeVideoUri) ?: "video/*",
                                                    title = playerState.title.ifBlank { activeVideoUri.lastPathSegment.orEmpty() },
                                                    startPositionMs = videoPlayerInstance.currentPositionMs.value,
                                                    subtitleUris = orderedSubs
                                                )
                                                if (pluginIntent != null) {
                                                    videoPlayerInstance.getPlayer()?.pause()
                                                    vlcPluginLauncher.launch(pluginIntent)
                                                } else {
                                                    videoPlayerInstance.promptOrSwitchToLibVlc(
                                                        context = context,
                                                        hwReason = playerState.libVlcHwErrorReason
                                                            ?: playerState.playbackErrorDetails
                                                    )
                                                }
                                            } else {
                                                videoPlayerInstance.promptOrSwitchToLibVlc(
                                                    context = context,
                                                    hwReason = playerState.libVlcHwErrorReason
                                                        ?: playerState.playbackErrorDetails
                                                )
                                            }
                                        }
                                    ) {
                                        Text(
                                            text = if (vlcPluginReady) "Play in LibVLC Plugin" else if (vlcReady) "Play with LibVLC" else if (com.techflyers.compose.file.explorer.BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) "Download LibVLC…" else "LibVLC Plugin…",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                if (!playerState.usePlatformPlayerFallback) {
                                    OutlinedButton(
                                        onClick = { videoPlayerInstance.switchToPlatformPlayerFallback() }
                                    ) {
                                        Text(
                                            text = "Try Native Player",
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        val currentVideoUri = playerState.playlist
                                            .getOrNull(playerState.currentPlaylistIndex) ?: videoUri
                                        val openUri = com.techflyers.compose.file.explorer.common.IntentUriHelper.toShareableUri(context, currentVideoUri)
                                        val mimeType = com.techflyers.compose.file.explorer.common.IntentUriHelper.resolveMimeType(context, openUri, "video/*")
                                        val openIntent = com.techflyers.compose.file.explorer.common.IntentUriHelper.buildViewIntent(openUri, mimeType)
                                        try {
                                            context.startActivity(
                                                com.techflyers.compose.file.explorer.common.IntentUriHelper.createGrantingChooser(
                                                    openIntent,
                                                    context.getString(R.string.open_with)
                                                )
                                            )
                                        } catch (_: Exception) {
                                            globalClass.showMsg(R.string.no_app_can_open_file)
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = stringResource(R.string.open_with),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Loading indicator
            if (playerState.isLoading && playerState.playbackErrorTitle == null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ContainedLoadingIndicator(
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        // Large-screen landscape: docked theater side panel for Playlist or Audio & Subtitles
        if (isLargeLandscape && !playerState.isInPictureInPicture && (showPlaylist || showSubtitleSheet)) {
            VerticalDivider(color = colorScheme.outlineVariant.copy(alpha = 0.45f))
            Surface(
                modifier = Modifier
                    .width(if (adaptive.isExtraLargeLandscape) 370.dp else 330.dp)
                    .fillMaxHeight(),
                color = colorScheme.surfaceContainerLow,
                tonalElevation = 2.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(
                            WindowInsets.systemBars.union(WindowInsets.displayCutout)
                                .only(WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.End)
                        )
                ) {
                    if (showPlaylist) {
                        VideoPlaylistContent(
                            playlist = playerState.playlist,
                            currentIndex = playerState.currentPlaylistIndex,
                            onItemClick = { index -> videoPlayerInstance.playPlaylistItem(index) },
                            onDismiss = { showPlaylist = false }
                        )
                    } else if (showSubtitleSheet) {
                        VideoSubtitleContent(
                            state = playerState,
                            onToggleSubtitles = { enabled -> videoPlayerInstance.toggleSubtitles(enabled) },
                            onSelectSubtitle = { item -> videoPlayerInstance.selectSubtitle(context, item) },
                            onBrowseExternalSubtitle = { showSubtitleFilePicker = true },
                            onChangeTextSize = { sizeSp -> videoPlayerInstance.setSubtitleTextSize(sizeSp) },
                            onSelectAudioTrack = { track -> videoPlayerInstance.selectAudioTrack(track) },
                            onSelectEmbeddedSubtitle = { track -> videoPlayerInstance.selectEmbeddedSubtitle(track) },
                            onChangeSubtitleDelay = { ms -> videoPlayerInstance.setSubtitleDelay(context, ms) },
                            onDismiss = { showSubtitleSheet = false }
                        )
                    }
                }
            }
        }
        }
    }
}

fun Modifier.videoPlayerGestureDetector(
    enabled: Boolean,
    playerWidth: Int,
    playerHeight: Int,
    isZoomed: () -> Boolean,
    onTransform: (zoomChange: Float, panChange: Offset, centroid: Offset) -> Unit,
    onRotate: (rotationDelta: Float) -> Unit = {},
    onQuickZoomDelta: (deltaY: Float) -> Unit = {},
    onLongPressSpeedStart: () -> Unit = {},
    onLongPressSpeedEnd: () -> Unit = {},
    onTap: () -> Unit,
    onDoubleTap: (positionX: Float) -> Unit,
    onDragStart: (positionX: Float) -> Unit,
    onVerticalDrag: (positionX: Float, dragAmount: Float) -> Unit,
    onDragEnd: () -> Unit,
    onHorizontalDragStart: () -> Unit = {},
    onHorizontalDrag: (dragAmount: Float) -> Unit = {},
    onHorizontalDragEnd: () -> Unit = {},
    onHorizontalDragCancel: () -> Unit = {}
): Modifier {
    if (!enabled || playerWidth <= 0 || playerHeight <= 0) return this

    return this
        .pointerInput(enabled, playerWidth, playerHeight) {
            detectTapGestures(
                onTap = { onTap() },
                onDoubleTap = { onDoubleTap(it.x) }
            )
        }
        .pointerInput(enabled, playerWidth, playerHeight) {
            var lastTapUpTimeMs = 0L
            var lastTapUpPos = Offset.Zero
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false)
                val pointerId = down.id
                val downTimeMs = down.uptimeMillis
                val isSecondTapCandidate = (downTimeMs - lastTapUpTimeMs) in 0L..viewConfiguration.doubleTapTimeoutMillis &&
                    (down.position - lastTapUpPos).getDistance() <= viewConfiguration.touchSlop * 4f
                var isDragging = false
                var isHorizontalSeeking = false
                var isPanningZoom = false
                var isQuickZooming = false
                var isLongPressing = false
                var hasMovedPastSlop = false
                var wasMultiTouch = false
                val touchSlop = viewConfiguration.touchSlop
                val longPressTimeoutMs = viewConfiguration.longPressTimeoutMillis
                val startY = down.position.y
                val startX = down.position.x

                while (true) {
                    val event = if (!hasMovedPastSlop && !isLongPressing && !isDragging && !isHorizontalSeeking && !isQuickZooming && !isPanningZoom && !wasMultiTouch && !isSecondTapCandidate) {
                        val remaining = (longPressTimeoutMs - (android.os.SystemClock.uptimeMillis() - downTimeMs)).coerceAtLeast(1L)
                        val timed = withTimeoutOrNull(remaining) {
                            awaitPointerEvent()
                        }
                        if (timed == null) {
                            isLongPressing = true
                            onLongPressSpeedStart()
                            continue
                        }
                        timed
                    } else {
                        awaitPointerEvent()
                    }
                    val pressedCount = event.changes.count { it.pressed }
                    if (pressedCount == 0) {
                        if (isLongPressing) {
                            isLongPressing = false
                            onLongPressSpeedEnd()
                            event.changes.forEach { it.consume() }
                        }
                        if (isDragging) onDragEnd()
                        if (isHorizontalSeeking) onHorizontalDragEnd()
                        if (!wasMultiTouch && !isDragging && !isHorizontalSeeking && !isQuickZooming && !isPanningZoom && !hasMovedPastSlop) {
                            lastTapUpTimeMs = event.changes.firstOrNull()?.uptimeMillis ?: android.os.SystemClock.uptimeMillis()
                            lastTapUpPos = down.position
                        } else {
                            lastTapUpTimeMs = 0L
                        }
                        break
                    }

                    if (pressedCount > 1 || event.changes.size > 1) {
                        if (isLongPressing) {
                            isLongPressing = false
                            onLongPressSpeedEnd()
                        }
                        if (isDragging) {
                            isDragging = false
                            onDragEnd()
                        }
                        if (isHorizontalSeeking) {
                            isHorizontalSeeking = false
                            onHorizontalDragCancel()
                        }
                        wasMultiTouch = true
                        val zoomChange = event.calculateZoom()
                        val panChange = event.calculatePan()
                        val centroid = event.calculateCentroid(useCurrent = false)
                        val rotChange = event.calculateRotation()
                        if (zoomChange != 1f || panChange != Offset.Zero) {
                            onTransform(zoomChange, panChange, centroid)
                        }
                        if (abs(rotChange) > 0.2f) {
                            onRotate(rotChange)
                        }
                        event.changes.forEach { change ->
                            if (change.positionChange() != Offset.Zero) {
                                change.consume()
                            }
                        }
                        continue
                    }

                    if (wasMultiTouch) {
                        continue
                    }

                    val change = event.changes.firstOrNull { it.id == pointerId }
                    if (change == null || change.changedToUp()) {
                        if (isLongPressing) {
                            isLongPressing = false
                            onLongPressSpeedEnd()
                            change?.consume()
                        }
                        if (isDragging) onDragEnd()
                        if (isHorizontalSeeking) onHorizontalDragEnd()
                        if (!isDragging && !isHorizontalSeeking && !isQuickZooming && !isPanningZoom && !hasMovedPastSlop) {
                            lastTapUpTimeMs = change?.uptimeMillis ?: android.os.SystemClock.uptimeMillis()
                            lastTapUpPos = down.position
                        } else {
                            lastTapUpTimeMs = 0L
                        }
                        break
                    }

                    if (!isDragging && !isPanningZoom && !isHorizontalSeeking && !isQuickZooming && !isLongPressing) {
                        val dragY = change.position.y - startY
                        val dragX = change.position.x - startX
                        if (abs(dragX) > touchSlop || abs(dragY) > touchSlop) {
                            hasMovedPastSlop = true
                        }
                        if (isSecondTapCandidate && abs(dragY) > touchSlop && abs(dragY) > abs(dragX)) {
                            isQuickZooming = true
                            onQuickZoomDelta(dragY)
                            change.consume()
                        } else if (abs(dragY) > touchSlop && abs(dragY) > abs(dragX)) {
                            isDragging = true
                            onDragStart(startX)
                            onVerticalDrag(startX, dragY)
                            change.consume()
                        } else if (abs(dragX) > touchSlop && abs(dragX) >= abs(dragY)) {
                            if (isZoomed()) {
                                isPanningZoom = true
                                onTransform(1f, change.positionChange(), change.position)
                            } else {
                                isHorizontalSeeking = true
                                onHorizontalDragStart()
                                onHorizontalDrag(dragX)
                            }
                            change.consume()
                        } else if (!hasMovedPastSlop && (change.uptimeMillis - downTimeMs) >= longPressTimeoutMs) {
                            isLongPressing = true
                            onLongPressSpeedStart()
                            change.consume()
                        }
                    } else if (isLongPressing) {
                        change.consume()
                    } else if (isQuickZooming) {
                        val deltaY = change.positionChange().y
                        if (deltaY != 0f) {
                            onQuickZoomDelta(deltaY)
                        }
                        change.consume()
                    } else if (isDragging) {
                        val deltaY = change.positionChange().y
                        onVerticalDrag(startX, deltaY)
                        change.consume()
                    } else if (isHorizontalSeeking) {
                        val deltaX = change.positionChange().x
                        if (deltaX != 0f) {
                            onHorizontalDrag(deltaX)
                        }
                        change.consume()
                    } else if (isPanningZoom) {
                        val pan = change.positionChange()
                        if (pan != Offset.Zero) {
                            onTransform(1f, pan, change.position)
                        }
                        change.consume()
                    }
                }
            }
        }
}

@Composable
fun VideoControls(
    state: VideoPlayerState,
    currentPositionFlow: StateFlow<Long>,
    visible: Boolean,
    isZoomed: () -> Boolean = { false },
    onBackgroundTap: () -> Unit,
    onBackgroundDoubleTap: (positionX: Float) -> Unit = {},
    onBackgroundTransform: (zoomChange: Float, panChange: Offset, centroid: Offset) -> Unit = { _, _, _ -> },
    onBackgroundRotate: (rotationDelta: Float) -> Unit = {},
    onBackgroundHorizontalDragStart: () -> Unit = {},
    onBackgroundHorizontalDrag: (dragAmount: Float) -> Unit = {},
    onBackgroundHorizontalDragEnd: () -> Unit = {},
    onBackgroundHorizontalDragCancel: () -> Unit = {},
    onSpeedMenuExpandedChanged: (Boolean) -> Unit = {},
    onToggleMute: () -> Unit,
    onPlayPause: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onSeek: (Long) -> Unit,
    onBackPressed: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onSelectDecoderMode: (VideoDecoderMode) -> Unit = {},
    onSelectLibVlc: () -> Unit = {},
    onRotateScreen: () -> Unit,
    onEnterPiP: () -> Unit,
    onPlaylistClick: () -> Unit,
    onSubtitleClick: () -> Unit = {},
    onPlayNext: () -> Unit,
    onPlayPrevious: () -> Unit,
    forceHasPrevious: Boolean = false,
    forceHasNext: Boolean = false,
    onOpenWith: (() -> Unit)? = null,
    onEditVideo: () -> Unit = {},
    onShare: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    onDelete: () -> Unit,
    onLock: () -> Unit,
    onToggleRepeat: () -> Unit,
    showAutoplayToggle: Boolean = false,
    onToggleAutoplay: () -> Unit = {},
    onSeekingChanged: (Boolean) -> Unit = {},
    onUserInteraction: () -> Unit = {},
) {
    Box(modifier = Modifier.fillMaxSize()) {
        if (visible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onBackgroundTap() },
                            onDoubleTap = { onBackgroundDoubleTap(it.x) }
                        )
                    }
                    .pointerInput(Unit) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val pointerId = down.id
                            var isHorizontalSeeking = false
                            var wasMultiTouch = false
                            val touchSlop = viewConfiguration.touchSlop
                            val startX = down.position.x
                            val startY = down.position.y

                            while (true) {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount == 0) {
                                    if (isHorizontalSeeking) onBackgroundHorizontalDragEnd()
                                    break
                                }
                                if (pressedCount > 1 || event.changes.size > 1) {
                                    if (isHorizontalSeeking) {
                                        isHorizontalSeeking = false
                                        onBackgroundHorizontalDragCancel()
                                    }
                                    wasMultiTouch = true
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val rotChange = event.calculateRotation()
                                    if (zoomChange != 1f || panChange != Offset.Zero) {
                                        onBackgroundTransform(zoomChange, panChange, centroid)
                                    }
                                    if (abs(rotChange) > 0.2f) {
                                        onBackgroundRotate(rotChange)
                                    }
                                    event.changes.forEach { change ->
                                        if (change.positionChange() != Offset.Zero) {
                                            change.consume()
                                        }
                                    }
                                    continue
                                }
                                if (wasMultiTouch) continue

                                val change = event.changes.firstOrNull { it.id == pointerId }
                                if (change == null || change.changedToUp()) {
                                    if (isHorizontalSeeking) onBackgroundHorizontalDragEnd()
                                    break
                                }

                                if (!isHorizontalSeeking) {
                                    val dragX = change.position.x - startX
                                    val dragY = change.position.y - startY
                                    if (!isZoomed() && abs(dragX) > touchSlop && abs(dragX) > abs(dragY)) {
                                        isHorizontalSeeking = true
                                        onBackgroundHorizontalDragStart()
                                        onBackgroundHorizontalDrag(dragX)
                                        change.consume()
                                    }
                                } else {
                                    val deltaX = change.positionChange().x
                                    if (deltaX != 0f) {
                                        onBackgroundHorizontalDrag(deltaX)
                                    }
                                    change.consume()
                                }
                            }
                        }
                    }
            )
        }

        // Top bar with title, PiP, and overflow menu
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { -it },
                animationSpec = tween(350)
            ) + fadeIn(animationSpec = tween(350)),
            exit = slideOutVertically(
                targetOffsetY = { -it },
                animationSpec = tween(350)
            ) + fadeOut(animationSpec = tween(350)),
            modifier = Modifier.align(Alignment.TopCenter)
        ) {
            TopBar(
                playerState = state,
                onBackPressed = onBackPressed,
                onSpeedMenuExpandedChanged = onSpeedMenuExpandedChanged,
                onRotateScreen = onRotateScreen,
                onEnterPiP = onEnterPiP,
                onOpenWith = onOpenWith,
                onEditVideo = onEditVideo,
                onShare = onShare,
                onInfoClick = onInfoClick,
                onDelete = onDelete,
                onToggleRepeat = onToggleRepeat,
                showAutoplayToggle = showAutoplayToggle,
                onToggleAutoplay = onToggleAutoplay,
                onUserInteraction = onUserInteraction,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Center controls
        AnimatedVisibility(
            visible = visible,
            enter = scaleIn(
                initialScale = 0.8f,
                animationSpec = tween(300)
            ) + fadeIn(animationSpec = tween(300)),
            exit = scaleOut(
                targetScale = 0.8f,
                animationSpec = tween(300)
            ) + fadeOut(animationSpec = tween(300)),
            modifier = Modifier.align(Alignment.Center)
        ) {
            CenterControls(
                isPlaying = state.isPlaying,
                hasPrevious = forceHasPrevious || (state.playlist.size > 1 && (state.repeatMode == Player.REPEAT_MODE_ALL || state.currentPlaylistIndex > 0)),
                hasNext = forceHasNext || (state.playlist.size > 1 && (state.repeatMode == Player.REPEAT_MODE_ALL || state.currentPlaylistIndex < state.playlist.size - 1)),
                onPlayPause = {
                    onPlayPause()
                    onUserInteraction()
                },
                onSeekForward = {
                    onSeekForward()
                    onUserInteraction()
                },
                onSeekBackward = {
                    onSeekBackward()
                    onUserInteraction()
                },
                onPlayPrevious = {
                    onPlayPrevious()
                    onUserInteraction()
                },
                onPlayNext = {
                    onPlayNext()
                    onUserInteraction()
                }
            )
        }

        // Bottom progress bar and mpvEx-style action dock
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(350)
            ) + fadeIn(animationSpec = tween(350)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(350)
            ) + fadeOut(animationSpec = tween(350)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            BottomControls(
                currentPositionFlow = currentPositionFlow,
                duration = state.duration,
                onSeek = { pos ->
                    onSeek(pos)
                    onUserInteraction()
                },
                onSeekingChanged = onSeekingChanged,
                playerState = state,
                onSpeedChange = { speed ->
                    onSpeedChange(speed)
                    onUserInteraction()
                },
                onSelectDecoderMode = { mode ->
                    onSelectDecoderMode(mode)
                    onUserInteraction()
                },
                onSelectLibVlc = {
                    onSelectLibVlc()
                    onUserInteraction()
                },
                onSpeedMenuExpandedChanged = onSpeedMenuExpandedChanged,
                onSubtitleClick = {
                    onSubtitleClick()
                    onUserInteraction()
                },
                onToggleMute = {
                    onToggleMute()
                    onUserInteraction()
                },
                onLock = {
                    onLock()
                    onUserInteraction()
                },
                onPlaylistClick = {
                    onPlaylistClick()
                    onUserInteraction()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private data class VideoTopBarAction(
    val id: String,
    val label: String,
    val badgeText: String? = null,
    val icon: ImageVector,
    val tint: Color = Color.White,
    val onClick: () -> Unit
)

@Composable
fun TopBar(
    playerState: VideoPlayerState,
    onBackPressed: () -> Unit,
    onSpeedMenuExpandedChanged: (Boolean) -> Unit = {},
    onRotateScreen: () -> Unit,
    onEnterPiP: () -> Unit,
    onOpenWith: (() -> Unit)? = null,
    onEditVideo: () -> Unit = {},
    onShare: () -> Unit = {},
    onInfoClick: () -> Unit = {},
    onDelete: () -> Unit,
    onToggleRepeat: () -> Unit,
    showAutoplayToggle: Boolean = false,
    onToggleAutoplay: () -> Unit = {},
    onUserInteraction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var overflowMenuExpanded by remember { mutableStateOf(false) }

    val repeatIcon = if (playerState.repeatMode == Player.REPEAT_MODE_ONE) {
        Icons.Rounded.RepeatOne
    } else {
        Icons.Rounded.Repeat
    }
    val repeatDesc = when (playerState.repeatMode) {
        Player.REPEAT_MODE_ONE -> stringResource(R.string.loop_one)
        Player.REPEAT_MODE_ALL -> stringResource(R.string.loop_all)
        else -> stringResource(R.string.loop_off)
    }
    val metadataDesc = stringResource(R.string.extended_metadata)

    val overflowActions = buildList {
        if (showAutoplayToggle) {
            val autoplayEnabled = globalClass.preferencesManager.mediaQueueAutoplay
            add(
                VideoTopBarAction(
                    id = "autoplay",
                    label = stringResource(
                        if (autoplayEnabled) R.string.autoplay_queue_on else R.string.autoplay_queue_off
                    ),
                    icon = if (autoplayEnabled) Icons.Rounded.PlayCircleOutline else Icons.Rounded.PauseCircleOutline,
                    tint = if (autoplayEnabled) colorScheme.primary else Color.White,
                    onClick = {
                        onToggleAutoplay()
                        onUserInteraction()
                    }
                )
            )
        }
        add(
            VideoTopBarAction(
                id = "rotate",
                label = "Rotate Screen",
                icon = Icons.AutoMirrored.Filled.RotateRight,
                onClick = {
                    onRotateScreen()
                    onUserInteraction()
                }
            )
        )
        add(
            VideoTopBarAction(
                id = "repeat",
                label = repeatDesc,
                icon = repeatIcon,
                tint = if (playerState.repeatMode != Player.REPEAT_MODE_OFF) colorScheme.primary else Color.White,
                onClick = {
                    onToggleRepeat()
                    onUserInteraction()
                }
            )
        )
        add(
            VideoTopBarAction(
                id = "info",
                label = metadataDesc,
                icon = Icons.Rounded.Info,
                onClick = {
                    onInfoClick()
                    onUserInteraction()
                }
            )
        )
        add(
            VideoTopBarAction(
                id = "edit",
                label = "Edit Video",
                icon = Icons.Rounded.Edit,
                onClick = {
                    onEditVideo()
                    onUserInteraction()
                }
            )
        )
        add(
            VideoTopBarAction(
                id = "share",
                label = "Share Video",
                icon = Icons.Rounded.Share,
                onClick = {
                    onShare()
                    onUserInteraction()
                }
            )
        )
        onOpenWith?.let { openClick ->
            add(
                VideoTopBarAction(
                    id = "open_with",
                    label = "Open with",
                    icon = Icons.AutoMirrored.Filled.OpenInNew,
                    onClick = {
                        openClick()
                        onUserInteraction()
                    }
                )
            )
        }
        add(
            VideoTopBarAction(
                id = "delete",
                label = "Delete Video",
                icon = Icons.Default.Delete,
                tint = colorScheme.error,
                onClick = {
                    onDelete()
                    onUserInteraction()
                }
            )
        )
    }

    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color.Black.copy(alpha = 0.85f),
                        0.55f to Color.Black.copy(alpha = 0.70f),
                        0.78f to Color.Black.copy(alpha = 0.42f),
                        1.0f to Color.Transparent
                    )
                )
            )
            .windowInsetsPadding(
                WindowInsets.systemBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Top)
            )
            .padding(start = 8.dp, end = 8.dp, top = 10.dp, bottom = 36.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBackPressed,
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = playerState.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = playerState.activeDecoderLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = {
                    onEnterPiP()
                    onUserInteraction()
                },
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White.copy(alpha = 0.12f), CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.PictureInPicture,
                    contentDescription = "Picture in Picture",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))

            Box {
                IconButton(
                    onClick = {
                        overflowMenuExpanded = true
                        onSpeedMenuExpandedChanged(true)
                        onUserInteraction()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Color.White.copy(alpha = 0.12f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = "More controls",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                SegmentedDropdownMenu(
                    expanded = overflowMenuExpanded,
                    onDismissRequest = {
                        overflowMenuExpanded = false
                        onSpeedMenuExpandedChanged(false)
                    }
                ) {
                    overflowActions.forEachIndexed { index, action ->
                        val isDelete = action.id == "delete"
                        SegmentedDropdownMenuItem(
                            text = {
                                Text(
                                    text = action.label,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            onClick = {
                                overflowMenuExpanded = false
                                onSpeedMenuExpandedChanged(false)
                                action.onClick()
                            },
                            index = index,
                            count = overflowActions.size,
                            contentColor = if (isDelete) colorScheme.error else colorScheme.onSurface,
                            leadingIcon = {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    tint = if (isDelete) {
                                        colorScheme.error
                                    } else if (action.tint != Color.White) {
                                        action.tint
                                    } else {
                                        colorScheme.onSurface
                                    },
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DecoderModeDropdownMenu(
    expanded: Boolean,
    currentMode: VideoDecoderMode,
    isUsingLibVlc: Boolean = false,
    onDismiss: () -> Unit,
    onModeSelected: (VideoDecoderMode) -> Unit,
    onSelectLibVlc: () -> Unit = {}
) {
    val ctx = LocalContext.current
    val vlcHeadlessReady = VlcPluginClient.isHeadlessPluginAvailable(ctx)
    val vlcPluginReady = vlcHeadlessReady || VlcPluginLauncher.isTrustedPluginAvailable(ctx)
    val vlcInstalled = vlcPluginReady ||
        (com.techflyers.compose.file.explorer.BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD && VlcEngine.isInstalled(ctx))
    val options = listOf(
        Triple(VideoDecoderMode.AUTO, "Auto (HW first, LibVLC fallback)", Icons.Rounded.AutoMode),
        Triple(VideoDecoderMode.HARDWARE, "Hardware (MediaCodec)", Icons.Rounded.DeveloperBoard)
    )
    SegmentedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        options.forEachIndexed { index, (mode, label, icon) ->
            val isSelected = !isUsingLibVlc && currentMode == mode
            SegmentedDropdownMenuItem(
                text = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                onClick = { onModeSelected(mode) },
                index = index,
                count = options.size,
                selected = isSelected,
                leadingIcon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            )
        }
        Spacer(Modifier.height(6.dp))
        val isLibVlcSelected = isUsingLibVlc || currentMode == VideoDecoderMode.LIBVLC
        SegmentedDropdownMenuItem(
            text = {
                Text(
                    text = if (vlcPluginReady) "LibVLC Plugin" else if (vlcInstalled) "LibVLC (SW)" else if (com.techflyers.compose.file.explorer.BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) "LibVLC (On-Demand…)" else "LibVLC Plugin…",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isLibVlcSelected) FontWeight.Bold else FontWeight.Normal
                )
            },
            onClick = onSelectLibVlc,
            index = 0,
            count = 1,
            selected = isLibVlcSelected,
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Memory,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        )
    }
}

@Composable
private fun SpeedSelectionDropdownMenu(
    expanded: Boolean,
    currentSpeed: Float,
    onDismiss: () -> Unit,
    onSpeedSelected: (Float) -> Unit
) {
    SegmentedDropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        SPEED_OPTIONS.forEachIndexed { index, speed ->
            val isSelected = abs(currentSpeed - speed) < 0.01f
            val speedLabel = if (speed == speed.toLong().toFloat()) {
                if (speed == 1.0f) "1\u00d7 (Normal)" else "${speed.toInt()}\u00d7"
            } else {
                "${speed}\u00d7"
            }
            SegmentedDropdownMenuItem(
                text = {
                    Text(
                        text = speedLabel,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                onClick = { onSpeedSelected(speed) },
                index = index,
                count = SPEED_OPTIONS.size,
                selected = isSelected
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CenterControls(
    isPlaying: Boolean,
    hasPrevious: Boolean,
    hasNext: Boolean,
    onPlayPause: () -> Unit,
    onSeekForward: () -> Unit,
    onSeekBackward: () -> Unit,
    onPlayPrevious: () -> Unit,
    onPlayNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val prevInteraction = remember { MutableInteractionSource() }
    val replayInteraction = remember { MutableInteractionSource() }
    val playInteraction = remember { MutableInteractionSource() }
    val forwardInteraction = remember { MutableInteractionSource() }
    val nextInteraction = remember { MutableInteractionSource() }

    val playCornerRadius by animateDpAsState(
        targetValue = if (isPlaying) 22.dp else 36.dp,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "videoPlayPauseCorner"
    )
    val fastSpatial = MaterialTheme.motionScheme.fastSpatialSpec<Float>()
    val fastEffects = MaterialTheme.motionScheme.fastEffectsSpec<Float>()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onPlayPrevious,
            enabled = hasPrevious,
            interactionSource = prevInteraction,
            modifier = Modifier
                .size(48.dp)
                .pressMorphClip(prevInteraction, defaultRadius = 24.dp, pressedRadius = 14.dp)
                .background(
                    Color.Black.copy(alpha = if (hasPrevious) 0.56f else 0.2f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.SkipPrevious,
                contentDescription = "Previous Video",
                tint = if (hasPrevious) Color.White else Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(24.dp)
            )
        }

        IconButton(
            onClick = onSeekBackward,
            interactionSource = replayInteraction,
            modifier = Modifier
                .size(48.dp)
                .pressMorphClip(replayInteraction, defaultRadius = 24.dp, pressedRadius = 14.dp)
                .background(
                    Color.Black.copy(alpha = 0.56f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Replay10,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        Box(
            modifier = Modifier
                .size(72.dp)
                .pressMorphClip(
                    interactionSource = playInteraction,
                    shape = RoundedCornerShape(playCornerRadius.coerceAtLeast(16.dp)),
                    pressedRadius = 18.dp
                )
                .background(colorScheme.primary)
                .clickable(
                    interactionSource = playInteraction,
                    indication = androidx.compose.material3.ripple(),
                    onClick = onPlayPause
                ),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isPlaying,
                transitionSpec = {
                    (scaleIn(initialScale = 0.72f, animationSpec = fastSpatial) + fadeIn(fastEffects)) togetherWith
                        (scaleOut(targetScale = 0.72f, animationSpec = fastSpatial) + fadeOut(fastEffects))
                },
                label = "videoPlayPauseIcon"
            ) { playing ->
                Icon(
                    imageVector = if (playing) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = colorScheme.onPrimary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        IconButton(
            onClick = onSeekForward,
            interactionSource = forwardInteraction,
            modifier = Modifier
                .size(48.dp)
                .pressMorphClip(forwardInteraction, defaultRadius = 24.dp, pressedRadius = 14.dp)
                .background(
                    Color.Black.copy(alpha = 0.56f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.Forward10,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(24.dp)
            )
        }

        IconButton(
            onClick = onPlayNext,
            enabled = hasNext,
            interactionSource = nextInteraction,
            modifier = Modifier
                .size(48.dp)
                .pressMorphClip(nextInteraction, defaultRadius = 24.dp, pressedRadius = 14.dp)
                .background(
                    Color.Black.copy(alpha = if (hasNext) 0.56f else 0.2f),
                    CircleShape
                )
        ) {
            Icon(
                imageVector = Icons.Default.SkipNext,
                contentDescription = "Next Video",
                tint = if (hasNext) Color.White else Color.White.copy(alpha = 0.3f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

internal data class VideoScrubberGeometry(
    val clampedProgress: Float,
    val activeX: Float,
    val activeEnd: Float,
    val inactiveStart: Float,
    val thumbLeft: Float,
    val shouldDrawActive: Boolean,
    val shouldDrawInactive: Boolean,
)

internal fun computeVideoScrubberGeometry(
    progress: Float,
    trackWidth: Float,
    thumbWidth: Float,
    strokeWidth: Float,
    gap: Float,
): VideoScrubberGeometry {
    val safeWidth = trackWidth.coerceAtLeast(0f)
    val safeThumb = thumbWidth.coerceIn(0f, safeWidth)
    val capRadius = (strokeWidth / 2f).coerceAtLeast(0f)
    val clamped = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
    val activeX = safeWidth * clamped
    val effectiveGap = gap.coerceAtLeast(0f)
    val activeEnd = (activeX - effectiveGap).coerceIn(0f, safeWidth)
    val inactiveStart = (activeX + effectiveGap).coerceIn(0f, safeWidth)
    val shouldDrawActive = clamped > 0f && activeEnd >= capRadius
    val shouldDrawInactive = clamped < 1f && (safeWidth - inactiveStart) >= capRadius
    val thumbLeft = (activeX - safeThumb / 2f).coerceIn(0f, (safeWidth - safeThumb).coerceAtLeast(0f))
    return VideoScrubberGeometry(
        clampedProgress = clamped,
        activeX = activeX,
        activeEnd = activeEnd,
        inactiveStart = inactiveStart,
        thumbLeft = thumbLeft,
        shouldDrawActive = shouldDrawActive,
        shouldDrawInactive = shouldDrawInactive,
    )
}

internal fun interpolateScrubberProgress(
    anchorPositionMs: Long,
    elapsedSinceAnchorMs: Long,
    durationMs: Long,
    isPlaying: Boolean,
    playbackSpeed: Float = 1f,
    maxExtrapolationMs: Long = 500L,
): Float {
    if (durationMs <= 0L) return 0f
    val clampedElapsed = if (isPlaying && playbackSpeed > 0f) {
        elapsedSinceAnchorMs.coerceIn(0L, maxExtrapolationMs)
    } else {
        0L
    }
    val extrapolatedMs = anchorPositionMs.coerceAtLeast(0L) +
        (clampedElapsed * playbackSpeed.coerceAtLeast(0f)).toLong()
    return (extrapolatedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
}

internal fun shouldSnapScrubberAnchor(
    previousAnchorMs: Long,
    incomingPositionMs: Long,
    discontinuityThresholdMs: Long = 1000L,
): Boolean {
    return abs(incomingPositionMs - previousAnchorMs) >= discontinuityThresholdMs ||
        incomingPositionMs < previousAnchorMs
}

private val VideoScrubberHorizontalInset = 10.dp

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VideoScrubberAndTime(
    currentPositionFlow: StateFlow<Long>,
    duration: Long,
    isPlaying: Boolean,
    playbackSpeed: Float,
    onSeek: (Long) -> Unit,
    onSeekingChanged: (Boolean) -> Unit,
) {
    val currentPosition by currentPositionFlow.collectAsState()
    val haptic = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var pendingSeekPosition by remember { mutableLongStateOf(0L) }
    var hasUncommittedSeek by remember { mutableStateOf(false) }
    var lastHapticStep by remember { mutableIntStateOf(-1) }

    var anchorPositionMs by remember { mutableLongStateOf(currentPosition) }
    var anchorRealtimeMs by remember { mutableLongStateOf(SystemClock.elapsedRealtime()) }
    val wavePhase = remember { mutableFloatStateOf(0f) }
    val interpolatedProgress = remember {
        mutableFloatStateOf(
            interpolateScrubberProgress(
                anchorPositionMs = currentPosition,
                elapsedSinceAnchorMs = 0L,
                durationMs = duration,
                isPlaying = false,
                playbackSpeed = playbackSpeed,
            )
        )
    }

    LaunchedEffect(currentPosition, duration, playbackSpeed, isPlaying) {
        if (hasUncommittedSeek && abs(currentPosition - pendingSeekPosition) < 1000L) {
            hasUncommittedSeek = false
        }
        val snapped = shouldSnapScrubberAnchor(anchorPositionMs, currentPosition)
        anchorPositionMs = currentPosition
        anchorRealtimeMs = SystemClock.elapsedRealtime()
        if (snapped || !isPlaying || duration <= 0L) {
            interpolatedProgress.floatValue = interpolateScrubberProgress(
                anchorPositionMs = currentPosition,
                elapsedSinceAnchorMs = 0L,
                durationMs = duration,
                isPlaying = false,
                playbackSpeed = playbackSpeed,
            )
        }
    }

    val dragProgress = if (duration > 0L) (pendingSeekPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val displayPosition = when {
        isDragging || hasUncommittedSeek -> pendingSeekPosition
        else -> currentPosition
    }

    val syncedProgress = if (duration > 0L) (currentPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f
    val sliderState = rememberSliderState(value = if (isDragging || hasUncommittedSeek) dragProgress else syncedProgress)
    LaunchedEffect(currentPosition, duration, isDragging, hasUncommittedSeek) {
        if (!isDragging) {
            sliderState.value = if (hasUncommittedSeek) dragProgress else interpolatedProgress.floatValue
        }
    }

    val hasVisibleProgress by remember { derivedStateOf { interpolatedProgress.floatValue > 0.005f } }
    val shouldShowWave = isPlaying && !isDragging && !hasUncommittedSeek && hasVisibleProgress
    val waveAmplitudeFactor by animateFloatAsState(
        targetValue = if (shouldShowWave) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "videoWaveAmplitude"
    )
    val thumbInteractionFraction by animateFloatAsState(
        targetValue = if (isDragging) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "videoThumbInteraction"
    )

    // Single frame-locked loop updates both interpolated progress and wave phase in Draw phase.
    LaunchedEffect(isPlaying, isDragging, hasUncommittedSeek, duration, playbackSpeed) {
        if (!isPlaying || isDragging || hasUncommittedSeek || duration <= 0L) return@LaunchedEffect
        var lastTimeNanos = withFrameNanos { it }
        while (true) {
            val nowNanos = withFrameNanos { it }
            val dt = ((nowNanos - lastTimeNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
            lastTimeNanos = nowNanos
            wavePhase.floatValue = advanceWavyPhase(wavePhase.floatValue, dt)
            val elapsedMs = (SystemClock.elapsedRealtime() - anchorRealtimeMs).coerceAtLeast(0L)
            interpolatedProgress.floatValue = interpolateScrubberProgress(
                anchorPositionMs = anchorPositionMs,
                elapsedSinceAnchorMs = elapsedMs,
                durationMs = duration,
                isPlaying = true,
                playbackSpeed = playbackSpeed,
            )
        }
    }

    val wavePath = remember { Path() }
    val primaryColor = colorScheme.primary
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(horizontal = VideoScrubberHorizontalInset)
        ) {
            val centerY = size.height / 2f
            val strokePx = 6.dp.toPx()
            val gapPx = 4.dp.toPx() * thumbInteractionFraction
            // Thumb morph: 8.dp circle when idle -> 24.dp-tall vertical pill when interacting
            val thumbWidthPx = 8.dp.toPx() + (5.dp.toPx() - 8.dp.toPx()) * thumbInteractionFraction
            val thumbHeightPx = 8.dp.toPx() + (24.dp.toPx() - 8.dp.toPx()) * thumbInteractionFraction
            val activeProgress = if (isDragging || hasUncommittedSeek) dragProgress else interpolatedProgress.floatValue
            val geom = computeVideoScrubberGeometry(
                progress = activeProgress,
                trackWidth = size.width,
                thumbWidth = thumbWidthPx,
                strokeWidth = strokePx,
                gap = gapPx,
            )

            if (geom.shouldDrawInactive) {
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(geom.inactiveStart, centerY),
                    end = Offset(size.width, centerY),
                    strokeWidth = strokePx,
                    cap = StrokeCap.Round
                )
            }

            if (geom.shouldDrawActive) {
                drawWavyActiveTrack(
                    activeEnd = geom.activeEnd,
                    centerY = centerY,
                    strokeWidth = strokePx,
                    amplitudePx = 3.dp.toPx() * waveAmplitudeFactor,
                    phase = wavePhase.floatValue,
                    color = primaryColor,
                    path = wavePath,
                )
            }

            drawRoundRect(
                color = primaryColor,
                topLeft = Offset(
                    x = geom.thumbLeft,
                    y = centerY - thumbHeightPx / 2f
                ),
                size = Size(thumbWidthPx, thumbHeightPx),
                cornerRadius = CornerRadius(thumbWidthPx / 2f, thumbWidthPx / 2f)
            )
        }

        Slider(
            state = sliderState,
            onValueChange = { value ->
                if (!isDragging) {
                    isDragging = true
                    onSeekingChanged(true)
                }
                pendingSeekPosition = (value * duration).toLong()
                val step = (value * 50f).roundToInt()
                if (step != lastHapticStep) {
                    lastHapticStep = step
                    haptic.performHapticFeedback(PrismHaptics.sliderTick)
                }
            },
            onValueChangeFinished = {
                hasUncommittedSeek = true
                anchorPositionMs = pendingSeekPosition
                anchorRealtimeMs = SystemClock.elapsedRealtime()
                interpolatedProgress.floatValue = if (duration > 0L) {
                    (pendingSeekPosition.toFloat() / duration.toFloat()).coerceIn(0f, 1f)
                } else 0f
                onSeek(pendingSeekPosition)
                isDragging = false
                lastHapticStep = -1
                onSeekingChanged(false)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = SliderDefaults.colors(
                thumbColor = Color.Transparent,
                activeTrackColor = Color.Transparent,
                inactiveTrackColor = Color.Transparent
            )
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = displayPosition.toFormattedTime(),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = Color.White
        )
        Text(
            text = duration.toFormattedTime(),
            style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
            color = Color.White
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun BottomControls(
    currentPositionFlow: StateFlow<Long>,
    duration: Long,
    onSeek: (Long) -> Unit,
    onSeekingChanged: (Boolean) -> Unit = {},
    playerState: VideoPlayerState,
    onSpeedChange: (Float) -> Unit,
    onSelectDecoderMode: (VideoDecoderMode) -> Unit,
    onSelectLibVlc: () -> Unit,
    onSpeedMenuExpandedChanged: (Boolean) -> Unit,
    onSubtitleClick: () -> Unit,
    onToggleMute: () -> Unit,
    onLock: () -> Unit,
    onPlaylistClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var speedMenuExpanded by remember { mutableStateOf(false) }
    var decoderMenuExpanded by remember { mutableStateOf(false) }

    val speedDisplay = if (playerState.playbackSpeed == playerState.playbackSpeed.toLong().toFloat()) {
        "${playerState.playbackSpeed.toInt()}\u00d7"
    } else {
        "${playerState.playbackSpeed}\u00d7"
    }
    val isSpeedActive = abs(playerState.playbackSpeed - 1.0f) > 0.01f
    val isVlcActive = playerState.isUsingLibVlc || playerState.decoderMode == VideoDecoderMode.LIBVLC
    val decoderBadge = when {
        isVlcActive -> "VLC"
        playerState.decoderMode == VideoDecoderMode.AUTO -> "AUTO"
        else -> "HW"
    }
    val hasActiveSub = playerState.subtitlesEnabled &&
        (playerState.selectedSubtitleUri != null || playerState.embeddedSubtitleTracks.any { it.isSelected })

    Column(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.18f),
                        Color.Black.copy(alpha = 0.50f),
                        Color.Black.copy(alpha = 0.78f)
                    )
                )
            )
            .windowInsetsPadding(
                WindowInsets.systemBars.union(WindowInsets.displayCutout)
                    .only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
            )
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 10.dp)
    ) {
        VideoScrubberAndTime(
            currentPositionFlow = currentPositionFlow,
            duration = duration,
            isPlaying = playerState.isPlaying,
            playbackSpeed = playerState.playbackSpeed,
            onSeek = onSeek,
            onSeekingChanged = onSeekingChanged,
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Uniform tonal action bar (mpvEx-inspired: Speed · Subtitles · Decoder | Mute · Lock · Playlist)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Speed pill
                Box {
                    Surface(
                        onClick = {
                            speedMenuExpanded = true
                            onSpeedMenuExpandedChanged(true)
                        },
                        shape = CircleShape,
                        color = if (isSpeedActive) colorScheme.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = speedDisplay,
                                style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSpeedActive) colorScheme.primary else Color.White
                            )
                        }
                    }
                    SpeedSelectionDropdownMenu(
                        expanded = speedMenuExpanded,
                        currentSpeed = playerState.playbackSpeed,
                        onDismiss = {
                            speedMenuExpanded = false
                            onSpeedMenuExpandedChanged(false)
                        },
                        onSpeedSelected = { speed ->
                            speedMenuExpanded = false
                            onSpeedMenuExpandedChanged(false)
                            onSpeedChange(speed)
                        }
                    )
                }

                // Decoder pill
                Box {
                    Surface(
                        onClick = {
                            decoderMenuExpanded = true
                            onSpeedMenuExpandedChanged(true)
                        },
                        shape = CircleShape,
                        color = if (isVlcActive) colorScheme.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                        modifier = Modifier.heightIn(min = 40.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = decoderBadge,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isVlcActive) colorScheme.primary else Color.White
                            )
                        }
                    }
                    DecoderModeDropdownMenu(
                        expanded = decoderMenuExpanded,
                        currentMode = playerState.decoderMode,
                        isUsingLibVlc = playerState.isUsingLibVlc,
                        onDismiss = {
                            decoderMenuExpanded = false
                            onSpeedMenuExpandedChanged(false)
                        },
                        onModeSelected = { mode ->
                            decoderMenuExpanded = false
                            onSpeedMenuExpandedChanged(false)
                            onSelectDecoderMode(mode)
                        },
                        onSelectLibVlc = {
                            decoderMenuExpanded = false
                            onSpeedMenuExpandedChanged(false)
                            onSelectLibVlc()
                        }
                    )
                }

                // Subtitles toggle button
                IconButton(
                    onClick = onSubtitleClick,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (hasActiveSub) colorScheme.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (playerState.subtitlesEnabled) Icons.Rounded.Subtitles else Icons.Rounded.SubtitlesOff,
                        contentDescription = "Audio & Subtitles",
                        tint = if (hasActiveSub) colorScheme.primary else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (playerState.playlist.size > 1) {
                    IconButton(
                        onClick = onPlaylistClick,
                        modifier = Modifier
                            .size(44.dp)
                            .background(Color.White.copy(alpha = 0.14f), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = "Playlist (${playerState.playlist.size})",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            if (playerState.isMuted) colorScheme.primary.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.14f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (playerState.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (playerState.isMuted) "Unmute Audio" else "Mute Audio",
                        tint = if (playerState.isMuted) colorScheme.primary else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                IconButton(
                    onClick = onLock,
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.14f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LockOpen,
                        contentDescription = stringResource(R.string.lock_controls),
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoPlaylistSheet(
    playlist: List<Uri>,
    currentIndex: Int,
    onItemClick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        VideoPlaylistContent(
            playlist = playlist,
            currentIndex = currentIndex,
            onItemClick = onItemClick,
            onDismiss = onDismiss
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VideoPlaylistContent(
    playlist: List<Uri>,
    currentIndex: Int,
    onItemClick: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(currentIndex) {
        if (playlist.isNotEmpty()) {
            listState.animateScrollToItem(currentIndex.coerceIn(0, playlist.lastIndex))
        }
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.VideoLibrary,
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Playlist (${playlist.size})",
                    style = MaterialTheme.typography.titleLargeEmphasized
                )
            }
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close"
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
        ) {
            itemsIndexed(playlist) { index, trackUri ->
                val isCurrentTrack = index == currentIndex
                val shape = segmentedCardShape(index, playlist.size)
                val interactionSource = remember { MutableInteractionSource() }
                val trackName = trackUri.lastPathSegment
                    ?.substringAfterLast('/')
                    ?: "Video ${index + 1}"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pressMorphClip(interactionSource, shape)
                        .clipSegmented(shape)
                        .background(
                            if (isCurrentTrack) colorScheme.secondaryContainer
                            else colorScheme.surfaceContainerHigh
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = androidx.compose.material3.ripple(),
                            onClick = { onItemClick(index) }
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isCurrentTrack) {
                            Icon(
                                imageVector = Icons.Default.Movie,
                                contentDescription = null,
                                tint = colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Text(
                                text = "${index + 1}",
                                color = colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = trackName,
                        color = if (isCurrentTrack) colorScheme.onSecondaryContainer else colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isCurrentTrack) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VideoSubtitleSheet(
    state: VideoPlayerState,
    onToggleSubtitles: (Boolean) -> Unit,
    onSelectSubtitle: (SubtitleItem?) -> Unit,
    onBrowseExternalSubtitle: () -> Unit,
    onChangeTextSize: (Float) -> Unit,
    onSelectAudioTrack: (MediaTrackOption) -> Unit,
    onSelectEmbeddedSubtitle: (MediaTrackOption) -> Unit,
    onChangeSubtitleDelay: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ) {
        VideoSubtitleContent(
            state = state,
            onToggleSubtitles = onToggleSubtitles,
            onSelectSubtitle = onSelectSubtitle,
            onBrowseExternalSubtitle = onBrowseExternalSubtitle,
            onChangeTextSize = onChangeTextSize,
            onSelectAudioTrack = onSelectAudioTrack,
            onSelectEmbeddedSubtitle = onSelectEmbeddedSubtitle,
            onChangeSubtitleDelay = onChangeSubtitleDelay,
            onDismiss = onDismiss
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun VideoSubtitleContent(
    state: VideoPlayerState,
    onToggleSubtitles: (Boolean) -> Unit,
    onSelectSubtitle: (SubtitleItem?) -> Unit,
    onBrowseExternalSubtitle: () -> Unit,
    onChangeTextSize: (Float) -> Unit,
    onSelectAudioTrack: (MediaTrackOption) -> Unit,
    onSelectEmbeddedSubtitle: (MediaTrackOption) -> Unit,
    onChangeSubtitleDelay: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val embeddedSelected = state.subtitlesEnabled && state.selectedSubtitleUri == null &&
        state.embeddedSubtitleTracks.any { it.isSelected }
    val textSizes = listOf(
        "Small" to 16f,
        "Normal" to 20f,
        "Large" to 24f,
        "Extra Large" to 30f
    )
    run {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Subtitles,
                        contentDescription = null,
                        tint = colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Audio & Subtitles",
                            style = MaterialTheme.typography.titleLargeEmphasized
                        )
                        Text(
                            text = if (state.availableSubtitles.isEmpty())
                                "No subtitle files found in current folder"
                            else
                                "${state.availableSubtitles.size} subtitle file(s) in current folder",
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = state.subtitlesEnabled,
                        onCheckedChange = onToggleSubtitles
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close"
                        )
                    }
                }
            }

            HorizontalDivider(
                color = colorScheme.onSurface.copy(alpha = 0.1f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Text(
                    text = "Subtitle Text Size",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                val sizeToggleColors = ToggleButtonDefaults.colors(
                    containerColor = colorScheme.surfaceContainerHigh,
                    contentColor = colorScheme.onSurfaceVariant,
                    checkedContainerColor = colorScheme.secondaryContainer,
                    checkedContentColor = colorScheme.onSecondaryContainer
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    textSizes.forEachIndexed { index, (label, sizeSp) ->
                        val shapes = when (index) {
                            0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                            textSizes.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                            else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                        }
                        ToggleButton(
                            checked = state.subtitleTextSizeSp == sizeSp,
                            onCheckedChange = { if (it) onChangeTextSize(sizeSp) },
                            shapes = shapes,
                            colors = sizeToggleColors,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 38.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (state.subtitlesEnabled && state.selectedSubtitleUri != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    val delay = state.subtitleDelayMs
                    Text(
                        text = "Subtitle Timing: " + when {
                            delay == 0L -> "in sync"
                            delay > 0 -> "%.1f s later".format(delay / 1000f)
                            else -> "%.1f s earlier".format(-delay / 1000f)
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("−1 s" to -1000L, "−0.1 s" to -100L, "+0.1 s" to 100L, "+1 s" to 1000L).forEach { (label, step) ->
                            FilterChip(
                                selected = false,
                                onClick = { onChangeSubtitleDelay(delay + step) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                        if (delay != 0L) {
                            FilterChip(
                                selected = true,
                                onClick = { onChangeSubtitleDelay(0L) },
                                label = { Text("Reset", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
            }

            if (state.audioTracks.size > 1) {
                Text(
                    text = "Audio Track",
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 16.dp, top = 8.dp, bottom = 2.dp)
                )
                state.audioTracks.forEach { track ->
                    TrackOptionRow(
                        label = track.label,
                        selected = track.isSelected,
                        icon = Icons.Rounded.Audiotrack,
                        onClick = { onSelectAudioTrack(track) }
                    )
                }
                HorizontalDivider(color = colorScheme.onSurface.copy(alpha = 0.1f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onBrowseExternalSubtitle,
                    shape = CircleShape,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Select Subtitle File from Storage (.srt, .vtt, .ass)")
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                item {
                    val isOff = !state.subtitlesEnabled || (state.selectedSubtitleUri == null && !embeddedSelected)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSubtitle(null) }
                            .background(
                                if (isOff) colorScheme.primary.copy(alpha = 0.12f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SubtitlesOff,
                            contentDescription = null,
                            tint = if (isOff) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "Off (Disable Subtitles)",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isOff) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isOff) colorScheme.primary else colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        if (isOff) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                itemsIndexed(state.embeddedSubtitleTracks) { _, track ->
                    TrackOptionRow(
                        label = "Embedded: ${track.label}",
                        selected = embeddedSelected && track.isSelected,
                        icon = Icons.Rounded.ClosedCaption,
                        onClick = { onSelectEmbeddedSubtitle(track) }
                    )
                }

                itemsIndexed(state.availableSubtitles) { _, subItem ->
                    val isSelected = state.subtitlesEnabled && state.selectedSubtitleUri == subItem.uri
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectSubtitle(subItem) }
                            .background(
                                if (isSelected) colorScheme.primary.copy(alpha = 0.15f)
                                else Color.Transparent
                            )
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Subtitles,
                            contentDescription = null,
                            tint = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = subItem.name,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = if (isSelected) colorScheme.primary else colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (subItem.isAutoMatched) {
                                Text(
                                    text = "Auto-matched with video filename",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorScheme.primary
                                )
                            }
                        }
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TrackOptionRow(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val shape = segmentedCardShape(0, 1, outerRadius = 12.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp)
            .pressMorphClip(interactionSource, shape)
            .clipSegmented(shape)
            .background(if (selected) colorScheme.secondaryContainer else colorScheme.surfaceContainerHigh)
            .clickable(
                interactionSource = interactionSource,
                indication = androidx.compose.material3.ripple(),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            color = if (selected) colorScheme.onSecondaryContainer else colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = colorScheme.onSecondaryContainer,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
