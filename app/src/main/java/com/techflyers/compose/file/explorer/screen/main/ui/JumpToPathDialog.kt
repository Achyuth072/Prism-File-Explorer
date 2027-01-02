package com.techflyers.compose.file.explorer.screen.main.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.emptyString
import com.techflyers.compose.file.explorer.screen.main.tab.files.FilesTab
import com.techflyers.compose.file.explorer.screen.main.tab.files.holder.LocalFileHolder
import java.io.File

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun JumpToPathDialog(
    show: Boolean,
    onDismiss: () -> Unit = {}
) {
    val mainActivityManager = globalClass.mainActivityManager
    if (show) {
        val context = LocalContext.current
        var jumpToPathText by remember { mutableStateOf(emptyString) }
        var isJumpToPathValid by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = onDismiss,
            shape = MaterialTheme.shapes.largeIncreased,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null
                )
            },
            iconContentColor = MaterialTheme.colorScheme.primary,
            title = {
                Text(
                    text = stringResource(R.string.jump_to_path),
                    style = MaterialTheme.typography.headlineSmallEmphasized
                )
            },
            text = {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = jumpToPathText,
                    onValueChange = {
                        jumpToPathText = it
                        isJumpToPathValid = FilesTab.isValidLocalPath(it)
                    },
                    label = { Text(text = stringResource(R.string.destination_path)) },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    trailingIcon = {
                        AnimatedVisibility(visible = jumpToPathText.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    jumpToPathText = emptyString
                                    isJumpToPathValid = false
                                },
                                shapes = IconButtonDefaults.shapes()
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = null
                                )
                            }
                        }
                    }
                )
            },
            dismissButton = {
                TextButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(
                        text = stringResource(R.string.cancel),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (isJumpToPathValid) {
                            mainActivityManager.jumpToFile(
                                LocalFileHolder(
                                    File(jumpToPathText)
                                ),
                                context
                            )
                            onDismiss()
                        }
                    },
                    enabled = jumpToPathText.isNotEmpty() && isJumpToPathValid,
                    shapes = ButtonDefaults.shapes()
                ) {
                    Text(
                        text = if (isJumpToPathValid) stringResource(R.string.open) else stringResource(
                            R.string.invalid_path
                        ),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}