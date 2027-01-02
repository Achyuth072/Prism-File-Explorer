package com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.techflyers.compose.file.explorer.common.ui.SegmentedPicker
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import com.techflyers.compose.file.explorer.common.ui.PrismHaptics
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.showMsg
import com.techflyers.compose.file.explorer.common.toFormattedSize
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip
import com.techflyers.compose.file.explorer.screen.main.tab.files.service.FolderLockStore
import com.techflyers.compose.file.explorer.screen.main.tab.files.service.FolderLockType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MAX_PIN_LENGTH = 8
private const val MIN_VISIBLE_PIN_DOTS = 4

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FolderLockDialog(
    path: String,
    mode: FolderLockDialogMode,
    onUnlocked: () -> Unit,
    onDismiss: () -> Unit
) {
    val prefs = globalClass.preferencesManager
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val lock = remember(path) { FolderLockStore.matchingLock(path) }
    var usePattern by remember {
        mutableStateOf(lock?.type == FolderLockType.PATTERN || mode == FolderLockDialogMode.CREATE)
    }
    var pin by remember { mutableStateOf("") }
    var pattern by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }

    var folderSizeBytes by remember(path) { mutableLongStateOf(lock?.folderSizeBytes ?: 0L) }
    var isCalculatingSize by remember(path) { mutableStateOf(mode == FolderLockDialogMode.CREATE && path.isNotBlank()) }
    var encryptFolder by remember(path) {
        mutableStateOf(lock?.isEncrypted ?: prefs.encryptLockedFolders)
    }
    var autoEncryptedTriggered by remember(path) {
        mutableStateOf(lock?.autoEncryptedBySize == true)
    }

    LaunchedEffect(path, mode) {
        if (path.isNotBlank() && mode == FolderLockDialogMode.CREATE) {
            isCalculatingSize = true
            val computed = withContext(Dispatchers.IO) {
                FolderLockStore.calculateFolderSize(path)
            }
            folderSizeBytes = computed
            isCalculatingSize = false
            if (FolderLockStore.shouldAutoEncrypt(computed)) {
                encryptFolder = true
                autoEncryptedTriggered = true
            }
        }
    }

    val showingPatternPad = usePattern && (
        mode == FolderLockDialogMode.CREATE ||
            mode == FolderLockDialogMode.RESET_CONFIRM ||
            lock?.type == FolderLockType.PATTERN
        )

    fun submitSecret() {
        val secret = if (showingPatternPad) pattern else pin
        if (secret.isBlank()) {
            haptics.performHapticFeedback(PrismHaptics.reject)
            error = true
            return
        }
        isProcessing = true
        error = false
        scope.launch {
            when (mode) {
                FolderLockDialogMode.CREATE -> {
                    val entry = withContext(Dispatchers.IO) {
                        FolderLockStore.lock(
                            path = path,
                            secret = secret,
                            type = if (usePattern) FolderLockType.PATTERN else FolderLockType.PIN,
                            encryptContents = encryptFolder,
                            precomputedSizeBytes = folderSizeBytes
                        )
                    }
                    isProcessing = false
                    haptics.performHapticFeedback(PrismHaptics.confirm)
                    showMsg(
                        if (entry.isEncrypted) {
                            "Folder locked & AES-256 encrypted (${entry.encryptedFileCount} files protected)"
                        } else {
                            "Folder locked"
                        }
                    )
                    onUnlocked()
                }
                FolderLockDialogMode.UNLOCK -> {
                    val ok = withContext(Dispatchers.IO) {
                        FolderLockStore.unlock(path, secret)
                    }
                    isProcessing = false
                    if (ok) {
                        haptics.performHapticFeedback(PrismHaptics.confirm)
                        onUnlocked()
                    } else {
                        haptics.performHapticFeedback(PrismHaptics.reject)
                        error = true
                    }
                }
                FolderLockDialogMode.REMOVE -> {
                    val ok = withContext(Dispatchers.IO) {
                        if (FolderLockStore.unlock(path, secret)) {
                            FolderLockStore.remove(path, secret)
                            true
                        } else {
                            false
                        }
                    }
                    isProcessing = false
                    if (ok) {
                        haptics.performHapticFeedback(PrismHaptics.confirm)
                        showMsg("Folder lock removed and contents decrypted")
                        onUnlocked()
                    } else {
                        haptics.performHapticFeedback(PrismHaptics.reject)
                        error = true
                    }
                }
                FolderLockDialogMode.RESET_CONFIRM -> {
                    val ok = withContext(Dispatchers.IO) {
                        if (FolderLockStore.verifyAnyLock(secret)) {
                            FolderLockStore.reset(secret)
                            true
                        } else {
                            false
                        }
                    }
                    isProcessing = false
                    if (ok) {
                        haptics.performHapticFeedback(PrismHaptics.confirm)
                        onUnlocked()
                    } else {
                        haptics.performHapticFeedback(PrismHaptics.reject)
                        error = true
                    }
                }
            }
        }
    }

    BottomSheetDialog(
        onDismissRequest = { if (!isProcessing) onDismiss() },
        preventSwipeDismiss = isProcessing,
        skipPartiallyExpanded = true
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (encryptFolder || lock?.isEncrypted == true) {
                            Icons.Rounded.EnhancedEncryption
                        } else {
                            Icons.Rounded.Lock
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                SheetTitle(
                    text = when (mode) {
                        FolderLockDialogMode.UNLOCK -> stringResource(R.string.unlock_folder)
                        FolderLockDialogMode.CREATE -> stringResource(R.string.lock_folder)
                        FolderLockDialogMode.RESET_CONFIRM -> stringResource(R.string.reset_folder_locks)
                        FolderLockDialogMode.REMOVE -> stringResource(R.string.remove_folder_lock)
                    }
                )
            }

            // Folder Access & Encryption Status Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Security,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when (mode) {
                                FolderLockDialogMode.CREATE -> {
                                    val sizeLabel = if (isCalculatingSize) "Calculating size…" else folderSizeBytes.toFormattedSize()
                                    "Folder Size: $sizeLabel"
                                }
                                FolderLockDialogMode.RESET_CONFIRM -> FolderLockStore.getStatusSummary()
                                else -> FolderLockStore.getDetailedFolderSecurityStatus(path)
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (mode == FolderLockDialogMode.CREATE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Encrypt folder contents (AES-256)",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = if (autoEncryptedTriggered) {
                                        "Auto-enabled because folder size is ≥ 100 MB. Prevents other apps from accessing contents."
                                    } else if (encryptFolder) {
                                        "Contents will be encrypted so other apps cannot access them."
                                    } else {
                                        "PIN/Pattern lock inside Prism only (files remain accessible to other apps)."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    color = if (autoEncryptedTriggered) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = encryptFolder,
                                onCheckedChange = {
                                    encryptFolder = it
                                    if (!it) autoEncryptedTriggered = false
                                }
                            )
                        }
                    } else if (lock != null) {
                        Text(
                            text = if (lock.isEncrypted) {
                                "This folder is AES-256 encrypted. Unlocking decrypts its files for access."
                            } else {
                                "This folder is protected by a Prism ${lock.type.name} lock."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (mode == FolderLockDialogMode.CREATE || mode == FolderLockDialogMode.RESET_CONFIRM) {
                val pinLabel = stringResource(R.string.pin)
                val patternLabel = stringResource(R.string.pattern)
                SegmentedPicker(
                    items = listOf(false, true),
                    selected = usePattern,
                    onSelect = {
                        usePattern = it
                        error = false
                    },
                    label = { isPattern -> if (isPattern) patternLabel else pinLabel },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (isProcessing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    LoadingIndicator(modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (mode == FolderLockDialogMode.CREATE) {
                            "Encrypting & locking folder…"
                        } else {
                            "Decrypting & unlocking folder…"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else if (showingPatternPad) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    PatternPad(pattern) { index ->
                        if (!pattern.contains(index.toString())) {
                            pattern += index.toString()
                            error = false
                        }
                    }
                    TextButton(
                        onClick = {
                            pattern = ""
                            error = false
                        },
                        enabled = pattern.isNotEmpty(),
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(stringResource(R.string.clear))
                    }
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    PinDotsIndicator(
                        length = pin.length,
                        isError = error
                    )
                    FolderLockPinKeypad(
                        onKeyPress = { digit ->
                            if (pin.length < MAX_PIN_LENGTH) {
                                pin += digit
                                error = false
                            }
                        },
                        onBackspace = {
                            if (pin.isNotEmpty()) {
                                pin = pin.dropLast(1)
                                error = false
                            }
                        },
                        onClear = {
                            pin = ""
                            error = false
                        }
                    )
                }
            }

            if (error) {
                Text(
                    text = stringResource(R.string.incorrect_pin_or_pattern),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    enabled = !isProcessing,
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(android.R.string.cancel))
                }
                Button(
                    enabled = !isProcessing,
                    onClick = ::submitSecret,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            }
        }
    }
}

enum class FolderLockDialogMode { UNLOCK, CREATE, RESET_CONFIRM, REMOVE }

@Composable
private fun PinDotsIndicator(
    length: Int,
    isError: Boolean
) {
    val dotCount = maxOf(MIN_VISIBLE_PIN_DOTS, length).coerceAtMost(MAX_PIN_LENGTH)
    val filledColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
    val emptyFill = MaterialTheme.colorScheme.surfaceContainerHighest
    val emptyBorder = if (isError) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outline

    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier.semantics {
            contentDescription = "$length of $MAX_PIN_LENGTH PIN digits entered"
        }
    ) {
        Row(
            modifier = Modifier
                .height(44.dp)
                .padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (index in 0 until dotCount) {
                val filled = index < length
                val dotColor by animateColorAsState(
                    targetValue = if (filled) filledColor else emptyFill,
                    label = "pinDotColor"
                )
                Canvas(modifier = Modifier.size(14.dp)) {
                    drawCircle(color = dotColor)
                    if (!filled) {
                        drawCircle(
                            color = emptyBorder,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderLockPinKeypad(
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit
) {
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("C", "0", "DEL")
    )
    val clearLabel = stringResource(R.string.clear)
    val deleteLabel = stringResource(R.string.delete)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 300.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    when (key) {
                        "C" -> NumpadKey(
                            label = "C",
                            contentDescription = clearLabel,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            pressedContainerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            pressedContentColor = MaterialTheme.colorScheme.onSecondary,
                            onClick = onClear,
                            modifier = Modifier.weight(1f)
                        )
                        "DEL" -> NumpadKey(
                            icon = Icons.AutoMirrored.Rounded.Backspace,
                            contentDescription = deleteLabel,
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            pressedContainerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer,
                            pressedContentColor = MaterialTheme.colorScheme.onError,
                            onClick = onBackspace,
                            modifier = Modifier.weight(1f)
                        )
                        else -> NumpadKey(
                            label = key,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            pressedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            pressedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            onClick = { onKeyPress(key) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun NumpadKey(
    onClick: () -> Unit,
    containerColor: Color,
    pressedContainerColor: Color,
    contentColor: Color,
    pressedContentColor: Color,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null
) {
    val haptics = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressProgress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "numpadPressProgress"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isPressed) pressedContainerColor else containerColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "numpadBgColor"
    )
    val fgColor by animateColorAsState(
        targetValue = if (isPressed) pressedContentColor else contentColor,
        animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
        label = "numpadFgColor"
    )

    Box(
        modifier = modifier
            .height(58.dp)
            .pressMorphClip(
                interactionSource = interactionSource,
                defaultRadius = 100.dp,
                pressedRadius = 18.dp
            )
            .background(bgColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptics.performHapticFeedback(PrismHaptics.tick)
                    onClick()
                }
            )
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else {
                    Modifier
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fgColor,
                modifier = Modifier.size(22.dp)
            )
        } else if (label != null) {
            val weight = lerp(500f, 800f, pressProgress).toInt().coerceIn(100, 900)
            val fontSizeSp = lerp(22f, 25f, pressProgress).sp
            Text(
                text = label,
                style = MaterialTheme.typography.headlineSmallEmphasized.copy(
                    fontSize = fontSizeSp,
                    fontWeight = FontWeight(weight),
                    fontFeatureSettings = "tnum"
                ),
                color = fgColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PatternPad(current: String, onDot: (Int) -> Unit) {
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val idleRing = MaterialTheme.colorScheme.outline
    val idleCore = MaterialTheme.colorScheme.onSurfaceVariant
    var finger by remember { mutableStateOf<Offset?>(null) }
    val addDot by rememberUpdatedState(onDot)
    // Swipe across dots (or tap them); the pattern is the same digit string as before, so old locks still match.
    Canvas(
        modifier = Modifier
            .size(208.dp)
            .pointerInput(Unit) {
                val cell = size.width / 3f
                fun dotAt(p: Offset): Int? {
                    val c = (p.x / cell).toInt()
                    val r = (p.y / cell).toInt()
                    if (c !in 0..2 || r !in 0..2) return null
                    val center = Offset((c + 0.5f) * cell, (r + 0.5f) * cell)
                    return if ((p - center).getDistance() <= cell * 0.4f) r * 3 + c else null
                }
                awaitEachGesture {
                    val down = awaitFirstDown()
                    down.consume()
                    finger = down.position
                    dotAt(down.position)?.let(addDot)
                    while (true) {
                        val change = awaitPointerEvent().changes.firstOrNull() ?: break
                        if (!change.pressed) break
                        change.consume()
                        finger = change.position
                        dotAt(change.position)?.let(addDot)
                    }
                    finger = null
                }
            }
    ) {
        val cell = size.width / 3f
        fun center(i: Int) = Offset((i % 3 + 0.5f) * cell, (i / 3 + 0.5f) * cell)
        val seq = current.mapNotNull { it.digitToIntOrNull() }
        val stroke = 6.dp.toPx()
        seq.zipWithNext().forEach { (a, b) -> drawLine(primary, center(a), center(b), stroke, StrokeCap.Round) }
        val tip = finger
        if (tip != null && seq.isNotEmpty()) drawLine(primary.copy(alpha = 0.5f), center(seq.last()), tip, stroke, StrokeCap.Round)
        for (i in 0..8) {
            val c = center(i)
            if (i in seq) {
                drawCircle(color = primaryContainer, radius = cell * 0.25f, center = c)
                drawCircle(color = primary, radius = cell * 0.13f, center = c)
            } else {
                drawCircle(
                    color = idleRing,
                    radius = cell * 0.22f,
                    center = c,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = idleCore,
                    radius = cell * 0.08f,
                    center = c
                )
            }
        }
    }
}
