package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties

val SegmentedMenuOuterRadius: Dp = 16.dp
internal const val SegmentedMenuMaxHeightCapDp: Float = 420f
internal const val SegmentedMenuViewportHeightFraction: Float = 0.5f

internal data class ScrollFadeEdges(
    val showTop: Boolean,
    val showBottom: Boolean,
)

/**
 * Computes which vertical fading edges should be shown for a scrollable menu viewport.
 * Both edges are hidden when the content fits without scrolling (`maxScrollValuePx <= 0`).
 */
internal fun computeScrollFadeEdges(
    scrollValuePx: Int,
    maxScrollValuePx: Int,
): ScrollFadeEdges {
    if (maxScrollValuePx <= 0) return ScrollFadeEdges(showTop = false, showBottom = false)
    val clamped = scrollValuePx.coerceIn(0, maxScrollValuePx)
    return ScrollFadeEdges(
        showTop = clamped > 0,
        showBottom = clamped < maxScrollValuePx,
    )
}

internal fun segmentedDropdownMaxHeightDp(
    screenHeightDp: Int,
    overrideMaxHeightDp: Float? = null,
): Float {
    if (overrideMaxHeightDp != null) return overrideMaxHeightDp.coerceAtLeast(0f)
    val safeScreenHeight = screenHeightDp.coerceAtLeast(0).toFloat()
    return minOf(SegmentedMenuMaxHeightCapDp, safeScreenHeight * SegmentedMenuViewportHeightFraction)
}

/**
 * Transparent M3 Expressive [DropdownMenu] shell wrapping rounded card-shaped items separated by
 * [SegmentedGroupGap]. Keeping the outer popup transparent prevents corner clipping and lets each
 * item own its surface color and shape cleanly across light and dynamic dark themes.
 */
@Composable
fun SegmentedDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: DpOffset = DpOffset(0.dp, 0.dp),
    scrollState: ScrollState = rememberScrollState(),
    properties: PopupProperties = PopupProperties(focusable = true),
    maxHeight: Dp = Dp.Unspecified,
    content: @Composable ColumnScope.() -> Unit,
) {
    val resolvedMaxHeight = segmentedDropdownMaxHeightDp(
        screenHeightDp = LocalConfiguration.current.screenHeightDp,
        overrideMaxHeightDp = if (maxHeight != Dp.Unspecified) maxHeight.value else null,
    ).dp
    val fadeEdges = computeScrollFadeEdges(
        scrollValuePx = scrollState.value,
        maxScrollValuePx = scrollState.maxValue,
    )
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismissRequest,
        modifier = modifier
            .heightIn(max = resolvedMaxHeight)
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                val fadeHeightPx = minOf(20.dp.toPx(), size.height * 0.25f)
                if (fadeHeightPx <= 0f) return@drawWithContent
                if (fadeEdges.showTop) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Transparent, Color.Black),
                            startY = 0f,
                            endY = fadeHeightPx,
                        ),
                        topLeft = Offset.Zero,
                        size = Size(width = size.width, height = fadeHeightPx),
                        blendMode = BlendMode.DstIn,
                    )
                }
                if (fadeEdges.showBottom) {
                    val startY = (size.height - fadeHeightPx).coerceAtLeast(0f)
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color.Black, Color.Transparent),
                            startY = startY,
                            endY = size.height,
                        ),
                        topLeft = Offset(x = 0f, y = startY),
                        size = Size(width = size.width, height = fadeHeightPx),
                        blendMode = BlendMode.DstIn,
                    )
                }
            },
        offset = offset,
        scrollState = scrollState,
        properties = properties,
        containerColor = Color.Transparent,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SegmentedGroupGap),
            content = content,
        )
    }
}

/**
 * Card-shaped item for use inside [SegmentedDropdownMenu]. Uses explicit `surfaceContainerHigh` /
 * `onSurface` (or `secondaryContainer` / `onSecondaryContainer` when [selected]) colors via
 * [MenuDefaults.itemColors] to avoid inverted contrast on dynamic dark themes.
 */
@Composable
fun SegmentedDropdownMenuItem(
    text: @Composable () -> Unit,
    onClick: () -> Unit,
    index: Int,
    count: Int,
    modifier: Modifier = Modifier,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    selected: Boolean = false,
    showSelectedCheckmark: Boolean = true,
    enabled: Boolean = true,
    containerColor: Color? = null,
    contentColor: Color? = null,
    outerRadius: Dp = SegmentedMenuOuterRadius,
    innerRadius: Dp = SegmentedInnerRadius,
    contentPadding: PaddingValues = MenuDefaults.DropdownMenuItemContentPadding,
) {
    val shape = segmentedCardShape(
        index = index,
        count = count,
        outerRadius = outerRadius,
        innerRadius = innerRadius,
    )
    val resolvedContainerColor = containerColor ?: if (selected) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val resolvedContentColor = contentColor ?: if (selected) {
        MaterialTheme.colorScheme.onSecondaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }
    val resolvedTrailingIcon: (@Composable () -> Unit)? = trailingIcon ?: if (selected && showSelectedCheckmark) {
        {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
            )
        }
    } else {
        null
    }

    DropdownMenuItem(
        text = text,
        onClick = onClick,
        modifier = modifier
            .clipSegmented(shape)
            .background(resolvedContainerColor),
        leadingIcon = leadingIcon,
        trailingIcon = resolvedTrailingIcon,
        enabled = enabled,
        colors = MenuDefaults.itemColors(
            textColor = resolvedContentColor,
            leadingIconColor = resolvedContentColor,
            trailingIconColor = resolvedContentColor,
        ),
        contentPadding = contentPadding,
    )
}
