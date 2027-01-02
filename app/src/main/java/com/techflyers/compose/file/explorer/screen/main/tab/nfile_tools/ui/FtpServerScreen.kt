package com.techflyers.compose.file.explorer.screen.main.tab.nfile_tools.ui

import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip
import com.techflyers.compose.file.explorer.screen.main.tab.files.provider.StorageProvider
import com.techflyers.compose.file.explorer.screen.main.tab.files.service.FtpForegroundService
import com.techflyers.compose.file.explorer.screen.main.tab.files.service.FtpServer
import com.techflyers.compose.file.explorer.screen.main.tab.nfile_tools.FtpServerTab
import java.io.File

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun FtpServerTabContentView(tab: FtpServerTab) {
    val context = LocalContext.current

    var port by remember { mutableStateOf(FtpServer.getPort().toString()) }
    var username by remember { mutableStateOf(FtpServer.getUsername()) }
    var password by remember { mutableStateOf(FtpServer.getPassword()) }
    var isAnonymous by remember { mutableStateOf(FtpServer.isAnonymous()) }
    var homePath by remember { mutableStateOf(FtpServer.getHomeDir()) }
    var isRunning by remember { mutableStateOf(FtpServer.isRunning()) }

    var showFolderPicker by remember { mutableStateOf(false) }
    val storageRoots = remember(context) {
        StorageProvider.getAvailableStorageRoots(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        // Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (isRunning) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainer
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isRunning) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                    else MaterialTheme.colorScheme.surfaceContainerHighest,
                    modifier = Modifier.size(56.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isRunning) Icons.Rounded.SettingsEthernet else Icons.Rounded.PortableWifiOff,
                            contentDescription = null,
                            tint = if (isRunning) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = if (isRunning) "Server Status: ACTIVE" else "Server Status: INACTIVE",
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        fontWeight = FontWeight.Bold,
                        color = if (isRunning) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isRunning) "ftp://${FtpServer.getLocalIpAddress()}:${FtpServer.getPort()}"
                        else "Server is stopped. Click start below to share files.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFeatureSettings = if (isRunning) "tnum" else null
                        ),
                        color = if (isRunning) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Configuration Form
        OutlinedTextField(
            value = port,
            onValueChange = { if (!isRunning) port = it },
            label = { Text("FTP Connection Port") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            enabled = !isRunning,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .clickable(enabled = !isRunning) { isAnonymous = !isAnonymous },
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Enable Anonymous Access",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = isAnonymous,
                    onCheckedChange = { if (!isRunning) isAnonymous = it },
                    enabled = !isRunning
                )
            }
        }

        if (!isAnonymous) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = username,
                onValueChange = { if (!isRunning) username = it },
                label = { Text("FTP Username") },
                enabled = !isRunning,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { if (!isRunning) password = it },
                label = { Text("FTP Password") },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                enabled = !isRunning,
                isError = password.isEmpty(),
                supportingText = { if (password.isEmpty()) Text("Required unless anonymous access is on") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Storage Selection Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            storageRoots.forEach { (name, rootFile) ->
                val isSelected = homePath == rootFile.absolutePath
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        if (!isRunning) {
                            homePath = rootFile.absolutePath
                        }
                    },
                    label = { Text(name, style = MaterialTheme.typography.labelMedium) },
                    enabled = !isRunning,
                    leadingIcon = {
                        Icon(
                            imageVector = if (rootFile.absolutePath == "/") Icons.Rounded.Storage else Icons.Rounded.SdCard,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Directory Picker Box
        val pickerInteraction = remember { MutableInteractionSource() }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressMorphClip(pickerInteraction, defaultRadius = 20.dp, pressedRadius = 12.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                .clickable(
                    enabled = !isRunning,
                    interactionSource = pickerInteraction,
                    indication = LocalIndication.current
                ) { showFolderPicker = true }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Shared Root Directory",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = homePath,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (!isRunning) {
                Icon(Icons.Rounded.ChevronRight, contentDescription = null)
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Control Button
        Button(
            onClick = {
                if (isRunning) {
                    val serviceIntent = Intent(context, FtpForegroundService::class.java)
                    context.stopService(serviceIntent)
                    isRunning = false
                } else if (!isAnonymous && password.isEmpty()) {
                    Toast.makeText(context, "Set a password or turn on anonymous access", Toast.LENGTH_SHORT).show()
                } else {
                    val portVal = port.toIntOrNull() ?: 9999
                    FtpServer.configure(portVal, homePath, username, password, isAnonymous)
                    val serviceIntent = Intent(context, FtpForegroundService::class.java)
                    context.startService(serviceIntent)
                    isRunning = true
                    Toast.makeText(context, "FTP Server started successfully", Toast.LENGTH_SHORT).show()
                }
            },
            shapes = ButtonDefaults.shapes(),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isRunning) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                imageVector = if (isRunning) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isRunning) "Stop Server" else "Start Server")
        }
    }

    // Directory selection dialog
    FileSelectionDialog(
        show = showFolderPicker,
        initialDirectory = File(homePath),
        onDismissRequest = { showFolderPicker = false },
        onItemsSelected = { selected ->
            val first = selected.firstOrNull()
            if (first != null && first.isDirectory) {
                homePath = first.absolutePath
            } else {
                Toast.makeText(context, "Please select folders only", Toast.LENGTH_SHORT).show()
            }
        }
    )
}
