package com.techflyers.compose.file.explorer.screen.preferences.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.OpenInNewOff
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.SheetTitle
import com.techflyers.compose.file.explorer.common.ui.Space
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.screen.main.tab.files.ui.ItemRowIcon

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun DefaultAppsDialog(
    show: Boolean,
    onDismissRequest: () -> Unit
) {
    if (show) {
        val context = LocalContext.current
        val pm = context.packageManager
        val defaultOpeningMethods = globalClass.preferencesManager.getDefaultOpeningMethodsList()

        BottomSheetDialog(onDismissRequest = onDismissRequest) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .animateContentSize(
                        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec()
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        SheetTitle(text = stringResource(R.string.default_opening_methods))
                        Space(size = 4.dp)
                        Text(
                            text = stringResource(R.string.default_opening_methods_desc),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (defaultOpeningMethods.isNotEmpty()) {
                        TextButton(
                            onClick = {
                                globalClass.preferencesManager.clearAllDefaultOpeningMethods()
                                globalClass.showMsg(context.getString(R.string.all_defaults_cleared))
                            },
                            shapes = ButtonDefaults.shapes(),
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(
                                text = stringResource(R.string.clear_all_defaults),
                                style = MaterialTheme.typography.labelLargeEmphasized
                            )
                        }
                    }
                }

                Space(size = 16.dp)

                if (defaultOpeningMethods.isEmpty()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp, horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.OpenInNewOff,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                            Space(size = 12.dp)
                            Text(
                                text = stringResource(R.string.no_default_opening_methods),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap)
                    ) {
                        itemsIndexed(
                            items = defaultOpeningMethods,
                            key = { _, it -> it.extension }
                        ) { index, method ->
                            val appInfo = remember(method.packageName) {
                                try {
                                    pm.getApplicationInfo(method.packageName, 0)
                                } catch (_: Exception) {
                                    null
                                }
                            }
                            val appName = remember(appInfo, method.packageName, method.className) {
                                val resolvedActivityLabel = runCatching {
                                    pm.getActivityInfo(
                                        android.content.ComponentName(method.packageName, method.className),
                                        0
                                    ).loadLabel(pm).toString()
                                }.getOrNull()?.takeIf { it.isNotBlank() }
                                resolvedActivityLabel
                                    ?: appInfo?.let { pm.getApplicationLabel(it).toString() }
                                    ?: method.packageName
                            }
                            val appIcon = remember(appInfo) {
                                appInfo?.let { pm.getApplicationIcon(it) }
                            }

                            val cardShape = segmentedCardShape(index, defaultOpeningMethods.size)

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
                                    ItemRowIcon(
                                        icon = appIcon,
                                        placeholder = R.drawable.apk_file_placeholder,
                                        ignoreSizePreferences = true
                                    )

                                    Space(12.dp)

                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer,
                                                modifier = Modifier.padding(end = 8.dp)
                                            ) {
                                                Text(
                                                    text = ".${method.extension.lowercase()}",
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }
                                            Text(
                                                text = appName,
                                                style = MaterialTheme.typography.titleSmallEmphasized,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = method.packageName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    IconButton(
                                        onClick = {
                                            globalClass.preferencesManager.clearDefaultOpeningMethod(method.extension)
                                            globalClass.showMsg(
                                                context.getString(R.string.default_cleared_for, method.extension)
                                            )
                                        },
                                        shapes = IconButtonDefaults.shapes()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Delete,
                                            contentDescription = stringResource(R.string.clear_default),
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
