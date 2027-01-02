package com.techflyers.compose.file.explorer.screen.preferences.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.common.appJson
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.screen.preferences.constant.TerminalAppPreference
import com.techflyers.compose.file.explorer.screen.terminal.BuiltinTerminalBridge
import com.techflyers.compose.file.explorer.screen.terminal.TerminalLauncher
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun TerminalContainer() {
    val context = LocalContext.current
    var confirmUninstall by remember { mutableStateOf(false) }
    var showCodeRunners by remember { mutableStateOf(false) }
    var showCustomPackageDialog by remember { mutableStateOf(false) }
    var showCustomCommandDialog by remember { mutableStateOf(false) }
    var showTermuxInfoDialog by remember { mutableStateOf(false) }

    var installed by remember { mutableStateOf(false) }
    val prefs = globalClass.preferencesManager

    val builtinAvailable = BuiltinTerminalBridge.isAvailable
    val terminalOptions = remember(builtinAvailable) {
        buildList {
            if (builtinAvailable) add(TerminalAppPreference.BUILT_IN.ordinal)
            add(TerminalAppPreference.TERMUX.ordinal)
            add(TerminalAppPreference.CUSTOM.ordinal)
        }
    }
    val terminalAppChoices = buildList {
        if (builtinAvailable) add(stringResource(R.string.terminal_app_builtin))
        add(stringResource(R.string.terminal_app_termux))
        add(stringResource(R.string.terminal_app_custom))
    }
    val effectiveTerminalPref = if (!builtinAvailable && prefs.terminalApp == TerminalAppPreference.BUILT_IN.ordinal) {
        TerminalAppPreference.TERMUX.ordinal
    } else {
        prefs.terminalApp
    }
    val currentTerminalChoiceIdx = terminalOptions.indexOf(effectiveTerminalPref).coerceAtLeast(0)
    var isTermuxInstalled by remember { mutableStateOf(false) }
    var hasTermuxPermission by remember { mutableStateOf(false) }

    androidx.compose.runtime.LaunchedEffect(Unit) {
        val (termInstalled, termuxInst, termuxPerm) = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
            Triple(
                BuiltinTerminalBridge.isInstalled(context),
                TerminalLauncher.isPackageInstalled(context, TerminalLauncher.TERMUX_PACKAGE),
                TerminalLauncher.hasTermuxPermission(context)
            )
        }
        installed = termInstalled
        isTermuxInstalled = termuxInst
        hasTermuxPermission = termuxPerm
    }

    val termuxPermissionLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasTermuxPermission = granted || TerminalLauncher.hasTermuxPermission(context)
        if (hasTermuxPermission) {
            android.widget.Toast.makeText(
                context,
                context.getString(R.string.termux_permission_granted_toast),
                android.widget.Toast.LENGTH_SHORT
            ).show()
        } else {
            TerminalLauncher.openAppSettings(context)
        }
    }

    val scope = androidx.compose.runtime.rememberCoroutineScope()
    androidx.lifecycle.compose.LifecycleEventEffect(androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
        scope.launch(kotlinx.coroutines.Dispatchers.IO) {
            val perm = TerminalLauncher.hasTermuxPermission(context)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                hasTermuxPermission = perm
            }
        }
    }

    Container(
        sectionId = "terminal",
        title = stringResource(R.string.terminal),
        icon = Icons.Rounded.Terminal
    ) {
        PreferenceItem(
            label = stringResource(R.string.terminal_app),
            supportingText = "Preferred terminal environment: ${terminalAppChoices[currentTerminalChoiceIdx]}",
            icon = Icons.Rounded.Terminal,
            onClick = {
                prefs.singleChoiceDialog.show(
                    title = globalClass.getString(R.string.terminal_app),
                    description = globalClass.getString(R.string.select_terminal_app_desc),
                    choices = terminalAppChoices,
                    selectedChoice = currentTerminalChoiceIdx,
                    onSelect = { idx ->
                        val selectedOrdinal = terminalOptions[idx]
                        prefs.terminalApp = selectedOrdinal
                        if (selectedOrdinal == TerminalAppPreference.TERMUX.ordinal &&
                            isTermuxInstalled &&
                            !TerminalLauncher.hasTermuxPermission(context)
                        ) {
                            if (TerminalLauncher.tryGrantPermissionViaShizuku(context)) {
                                hasTermuxPermission = true
                            } else {
                                runCatching { termuxPermissionLauncher.launch(TerminalLauncher.TERMUX_PERMISSION) }
                            }
                        }
                    }
                )
            }
        )

        if (effectiveTerminalPref == TerminalAppPreference.TERMUX.ordinal) {
            PreferenceDivider()

            PreferenceItem(
                label = stringResource(R.string.termux_integration),
                supportingText = if (isTermuxInstalled) {
                    stringResource(R.string.termux_installed)
                } else {
                    stringResource(R.string.termux_not_installed)
                },
                icon = if (isTermuxInstalled) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                onClick = {
                    if (isTermuxInstalled) {
                        showTermuxInfoDialog = true
                    } else {
                        try {
                            val marketIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("market://details?id=${TerminalLauncher.TERMUX_PACKAGE}")
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(marketIntent)
                        } catch (_: Exception) {
                            val browserIntent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse("https://github.com/termux/termux-app/releases")
                            ).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(browserIntent)
                        }
                    }
                }
            )

            if (isTermuxInstalled) {
                PreferenceDivider()

                PreferenceItem(
                    label = stringResource(R.string.termux_permission_status),
                    supportingText = if (hasTermuxPermission) {
                        stringResource(R.string.termux_permission_granted)
                    } else {
                        stringResource(R.string.termux_permission_not_granted)
                    },
                    icon = Icons.Rounded.Security,
                    onClick = {
                        if (!hasTermuxPermission) {
                            if (TerminalLauncher.tryGrantPermissionViaShizuku(context)) {
                                hasTermuxPermission = true
                                android.widget.Toast.makeText(
                                    context,
                                    context.getString(R.string.termux_permission_granted_toast),
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                try {
                                    termuxPermissionLauncher.launch(TerminalLauncher.TERMUX_PERMISSION)
                                } catch (_: Exception) {
                                    TerminalLauncher.openAppSettings(context)
                                }
                            }
                        } else {
                            showTermuxInfoDialog = true
                        }
                    }
                )
            }
        }

        if (prefs.terminalApp == TerminalAppPreference.CUSTOM.ordinal) {
            PreferenceDivider()

            PreferenceItem(
                label = stringResource(R.string.custom_terminal_package),
                supportingText = "Target Android package name: ${prefs.customTerminalPackage.ifBlank { "com.termux" }}",
                icon = Icons.Rounded.Apps,
                onClick = { showCustomPackageDialog = true }
            )

            PreferenceDivider()

            PreferenceItem(
                label = stringResource(R.string.custom_terminal_command),
                supportingText = "Startup shell command template: ${prefs.customTerminalCommand.ifBlank { "cd {dir}" }}",
                icon = Icons.Rounded.PlayArrow,
                onClick = { showCustomCommandDialog = true }
            )
        }

        if (builtinAvailable) {
            PreferenceDivider()

            PreferenceItem(
                label = stringResource(R.string.terminal_status),
                supportingText = if (installed) {
                    stringResource(R.string.terminal_installed)
                } else {
                    stringResource(R.string.terminal_not_installed)
                },
                icon = Icons.Rounded.Dns
            )
        }

        PreferenceDivider()

        PreferenceItem(
            label = stringResource(R.string.custom_code_runners),
            supportingText = stringResource(R.string.custom_code_runners_desc),
            icon = Icons.Rounded.Code,
            onClick = { showCodeRunners = true }
        )

        if (builtinAvailable) {
            PreferenceDivider()

            PreferenceItem(
                label = stringResource(R.string.uninstall_terminal),
                supportingText = stringResource(R.string.uninstall_terminal_desc),
                icon = Icons.Rounded.DeleteForever,
                onClick = { confirmUninstall = true }
            )
        }
    }

    if (showCustomPackageDialog) {
        var tempPackage by remember { mutableStateOf(prefs.customTerminalPackage) }
        AlertDialog(
            onDismissRequest = { showCustomPackageDialog = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Apps,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.custom_terminal_package),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.custom_terminal_package_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempPackage,
                        onValueChange = { tempPackage = it.trim() },
                        label = { Text("Package name") },
                        placeholder = { Text("e.g. com.termux") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.customTerminalPackage = tempPackage.ifBlank { "com.termux" }
                        showCustomPackageDialog = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCustomPackageDialog = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showCustomCommandDialog) {
        var tempCommand by remember { mutableStateOf(prefs.customTerminalCommand) }
        AlertDialog(
            onDismissRequest = { showCustomCommandDialog = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.custom_terminal_command),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.custom_terminal_command_desc),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = tempCommand,
                        onValueChange = { tempCommand = it },
                        label = { Text("Command template") },
                        placeholder = { Text("cd {dir}") },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        prefs.customTerminalCommand = tempCommand.ifBlank { "cd {dir}" }
                        showCustomCommandDialog = false
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.save))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showCustomCommandDialog = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showTermuxInfoDialog) {
        AlertDialog(
            onDismissRequest = { showTermuxInfoDialog = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.termux_integration),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.termux_setup_info),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = { showTermuxInfoDialog = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                FilledTonalButton(
                    onClick = {
                        showTermuxInfoDialog = false
                        TerminalLauncher.openAppSettings(context)
                    },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.open_settings))
                }
            }
        )
    }

    if (showCodeRunners) {
        CustomCodeRunnersDialog(
            onDismiss = { showCodeRunners = false }
        )
    }

    if (confirmUninstall) {
        AlertDialog(
            onDismissRequest = { confirmUninstall = false },
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.uninstall_terminal),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.uninstall_terminal_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmUninstall = false
                        BuiltinTerminalBridge.uninstall(context)
                        globalClass.showMsg(R.string.terminal_uninstalled)
                    },
                    shapes = ButtonDefaults.shapes(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) { Text(stringResource(R.string.uninstall)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { confirmUninstall = false },
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

private data class RunnerEntry(val ext: String, val command: String)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CustomCodeRunnersDialog(onDismiss: () -> Unit) {
    val prefs = globalClass.preferencesManager
    val runners = remember {
        val json = prefs.customCodeRunners
        val map: Map<String, String> = try {
            if (json.isBlank() || json == "{}") emptyMap()
            else appJson.decodeFromString<Map<String, String>>(json)
        } catch (_: Exception) { emptyMap() }
        mutableStateListOf(*map.map { RunnerEntry(it.key, it.value) }.toTypedArray())
    }

    var newExt by remember { mutableStateOf("") }
    var newCmd by remember { mutableStateOf("") }

    fun saveRunners() {
        val map = runners.associate { it.ext.lowercase().trim() to it.command.trim() }
        prefs.customCodeRunners = appJson.encodeToString(map)
    }

    BottomSheetDialog(
        onDismissRequest = {
            saveRunners()
            onDismiss()
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        ) {
            SheetTitle(
                text = stringResource(R.string.custom_code_runners),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Use {file} for file path, {dir} for directory, {name} for filename without extension",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (runners.isEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainer
                ) {
                    Text(
                        text = stringResource(R.string.no_custom_runners),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                ) {
                    itemsIndexed(runners.toList(), key = { _, it -> it.ext }) { index, entry ->
                        val cardShape = segmentedCardShape(index, runners.size)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clipSegmented(cardShape),
                            shape = cardShape,
                            color = MaterialTheme.colorScheme.surfaceContainer
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(end = 10.dp)
                                ) {
                                    Text(
                                        text = ".${entry.ext}",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text(
                                    text = entry.command,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        runners.remove(entry)
                                        saveRunners()
                                    },
                                    shapes = IconButtonDefaults.shapes()
                                ) {
                                    Icon(
                                        Icons.Rounded.DeleteForever,
                                        contentDescription = stringResource(R.string.delete_runner),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = stringResource(R.string.add_runner),
                    style = MaterialTheme.typography.titleSmallEmphasized,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newExt,
                        onValueChange = { newExt = it.replace(".", "").take(10) },
                        label = { Text(stringResource(R.string.extension_label)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.width(110.dp)
                    )
                    OutlinedTextField(
                        value = newCmd,
                        onValueChange = { newCmd = it },
                        label = { Text(stringResource(R.string.command_template_label)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(stringResource(R.string.cancel))
                    }
                    if (newExt.isNotBlank() && newCmd.isNotBlank()) {
                        Spacer(modifier = Modifier.width(8.dp))
                        FilledTonalButton(
                            onClick = {
                                val ext = newExt.lowercase().trim()
                                runners.removeAll { it.ext == ext }
                                runners.add(RunnerEntry(ext, newCmd.trim()))
                                newExt = ""
                                newCmd = ""
                                saveRunners()
                            },
                            shapes = ButtonDefaults.shapes()
                        ) {
                            Text(stringResource(R.string.add_runner))
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            saveRunners()
                            onDismiss()
                        },
                        shapes = ButtonDefaults.shapes()
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            }
        }
    }
}
