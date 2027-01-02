package com.techflyers.compose.file.explorer.screen.main.ui

import android.content.Intent
import android.os.Build
import androidx.appcompat.content.res.AppCompatResources
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BugReport
import androidx.compose.material.icons.outlined.NewReleases
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import coil3.compose.AsyncImage
import com.techflyers.compose.file.explorer.App.Companion.globalClass
import com.techflyers.compose.file.explorer.BuildConfig
import com.techflyers.compose.file.explorer.R
import com.techflyers.compose.file.explorer.common.icons.Github
import com.techflyers.compose.file.explorer.common.icons.PrismIcons
import com.techflyers.compose.file.explorer.common.icons.Upgrade
import com.techflyers.compose.file.explorer.common.ui.BottomSheetDialog
import com.techflyers.compose.file.explorer.common.ui.SegmentedGroupGap
import com.techflyers.compose.file.explorer.common.ui.clipSegmented
import com.techflyers.compose.file.explorer.common.ui.segmentedCardShape
import com.techflyers.compose.file.explorer.screen.logs.LogsActivity

private data class AppInfoAction(
    val icon: ImageVector,
    val title: String,
    val description: String,
    val containerColor: Color,
    val contentColor: Color,
    val iconContainerColor: Color,
    val iconContentColor: Color,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun AppInfoDialog(
    show: Boolean,
    onDismiss: () -> Unit,
    hasNewUpdate: Boolean
) {
    if (!show) return

    val context = LocalContext.current
    val appIcon = remember(context) { AppCompatResources.getDrawable(globalClass, R.drawable.app_icon) }
    val versionName = remember(context) {
        globalClass.packageManager.getPackageInfo(globalClass.packageName, 0).versionName
    }
    val newUpdate = globalClass.mainActivityManager.newUpdate
    val downloadUrl = if (BuildConfig.DISTRIBUTION_FLAVOR == "github" && hasNewUpdate && newUpdate != null) {
        Build.SUPPORTED_ABIS
            .firstNotNullOfOrNull { abi ->
                newUpdate.assets.firstOrNull {
                    it.name.endsWith("-$abi.apk", ignoreCase = true)
                }
            }?.browserDownloadUrl
            ?: newUpdate.assets.firstOrNull {
                it.name.endsWith(".apk", ignoreCase = true) && it.name.contains("universal", ignoreCase = true)
            }?.browserDownloadUrl
            ?: newUpdate.assets.firstOrNull()?.browserDownloadUrl
    } else {
        null
    }

    val actions = buildList {
        if (downloadUrl != null) {
            add(
                AppInfoAction(
                    icon = PrismIcons.Upgrade,
                    title = stringResource(R.string.title_upgrade),
                    description = stringResource(R.string.download_new_update),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    iconContainerColor = MaterialTheme.colorScheme.primary,
                    iconContentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, downloadUrl.toUri()))
                    }
                )
            )
        }
        add(
            AppInfoAction(
                icon = PrismIcons.Github,
                title = stringResource(R.string.github),
                description = stringResource(R.string.view_source_code),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://github.com/techflyers/Prism-File-Explorer".toUri()
                        )
                    )
                }
            )
        )
        add(
            AppInfoAction(
                icon = Icons.Outlined.BugReport,
                title = stringResource(R.string.title_activity_logs),
                description = stringResource(R.string.view_application_logs),
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                contentColor = MaterialTheme.colorScheme.onSurface,
                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconContentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                onClick = {
                    context.startActivity(Intent(context, LogsActivity::class.java))
                }
            )
        )
    }

    BottomSheetDialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(modifier = Modifier.size(72.dp)) {
                    AsyncImage(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp)),
                        model = appIcon,
                        contentDescription = null
                    )
                    if (hasNewUpdate) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(24.dp)
                                .background(
                                    color = MaterialTheme.colorScheme.error,
                                    shape = CircleShape
                                )
                                .border(
                                    width = 2.dp,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.NewReleases,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onError,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center
                )

                VersionBadge(
                    currentVersion = versionName ?: stringResource(R.string.unknown),
                    newVersion = if (hasNewUpdate) newUpdate?.tagName else null,
                    hasUpdate = hasNewUpdate
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap),
            ) {
                actions.forEachIndexed { index, action ->
                    val shape = segmentedCardShape(index = index, count = actions.size)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clipSegmented(shape)
                            .clickable(onClick = action.onClick),
                        shape = shape,
                        color = action.containerColor,
                        contentColor = action.contentColor,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(action.iconContainerColor),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = action.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(22.dp),
                                    tint = action.iconContentColor,
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Text(
                                    text = action.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = action.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = action.contentColor.copy(alpha = 0.78f),
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                FilledTonalButton(
                    onClick = onDismiss,
                    shapes = ButtonDefaults.shapes(),
                ) {
                    Text(stringResource(R.string.close))
                }
            }
        }
    }
}

@Composable
private fun VersionBadge(
    currentVersion: String,
    newVersion: String?,
    hasUpdate: Boolean
) {
    Surface(
        shape = CircleShape,
        color = if (hasUpdate) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.secondaryContainer
        },
        contentColor = if (hasUpdate) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSecondaryContainer
        },
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "v$currentVersion",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Medium,
            )
            if (hasUpdate && newVersion != null) {
                Icon(
                    imageVector = PrismIcons.Upgrade,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = newVersion,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}
