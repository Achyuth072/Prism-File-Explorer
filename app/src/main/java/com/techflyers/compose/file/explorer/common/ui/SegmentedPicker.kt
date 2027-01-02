package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonShapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow

internal enum class SegmentedPosition {
    Single,
    Leading,
    Middle,
    Trailing,
}

internal fun segmentedPosition(index: Int, count: Int): SegmentedPosition = when {
    count <= 1 -> SegmentedPosition.Single
    index <= 0 -> SegmentedPosition.Leading
    index >= count - 1 -> SegmentedPosition.Trailing
    else -> SegmentedPosition.Middle
}

internal fun <T> toggleMultiSelection(
    current: Set<T>,
    item: T,
    allowEmpty: Boolean = true,
): Set<T> = if (item in current) {
    if (allowEmpty || current.size > 1) current - item else current
} else {
    current + item
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun segmentedPickerShapes(index: Int, count: Int): ToggleButtonShapes =
    when (segmentedPosition(index, count)) {
        SegmentedPosition.Single -> ToggleButtonDefaults.shapesFor(ToggleButtonDefaults.MinHeight)
        SegmentedPosition.Leading -> ButtonGroupDefaults.connectedLeadingButtonShapes()
        SegmentedPosition.Middle -> ButtonGroupDefaults.connectedMiddleButtonShapes()
        SegmentedPosition.Trailing -> ButtonGroupDefaults.connectedTrailingButtonShapes()
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun <T> SegmentedPickerGroup(
    items: List<T>,
    isItemSelected: (T) -> Boolean,
    onItemCheckedChange: (item: T, checked: Boolean, currentlySelected: Boolean) -> Unit,
    label: (T) -> String,
    itemRole: Role,
    animationLabelPrefix: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
    contentPadding: PaddingValues = ToggleButtonDefaults.contentPaddingFor(ToggleButtonDefaults.MinHeight),
) {
    if (items.isEmpty()) return

    val motionScheme = MaterialTheme.motionScheme
    val defaultColors = ToggleButtonDefaults.colors()

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        items.forEachIndexed { index, item ->
            val isSelected = isItemSelected(item)
            val targetContainerColor = when {
                !enabled -> defaultColors.disabledContainerColor
                isSelected -> defaultColors.checkedContainerColor
                else -> defaultColors.containerColor
            }
            val targetContentColor = when {
                !enabled -> defaultColors.disabledContentColor
                isSelected -> defaultColors.checkedContentColor
                else -> defaultColors.contentColor
            }
            val animatedContainerColor by animateColorAsState(
                targetValue = targetContainerColor,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "${animationLabelPrefix}ContainerColor",
            )
            val animatedContentColor by animateColorAsState(
                targetValue = targetContentColor,
                animationSpec = motionScheme.fastEffectsSpec(),
                label = "${animationLabelPrefix}ContentColor",
            )
            val itemModifier = (if (fillWidth) Modifier.weight(1f) else Modifier)
                .semantics { role = itemRole }

            ToggleButton(
                checked = isSelected,
                onCheckedChange = { checked -> onItemCheckedChange(item, checked, isSelected) },
                enabled = enabled,
                colors = ToggleButtonDefaults.colors(
                    containerColor = animatedContainerColor,
                    contentColor = animatedContentColor,
                    checkedContainerColor = animatedContainerColor,
                    checkedContentColor = animatedContentColor,
                    disabledContainerColor = animatedContainerColor,
                    disabledContentColor = animatedContentColor,
                ),
                shapes = segmentedPickerShapes(index = index, count = items.size),
                contentPadding = contentPadding,
                modifier = itemModifier,
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon(item),
                        contentDescription = null,
                        modifier = Modifier.size(ToggleButtonDefaults.IconSize),
                    )
                    Spacer(Modifier.size(ToggleButtonDefaults.IconSpacing))
                }
                Text(
                    text = label(item),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Connected M3 Expressive single-choice picker built on [ToggleButton] and
 * [ButtonGroupDefaults.ConnectedSpaceBetween] with [Role.RadioButton] semantics and single-line
 * overflow-safe labels. Shape morphing follows `MaterialTheme.motionScheme` via [ToggleButton].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> SegmentedPicker(
    items: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
    contentPadding: PaddingValues = ToggleButtonDefaults.contentPaddingFor(ToggleButtonDefaults.MinHeight),
) {
    val haptics = LocalHapticFeedback.current
    SegmentedPickerGroup(
        items = items,
        isItemSelected = { it == selected },
        onItemCheckedChange = { item, checked, isSelected ->
            if (checked && !isSelected) {
                haptics.performHapticFeedback(PrismHaptics.tick)
                onSelect(item)
            }
        },
        label = label,
        itemRole = Role.RadioButton,
        animationLabelPrefix = "segmentedPicker",
        modifier = modifier.selectableGroup(),
        enabled = enabled,
        fillWidth = fillWidth,
        icon = icon,
        contentPadding = contentPadding,
    )
}

/**
 * Convenience overload of [SegmentedPicker] for index-backed tab/mode switchers, avoiding
 * parallel `items = listOf(0, 1, ...)` + `label = { labels[it] }` boilerplate.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun SegmentedPicker(
    labels: List<String>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fillWidth: Boolean = true,
    contentPadding: PaddingValues = ToggleButtonDefaults.contentPaddingFor(ToggleButtonDefaults.MinHeight),
) {
    if (labels.isEmpty()) return
    val clampedIndex = selectedIndex.coerceIn(0, labels.lastIndex)
    SegmentedPicker(
        items = labels.indices.toList(),
        selected = clampedIndex,
        onSelect = onSelectIndex,
        label = { labels[it] },
        modifier = modifier,
        enabled = enabled,
        fillWidth = fillWidth,
        contentPadding = contentPadding,
    )
}

/**
 * Connected M3 Expressive multi-choice picker built on [ToggleButton] and
 * [ButtonGroupDefaults.ConnectedSpaceBetween] with [Role.Checkbox] semantics, single-line
 * overflow-safe labels, and [PrismHaptics.tick] feedback on selection changes.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> MultiSegmentedPicker(
    items: List<T>,
    selectedItems: Set<T>,
    onSelectionChange: (Set<T>) -> Unit,
    label: (T) -> String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    allowEmpty: Boolean = true,
    fillWidth: Boolean = true,
    icon: ((T) -> ImageVector)? = null,
    contentPadding: PaddingValues = ToggleButtonDefaults.contentPaddingFor(ToggleButtonDefaults.MinHeight),
) {
    val haptics = LocalHapticFeedback.current
    SegmentedPickerGroup(
        items = items,
        isItemSelected = { it in selectedItems },
        onItemCheckedChange = { item, _, _ ->
            val next = toggleMultiSelection(
                current = selectedItems,
                item = item,
                allowEmpty = allowEmpty,
            )
            if (next != selectedItems) {
                haptics.performHapticFeedback(PrismHaptics.tick)
                onSelectionChange(next)
            }
        },
        label = label,
        itemRole = Role.Checkbox,
        animationLabelPrefix = "multiSegmentedPicker",
        modifier = modifier,
        enabled = enabled,
        fillWidth = fillWidth,
        icon = icon,
        contentPadding = contentPadding,
    )
}
