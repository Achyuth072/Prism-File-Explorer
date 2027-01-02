package com.techflyers.compose.file.explorer.common.ui

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val SegmentedOuterRadius: Dp = 24.dp
val SegmentedInnerRadius: Dp = 4.dp
val SegmentedGroupGap: Dp = 2.dp

private val DefaultSingleShape = RoundedCornerShape(SegmentedOuterRadius)
private val DefaultFirstShape = RoundedCornerShape(
    topStart = SegmentedOuterRadius,
    topEnd = SegmentedOuterRadius,
    bottomEnd = SegmentedInnerRadius,
    bottomStart = SegmentedInnerRadius,
)
private val DefaultMiddleShape = RoundedCornerShape(SegmentedInnerRadius)
private val DefaultLastShape = RoundedCornerShape(
    topStart = SegmentedInnerRadius,
    topEnd = SegmentedInnerRadius,
    bottomEnd = SegmentedOuterRadius,
    bottomStart = SegmentedOuterRadius,
)

/**
 * Returns a Material 3 Expressive segmented card shape for a row at [index] in a group of [count]
 * items. Default radii (`24.dp` outer / `4.dp` inner) reuse pre-allocated instances with zero
 * allocation per row.
 */
fun segmentedCardShape(
    index: Int,
    count: Int,
    outerRadius: Dp = SegmentedOuterRadius,
    innerRadius: Dp = SegmentedInnerRadius,
): RoundedCornerShape {
    if (outerRadius == SegmentedOuterRadius && innerRadius == SegmentedInnerRadius) {
        return when {
            count <= 1 -> DefaultSingleShape
            index <= 0 -> DefaultFirstShape
            index >= count - 1 -> DefaultLastShape
            else -> DefaultMiddleShape
        }
    }
    val top = if (count <= 1 || index <= 0) outerRadius else innerRadius
    val bottom = if (count <= 1 || index >= count - 1) outerRadius else innerRadius
    return RoundedCornerShape(
        topStart = top,
        topEnd = top,
        bottomEnd = bottom,
        bottomStart = bottom,
    )
}

/**
 * Clips a [RoundedCornerShape] safely across API levels. On API 33+, native [clip] handles
 * non-uniform corner radii directly; below API 33, a cached [Path] clip prevents squared end
 * corners from `Outline.setRoundRect`.
 */
fun Modifier.clipSegmented(shape: RoundedCornerShape): Modifier =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        clip(shape)
    } else {
        drawWithCache {
            val outline = shape.createOutline(size, layoutDirection, this)
            val path = if (outline is Outline.Rounded) {
                Path().apply { addRoundRect(outline.roundRect) }
            } else {
                null
            }
            onDrawWithContent {
                if (path != null) {
                    clipPath(path) { this@onDrawWithContent.drawContent() }
                } else {
                    drawContent()
                }
            }
        }
    }

/**
 * Layer-only press morph modifier for grouped cards and action rows. Animates corner radius via
 * [MaterialTheme.motionScheme]'s `fastSpatialSpec` (automatically honoring `disableSpringEffect`)
 * inside [graphicsLayer] to avoid recomposition, clamping against spring overshoot below `0.dp`.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.pressMorphClip(
    interactionSource: InteractionSource,
    defaultRadius: Dp = SegmentedOuterRadius,
    pressedRadius: Dp = 12.dp,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val animatedRadius by animateDpAsState(
        targetValue = if (isPressed) pressedRadius else defaultRadius,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "pressMorphRadius",
    )
    return graphicsLayer {
        val clampedPx = animatedRadius.coerceAtLeast(0.dp).toPx()
        shape = RoundedCornerShape(clampedPx)
        clip = true
    }
}

/**
 * Layer-only press morph modifier that interpolates each corner of [shape] toward [pressedRadius]
 * using [MaterialTheme.motionScheme]'s `fastSpatialSpec` (honoring `disableSpringEffect`). Avoids
 * clip-intersection freezing on non-uniform segmented cards and stays API < 33 safe via [Path]
 * clipping.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.pressMorphClip(
    interactionSource: InteractionSource,
    shape: RoundedCornerShape,
    pressedRadius: Dp = 12.dp,
): Modifier {
    val isPressed by interactionSource.collectIsPressedAsState()
    val progress by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = MaterialTheme.motionScheme.fastSpatialSpec(),
        label = "pressMorphProgress",
    )
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        graphicsLayer {
            if (progress == 0f) {
                this.shape = shape
            } else {
                val pressedPx = pressedRadius.toPx()
                fun lerpCorner(corner: CornerSize): Float {
                    val base = corner.toPx(size, this)
                    return (base + (pressedPx - base) * progress).coerceAtLeast(0f)
                }
                this.shape = RoundedCornerShape(
                    topStart = lerpCorner(shape.topStart),
                    topEnd = lerpCorner(shape.topEnd),
                    bottomEnd = lerpCorner(shape.bottomEnd),
                    bottomStart = lerpCorner(shape.bottomStart),
                )
            }
            clip = true
        }
    } else {
        drawWithContent {
            val pressedPx = pressedRadius.toPx()
            fun lerpCorner(corner: CornerSize): Float {
                val base = corner.toPx(size, this)
                return (base + (pressedPx - base) * progress).coerceAtLeast(0f)
            }
            val topStart = lerpCorner(shape.topStart)
            val topEnd = lerpCorner(shape.topEnd)
            val bottomEnd = lerpCorner(shape.bottomEnd)
            val bottomStart = lerpCorner(shape.bottomStart)
            val path = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = 0f,
                        top = 0f,
                        right = size.width,
                        bottom = size.height,
                        topLeftCornerRadius = CornerRadius(topStart),
                        topRightCornerRadius = CornerRadius(topEnd),
                        bottomRightCornerRadius = CornerRadius(bottomEnd),
                        bottomLeftCornerRadius = CornerRadius(bottomStart),
                    )
                )
            }
            clipPath(path) { this@drawWithContent.drawContent() }
        }
    }
}
