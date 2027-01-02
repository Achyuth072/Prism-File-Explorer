package com.techflyers.compose.file.explorer.screen.preferences.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techflyers.compose.file.explorer.common.emptyString
import com.techflyers.compose.file.explorer.common.ui.highlight
import com.techflyers.compose.file.explorer.common.ui.pressMorphClip

val LocalPreferenceSearchQuery = compositionLocalOf { "" }
val LocalContainerSearchMatch = compositionLocalOf { false }

fun matchesPreferenceQuery(query: String, vararg texts: String?): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    return texts.any { it?.contains(q, ignoreCase = true) == true }
}

@Composable
fun Modifier.preferenceRowSurface(
    interactionSource: InteractionSource? = null,
    highlighted: Boolean = false,
): Modifier {
    val baseShape = MaterialTheme.shapes.extraSmall as? RoundedCornerShape
        ?: RoundedCornerShape(4.dp)
    val clipModifier = if (interactionSource != null) {
        Modifier.pressMorphClip(
            interactionSource = interactionSource,
            shape = baseShape,
            pressedRadius = 12.dp,
        )
    } else {
        Modifier.clip(baseShape)
    }
    return this
        .then(clipModifier)
        .background(MaterialTheme.colorScheme.surfaceContainer)
        .highlight(active = highlighted, shape = baseShape)
}

@Composable
fun PreferenceDivider() {
    // Segmented card spacing (2.dp gap on the parent Container) separates rows without thick dividers.
}

@Composable
fun PreferenceItem(
    modifier: Modifier = Modifier,
    interactionSource: InteractionSource? = null,
    highlighted: Boolean = false,
    label: @Composable () -> Unit,
    supportingText: @Composable (() -> Unit)? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    trailingContent: @Composable (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .preferenceRowSurface(interactionSource = interactionSource, highlighted = highlighted)
            .padding(start = 16.dp, end = 20.dp)
            .heightIn(min = if (supportingText == null) 56.dp else 72.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingContent?.invoke()
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
        ) {
            label.invoke()
            supportingText?.invoke()
        }
        trailingContent?.invoke()
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PreferenceItem(
    modifier: Modifier = Modifier,
    label: String,
    supportingText: String,
    icon: ImageVector,
    enabled: Boolean = true,
    onClick: () -> Unit = {},
    onDisabledClick: (() -> Unit)? = null,
    onLongClick: () -> Unit = {},
    trailingContent: @Composable (() -> Unit)? = null
) {
    val query = LocalPreferenceSearchQuery.current
    val containerMatched = LocalContainerSearchMatch.current
    val directMatch = query.isNotBlank() && matchesPreferenceQuery(query, label, supportingText)
    if (query.isNotBlank() && !containerMatched && !directMatch) {
        return
    }

    val interactionSource = remember { MutableInteractionSource() }
    val clickableEnabled = enabled || onDisabledClick != null
    PreferenceItem(
        modifier = modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = LocalIndication.current,
            enabled = clickableEnabled,
            onClick = { if (enabled) onClick() else onDisabledClick?.invoke() },
            onLongClick = { if (enabled) onLongClick() }
        ),
        interactionSource = interactionSource,
        highlighted = directMatch,
        leadingContent = {
            Icon(
                modifier = Modifier.alpha(if (enabled) 1f else 0.38f),
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        label = {
            Text(
                modifier = Modifier.alpha(if (enabled) 1f else 0.38f),
                text = label,
                fontSize = 16.sp
            )
        },
        supportingText = if (supportingText.isEmpty()) null else {
            {
                Text(
                    modifier = Modifier.alpha(if (enabled) 0.7f else 0.38f),
                    text = supportingText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        },
        trailingContent = trailingContent
    )
}

@Composable
fun PreferenceItem(
    modifier: Modifier = Modifier,
    label: String,
    supportingText: String? = null,
    icon: ImageVector,
    enabled: Boolean = true,
    onDisabledClick: (() -> Unit)? = null,
    switchState: Boolean,
    onSwitchChange: (switched: Boolean) -> Unit
) {
    val query = LocalPreferenceSearchQuery.current
    val containerMatched = LocalContainerSearchMatch.current
    if (query.isNotBlank() && !containerMatched && !matchesPreferenceQuery(query, label, supportingText)) {
        return
    }

    PreferenceItem(
        label = label,
        supportingText = supportingText ?: emptyString,
        icon = icon,
        enabled = enabled,
        onDisabledClick = onDisabledClick,
        modifier = modifier,
        trailingContent = {
            Switch(
                checked = switchState,
                enabled = enabled,
                onCheckedChange = onSwitchChange
            )
        },
        onClick = {
            if (enabled) {
                onSwitchChange(!switchState)
            }
        }
    )
}
