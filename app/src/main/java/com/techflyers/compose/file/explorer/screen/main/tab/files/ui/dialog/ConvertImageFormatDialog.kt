package com.techflyers.compose.file.explorer.screen.main.tab.files.ui.dialog

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Transform
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import com.techflyers.compose.file.explorer.common.ui.ExpressiveSliderRow
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.ContentHolder
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import com.techflyers.compose.file.explorer.screen.viewer.image.magick.MagickDownloadDialog
import com.techflyers.compose.file.explorer.screen.viewer.image.magick.MagickEngine
import com.techflyers.compose.file.explorer.screen.viewer.pdf.operations.PdfOperations
import com.techflyers.compose.file.explorer.screen.viewer.pdf.operations.TargetImageFormat
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun ConvertImageFormatDialog(
    show: Boolean,
    targetFiles: List<ContentHolder>,
    tab: FilesTab? = null,
    onSuccess: ((List<File>) -> Unit)? = null,
    onDismissRequest: () -> Unit
) {
    if (!show) return

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val localFiles = remember(targetFiles) {
        targetFiles.filterIsInstance<LocalFileHolder>().map { it.file }
    }

    var selectedExtension by remember { mutableStateOf(TargetImageFormat.PNG.extension) }
    var quality by remember { mutableFloatStateOf(90f) }
    var isProcessing by remember { mutableStateOf(false) }
    var progress by remember { mutableFloatStateOf(0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showMagickDialog by remember { mutableStateOf(false) }
    var magickReason by remember { mutableStateOf<String?>(null) }

    val extendedFormats = remember { listOf("tiff", "bmp", "gif", "tga", "jp2", "ico", "psd", "qoi") }
    val isBatch = localFiles.size > 1

    fun startConversion() {
        if (localFiles.isEmpty()) return
        isProcessing = true
        progress = 0f
        errorMessage = null

        scope.launch {
            val convertedFiles = mutableListOf<File>()
            var count = 0
            var needsMagickMsg: String? = null
            var lastError: String? = null

            for (src in localFiles) {
                val parent = src.parentFile ?: continue
                val baseName = src.nameWithoutExtension
                var targetFile = File(parent, "$baseName.$selectedExtension")
                if (targetFile.absolutePath == src.absolutePath) {
                    targetFile = File(parent, "${baseName}_converted.$selectedExtension")
                }

                val res = PdfOperations.convertImageFormatAny(
                    context = context,
                    sourceFile = src,
                    destinationFile = targetFile,
                    targetExtension = selectedExtension,
                    quality = quality.toInt()
                )
                if (res.success && targetFile.exists()) {
                    convertedFiles.add(targetFile)
                } else if (res.requiresMagickEngine) {
                    needsMagickMsg = res.message
                    break
                } else if (!res.message.isNullOrBlank()) {
                    lastError = res.message
                }
                count++
                progress = count.toFloat() / localFiles.size
            }

            isProcessing = false
            if (needsMagickMsg != null) {
                magickReason = needsMagickMsg
                showMagickDialog = true
            } else if (convertedFiles.isNotEmpty()) {
                val upperExt = selectedExtension.uppercase()
                Toast.makeText(
                    context,
                    if (isBatch) "Converted ${convertedFiles.size} images to $upperExt"
                    else "Saved as ${convertedFiles.first().name}",
                    Toast.LENGTH_SHORT
                ).show()
                tab?.unselectAllFiles()
                tab?.reloadFiles()
                onSuccess?.invoke(convertedFiles)
                onDismissRequest()
            } else {
                errorMessage = lastError ?: "Failed to convert image(s)"
            }
        }
    }

    if (showMagickDialog) {
        MagickDownloadDialog(
            errorSummary = magickReason,
            onInstalledReady = {
                showMagickDialog = false
                startConversion()
            },
            onDismiss = {
                showMagickDialog = false
            }
        )
    }

    AlertDialog(
        onDismissRequest = { if (!isProcessing) onDismissRequest() },
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Transform,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = if (isBatch) "Batch Convert Images" else "Convert Image Format",
                style = MaterialTheme.typography.headlineSmallEmphasized
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = if (isBatch) "Convert ${localFiles.size} images to a different format:" else "Convert ${localFiles.firstOrNull()?.name ?: "image"} to:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                if (isProcessing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape)
                        )
                        Text(
                            text = "Converting images… ${(progress * 100).toInt()}%",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum"
                            )
                        )
                    }
                } else {
                    // Built-in format selection using connected M3E ButtonGroup
                    val formats = TargetImageFormat.entries
                    val toggleColors = ToggleButtonDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        checkedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                        checkedContentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        formats.forEachIndexed { index, fmt ->
                            val selected = selectedExtension == fmt.extension
                            val shapes = when (index) {
                                0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                                formats.lastIndex -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                                else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                            }
                            ToggleButton(
                                checked = selected,
                                onCheckedChange = { checked ->
                                    if (checked) selectedExtension = fmt.extension
                                },
                                shapes = shapes,
                                colors = toggleColors,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 42.dp)
                            ) {
                                Text(
                                    text = fmt.name,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Extended / ImageMagick formats
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Extended SW formats (ImageMagick)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            extendedFormats.forEach { ext ->
                                FilterChip(
                                    selected = selectedExtension == ext,
                                    onClick = { selectedExtension = ext },
                                    label = { Text(ext.uppercase()) }
                                )
                            }
                        }
                    }

                    if (MagickEngine.requiresMagickForSaving(selectedExtension) &&
                        !MagickEngine.isEngineAvailable(context)
                    ) {
                        Text(
                            text = if (com.techflyers.compose.file.explorer.BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) {
                                "${selectedExtension.uppercase()} uses the on-demand ImageMagick SW engine when converting."
                            } else {
                                "${selectedExtension.uppercase()} uses the ImageMagick companion plugin when converting."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    // Quality slider for lossy formats
                    if (selectedExtension !in setOf("png", "bmp", "ico", "tiff", "tga", "qoi")) {
                        ExpressiveSliderRow(
                            label = "Quality",
                            value = quality,
                            onValueChange = { quality = it },
                            valueRange = 20f..100f,
                            valueLabel = "${quality.toInt()}%",
                            steps = 16,
                            stepSize = 5f,
                            showSteppers = true
                        )
                    }

                    if (errorMessage != null) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!isProcessing) {
                Button(
                    onClick = { startConversion() },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Convert")
                }
            }
        },
        dismissButton = {
            if (!isProcessing) {
                OutlinedButton(
                    onClick = onDismissRequest,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Cancel")
                }
            }
        }
    )
}
