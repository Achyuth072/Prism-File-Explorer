package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.border
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/**
 * Emphasizes a surface (such as a matched Settings search row) with an animated
 * primary tint and border honoring [MaterialTheme.motionScheme].
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun Modifier.highlight(
    active: Boolean,
    shape: Shape = MaterialTheme.shapes.extraSmall,
): Modifier {
    val motionScheme = MaterialTheme.motionScheme
    val overlayColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f) else Color.Transparent,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "highlightOverlay",
    )
    val borderColor by animateColorAsState(
        targetValue = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else Color.Transparent,
        animationSpec = motionScheme.defaultEffectsSpec(),
        label = "highlightBorder",
    )
    return this
        .drawWithContent {
            drawContent()
            if (overlayColor.alpha > 0f) {
                drawRect(color = overlayColor)
            }
        }
        .border(width = 1.5.dp, color = borderColor, shape = shape)
}
