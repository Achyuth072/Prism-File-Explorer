package com.techflyers.compose.file.explorer.screen.preferences.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material.icons.rounded.ViewInAr
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.BuildConfig
import com.techflyers.compose.file.explorer.common.toFormattedSize
import com.techflyers.compose.file.explorer.engine.OnDemandEngineController
import com.techflyers.compose.file.explorer.engine.OnDemandEngineState
import com.techflyers.compose.file.explorer.office.OfficeEngine
import com.techflyers.compose.file.explorer.office.OfficeEngineState
import com.techflyers.compose.file.explorer.plugin.HostPluginRegistry
import com.techflyers.compose.file.explorer.plugin.PluginInstallDialog
import com.techflyers.compose.file.explorer.screen.viewer.image.magick.MagickDownloadDialog
import com.techflyers.compose.file.explorer.screen.viewer.image.magick.MagickEngine
import com.techflyers.compose.file.explorer.screen.viewer.latex.engine.TectonicDownloadDialog
import com.techflyers.compose.file.explorer.screen.viewer.latex.engine.TectonicEngine
import com.techflyers.compose.file.explorer.screen.viewer.media.vlc.LibVlcDownloadDialog
import com.techflyers.compose.file.explorer.screen.viewer.media.vlc.VlcEngine
import com.techflyers.compose.file.explorer.screen.viewer.model3d.engine.FilamentEngine
import com.techflyers.prism.plugin.api.PrismPlugin

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PluginsEnginesContainer() {
    val prefs = globalClass.preferencesManager
    val context = LocalContext.current

    val searchQuery = LocalPreferenceSearchQuery.current.trim()
    val isSearching = searchQuery.isNotEmpty()
    val inheritedMatch = LocalContainerSearchMatch.current

    val pluginsItemsMatch = matchesPreferenceQuery(
        searchQuery,
        "Prism LaTeX Plugin",
        "Prism ImageMagick Plugin",
        "Prism LibVLC Plugin",
        "Prism Office Plugin",
        "plugin",
        "certificate",
        "verified",
    )
    val pluginsTitleMatches = matchesPreferenceQuery(searchQuery, "Companion Plugins")
    val showPluginsCard = !isSearching || inheritedMatch || pluginsItemsMatch || pluginsTitleMatches
    val expandPluginsCard = isSearching && !inheritedMatch && pluginsTitleMatches && !pluginsItemsMatch

    val enginesTitle = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) {
        "On-Demand Engines"
    } else {
        "Engines & Fallbacks"
    }
    val enginesItemsMatch = matchesPreferenceQuery(
        searchQuery,
        "LibreOffice Document Engine",
        if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) "Reset LibreOffice Engine" else null,
        "LibVLC Engine",
        "LibVLC on HW Decoder Error",
        "Filament 3D Engine (Bundled)",
        "Tectonic LaTeX Engine",
        "ImageMagick Engine",
        "ImageMagick on Decode/Save Error",
        "decoder",
        "fallback",
    )
    val enginesTitleMatches = matchesPreferenceQuery(searchQuery, enginesTitle)
    val showEnginesCard = !isSearching || inheritedMatch || enginesItemsMatch || enginesTitleMatches
    val expandEnginesCard = isSearching && !inheritedMatch && enginesTitleMatches && !enginesItemsMatch

    if (showPluginsCard) Container(
        sectionId = "plugins_engines",
        title = "Companion Plugins",
        icon = Icons.Rounded.Extension,
        expandSearchMatch = expandPluginsCard,
    ) {
        CompanionPluginsPreferenceSection()
    }

    if (showEnginesCard) Container(
        sectionId = "plugins_engines",
        title = enginesTitle,
        icon = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) {
            Icons.Rounded.CloudDownload
        } else {
            Icons.Rounded.Build
        },
        expandSearchMatch = expandEnginesCard,
    ) {
        if (!BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) {
            var showOfficePluginDialog by remember { mutableStateOf(false) }
            PreferenceItem(
                label = "LibreOffice Document Engine",
                supportingText = "Available as the separate Prism Office Plugin on ${HostPluginRegistry.distribution.storeDisplayName}",
                icon = Icons.Rounded.Extension,
                onClick = { showOfficePluginDialog = true }
            )
            if (showOfficePluginDialog) {
                PluginInstallDialog(
                    plugin = PrismPlugin.OFFICE,
                    icon = Icons.Rounded.Description,
                    onDismiss = { showOfficePluginDialog = false }
                )
            }
        } else {
            val installer = remember(context) { OfficeEngine.installer(context) }
            val engineState by installer.state.collectAsState()
            var showResetEngineConfirm by remember { mutableStateOf(false) }
            val engineStatusText = when (val st = engineState) {
                is OfficeEngineState.Installed ->
                    "Installed (v${st.version} • ${st.sizeBytes.toFormattedSize()}) — Tap to reset or remove"
                is OfficeEngineState.Downloading -> {
                    val pct = if (st.total > 0) ((st.downloaded * 100) / st.total).toInt() else 0
                    if (st.waitingForNetwork) "Waiting for network… (Tap to cancel/reset)"
                    else "Downloading ($pct%) — Tap to cancel/reset"
                }
                is OfficeEngineState.Installing ->
                    "Installing engine… (Tap to cancel/reset)"
                is OfficeEngineState.Failed ->
                    "Failed: ${st.message} — Tap to reset or retry"
                is OfficeEngineState.Unsupported ->
                    "Not supported on this device architecture"
                else ->
                    "Not installed — Tap to download (~45 MB) or reset state"
            }

            PreferenceItem(
                label = "LibreOffice Document Engine",
                supportingText = engineStatusText,
                icon = if (engineState is OfficeEngineState.NotInstalled) Icons.Rounded.CloudDownload else Icons.Rounded.Build,
                onClick = {
                    when (engineState) {
                        is OfficeEngineState.NotInstalled, is OfficeEngineState.Failed -> {
                            installer.install()
                            globalClass.showMsg("Started LibreOffice engine download")
                        }
                        else -> {
                            showResetEngineConfirm = true
                        }
                    }
                }
            )

            PreferenceDivider()

            PreferenceItem(
                label = "Reset LibreOffice Engine",
                supportingText = "Cancel stuck downloads, clear cached engine files, and restore the viewer prompt",
                icon = Icons.Rounded.RestartAlt,
                onClick = { showResetEngineConfirm = true }
            )

            if (showResetEngineConfirm) {
                AlertDialog(
                    onDismissRequest = { showResetEngineConfirm = false },
                    shape = MaterialTheme.shapes.largeIncreased,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    icon = {
                        Icon(
                            imageVector = Icons.Rounded.RestartAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error
                        )
                    },
                    title = {
                        Text(
                            text = "Reset LibreOffice Engine?",
                            style = MaterialTheme.typography.headlineSmallEmphasized
                        )
                    },
                    text = {
                        Text(
                            text = "This will cancel any active or stuck LibreOffice download, remove partial or installed engine files and conversion cache, and restore the prompt to choose between LibreOffice and the built-in viewer.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showResetEngineConfirm = false
                                OfficeEngine.resetEngine(context)
                                globalClass.showMsg("LibreOffice engine reset successfully")
                            },
                            shapes = ButtonDefaults.shapes(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = MaterialTheme.colorScheme.onError
                            )
                        ) {
                            Text("Reset")
                        }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showResetEngineConfirm = false },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(android.R.string.cancel))
                        }
                    }
                )
            }
        }

        PreferenceDivider()

        OnDemandEnginePreferenceItem(
            controller = VlcEngine,
            baseLabel = "LibVLC Engine",
            shortDescription = "Software decoder for unsupported HW codecs",
            removeDialogTitle = "Remove LibVLC Engine?",
            removeDialogMessage = "Removes downloaded LibVLC native libraries from app storage. Hardware Media3 playback remains intact.",
            icon = Icons.Rounded.VideoSettings,
            companionPlugin = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) null else PrismPlugin.VLC,
            installDialogContent = { onClose ->
                LibVlcDownloadDialog(onInstalledReady = onClose, onDismiss = onClose)
            }
        )

        PreferenceDivider()

        val vlcPolicyChoices = listOf(
            "Ask to download / switch when HW decoder errors",
            "Auto-switch to LibVLC when installed",
            "Manual only"
        )
        val currentVlcPolicy = prefs.libVlcFallbackPolicy.coerceIn(0, vlcPolicyChoices.lastIndex)
        PreferenceItem(
            label = "LibVLC on HW Decoder Error",
            supportingText = vlcPolicyChoices[currentVlcPolicy],
            icon = Icons.Rounded.VideoSettings,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "LibVLC on HW Decoder Error",
                    description = "Choose what Prism does when MediaCodec hardware decoding errors on audio or video.",
                    choices = vlcPolicyChoices,
                    selectedChoice = currentVlcPolicy,
                    onSelect = { idx -> prefs.libVlcFallbackPolicy = idx }
                )
            }
        )

        PreferenceDivider()

        PreferenceItem(
            label = "Filament 3D Engine (Bundled)",
            supportingText = "Built-in PBR 3D renderer v${FilamentEngine.VERSION} for GLB, glTF, OBJ, STL, PLY, 3MF",
            icon = Icons.Rounded.ViewInAr,
            onClick = {}
        )

        PreferenceDivider()

        OnDemandEnginePreferenceItem(
            controller = TectonicEngine,
            baseLabel = "Tectonic LaTeX Engine",
            shortDescription = "Offline LaTeX to PDF compiler",
            removeDialogTitle = "Remove Tectonic LaTeX Engine?",
            removeDialogMessage = "Removes the downloaded Tectonic binary from app storage. Previously cached LaTeX packages remain available if you re-download Tectonic later.",
            icon = Icons.Rounded.Functions,
            companionPlugin = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) null else PrismPlugin.LATEX,
            installDialogContent = { onClose ->
                TectonicDownloadDialog(onInstalledReady = onClose, onDismiss = onClose)
            }
        )

        PreferenceDivider()

        OnDemandEnginePreferenceItem(
            controller = MagickEngine,
            baseLabel = "ImageMagick Engine",
            shortDescription = "Software image decoder & editor for PSD, XCF, TIFF, TGA, DDS, JP2, QOI, PCX",
            removeDialogTitle = "Remove ImageMagick Engine?",
            removeDialogMessage = "Removes downloaded ImageMagick (libMagickWand) native libraries from app storage. Built-in Android image viewing and editing remain intact.",
            icon = Icons.Rounded.AutoFixHigh,
            companionPlugin = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) null else PrismPlugin.MAGICK,
            installDialogContent = { onClose ->
                MagickDownloadDialog(onInstalledReady = onClose, onDismiss = onClose)
            }
        )

        PreferenceDivider()

        val magickPolicyChoices = listOf(
            "Ask to download / switch when built-in fails",
            "Auto-switch to ImageMagick when installed",
            "Manual only"
        )
        val currentMagickPolicy = prefs.magickFallbackPolicy.coerceIn(0, magickPolicyChoices.lastIndex)
        PreferenceItem(
            label = "ImageMagick on Decode/Save Error",
            supportingText = magickPolicyChoices[currentMagickPolicy],
            icon = Icons.Rounded.AutoFixHigh,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = "ImageMagick on Decode/Save Error",
                    description = "Choose what Prism does when built-in Bitmap/Coil decoding or saving fails on an image.",
                    choices = magickPolicyChoices,
                    selectedChoice = currentMagickPolicy,
                    onSelect = { idx -> prefs.magickFallbackPolicy = idx }
                )
            }
        )
    }
}

private fun formatPluginStatusText(
    installState: HostPluginRegistry.PluginInstallState,
    notInstalledText: String,
    installedPrefix: String,
): String = when (installState) {
    HostPluginRegistry.PluginInstallState.NotInstalled -> notInstalledText
    is HostPluginRegistry.PluginInstallState.InstalledTrusted -> {
        val badge = if (installState.viaUserConsent) "Trusted by you" else "Verified"
        "$installedPrefix v${installState.versionName} ($badge) • Tap to manage"
    }
    is HostPluginRegistry.PluginInstallState.NeedsUserConsent ->
        "$installedPrefix v${installState.versionName} • Tap to review certificate"
    is HostPluginRegistry.PluginInstallState.Untrusted ->
        "Signature verification failed • Tap to manage"
}

@Composable
private fun CompanionPluginsPreferenceSection() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var selectedPlugin by remember { mutableStateOf<PrismPlugin?>(null) }
    var refreshTick by remember { mutableIntStateOf(0) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                HostPluginRegistry.invalidateCache()
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val pluginIcons = remember {
        mapOf(
            PrismPlugin.LATEX to Icons.Rounded.Functions,
            PrismPlugin.MAGICK to Icons.Rounded.AutoFixHigh,
            PrismPlugin.VLC to Icons.Rounded.VideoSettings,
            PrismPlugin.OFFICE to Icons.Rounded.Description
        )
    }

    PrismPlugin.entries.forEachIndexed { index, plugin ->
        if (index > 0) PreferenceDivider()
        val installState = remember(plugin, refreshTick) {
            HostPluginRegistry.inspect(context, plugin)
        }
        val statusText = formatPluginStatusText(
            installState = installState,
            notInstalledText = "Not installed • Tap to get on ${HostPluginRegistry.distribution.storeDisplayName}",
            installedPrefix = "Installed",
        )
        PreferenceItem(
            label = plugin.displayName,
            supportingText = statusText,
            icon = pluginIcons[plugin] ?: Icons.Rounded.Extension,
            onClick = { selectedPlugin = plugin }
        )
    }

    val activePlugin = selectedPlugin
    if (activePlugin != null) {
        PluginInstallDialog(
            plugin = activePlugin,
            icon = pluginIcons[activePlugin] ?: Icons.Rounded.Extension,
            onPluginReady = { refreshTick++ },
            onDismiss = {
                selectedPlugin = null
                refreshTick++
            }
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun OnDemandEnginePreferenceItem(
    controller: OnDemandEngineController,
    baseLabel: String,
    shortDescription: String,
    removeDialogTitle: String,
    removeDialogMessage: String,
    icon: ImageVector,
    companionPlugin: PrismPlugin? = null,
    installDialogContent: @Composable (onClose: () -> Unit) -> Unit
) {
    val label = if (BuildConfig.ALLOW_RUNTIME_ENGINE_DOWNLOAD) "$baseLabel (On-Demand)" else "$baseLabel (Plugin)"
    val ctx = LocalContext.current
    val state by controller.state.collectAsState()
    var showInstallDialog by remember { mutableStateOf(false) }
    var showUninstallDialog by remember { mutableStateOf(false) }
    var pluginRefreshTick by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        controller.refreshState(ctx)
    }

    val supporting = if (companionPlugin != null) {
        val pluginState = remember(companionPlugin, pluginRefreshTick) {
            HostPluginRegistry.inspect(ctx, companionPlugin)
        }
        formatPluginStatusText(
            installState = pluginState,
            notInstalledText = "$shortDescription • Available as companion plugin on ${HostPluginRegistry.distribution.storeDisplayName}",
            installedPrefix = "Companion plugin",
        )
    } else {
        when (val st = state) {
            is OnDemandEngineState.Installed ->
                "Installed v${st.version} (${st.abi}, ${st.sizeBytes.toFormattedSize()}) • Tap to remove"
            is OnDemandEngineState.Downloading ->
                st.statusLabel ?: "Downloading $label…"
            is OnDemandEngineState.Installing ->
                st.statusLabel ?: "Installing $label…"
            is OnDemandEngineState.Failed ->
                "Download failed: ${st.message}"
            is OnDemandEngineState.Unsupported ->
                st.reason
            is OnDemandEngineState.NotInstalled ->
                "$shortDescription (~${controller.estimatedDownloadBytes().toFormattedSize()}) • Tap to download"
        }
    }

    PreferenceItem(
        label = label,
        supportingText = supporting,
        icon = icon,
        onClick = {
            if (companionPlugin == null && state is OnDemandEngineState.Installed) {
                showUninstallDialog = true
            } else {
                showInstallDialog = true
            }
        }
    )

    if (showInstallDialog) {
        installDialogContent {
            showInstallDialog = false
            pluginRefreshTick++
        }
    }

    if (showUninstallDialog) {
        AlertDialog(
            onDismissRequest = { showUninstallDialog = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = removeDialogTitle,
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Text(
                    text = removeDialogMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        controller.uninstall(ctx)
                        showUninstallDialog = false
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showUninstallDialog = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
