package com.techflyers.compose.file.explorer.common.ui

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.PowerManager
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.graphics.blur.BlurStop
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Whether progressive blur effects are active for the current composition.
 * Provided by [com.techflyers.compose.file.explorer.theme.FileExplorerTheme].
 */
val LocalBlurEnabled = staticCompositionLocalOf { false }

enum class ProgressiveBlurDirection {
    TopToBottom,
    BottomToTop,
}

/**
 * Pure eligibility check for native progressive blur (Android 12+ RenderEffect,
 * disabled under battery saver or when turned off in Appearance settings).
 */
internal fun isProgressiveBlurEligible(
    sdkInt: Int,
    isPowerSaveMode: Boolean,
    userEnabled: Boolean,
): Boolean = sdkInt >= Build.VERSION_CODES.S && !isPowerSaveMode && userEnabled

@Composable
fun rememberProgressiveBlurEnabled(userEnabled: Boolean): Boolean {
    val context = LocalContext.current
    val powerManager = remember(context) {
        context.getSystemService(Context.POWER_SERVICE) as? PowerManager
    }
    var isPowerSaveMode by remember(powerManager) {
        mutableStateOf(powerManager?.isPowerSaveMode == true)
    }
    DisposableEffect(context, powerManager) {
        if (powerManager == null) return@DisposableEffect onDispose {}
        isPowerSaveMode = powerManager.isPowerSaveMode
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                isPowerSaveMode = powerManager.isPowerSaveMode
            }
        }
        val filter = IntentFilter(PowerManager.ACTION_POWER_SAVE_MODE_CHANGED)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose {
            runCatching { context.unregisterReceiver(receiver) }
        }
    }
    return isProgressiveBlurEligible(
        sdkInt = Build.VERSION.SDK_INT,
        isPowerSaveMode = isPowerSaveMode,
        userEnabled = userEnabled,
    )
}

/**
 * Builds vertical [BlurStop]s that confine progressive blur to the top and/or bottom edge bands
 * while keeping the middle content crisp (`0.dp`).
 */
internal fun buildEdgeBlurStops(
    maxRadius: Dp,
    topEdgeFraction: Float = 0f,
    bottomEdgeFraction: Float = 0f,
): List<BlurStop> {
    val clampedTop = topEdgeFraction.coerceIn(0f, 0.5f)
    val clampedBottom = bottomEdgeFraction.coerceIn(0f, 0.5f)
    if (maxRadius <= 0.dp || (clampedTop <= 0f && clampedBottom <= 0f)) return emptyList()

    val stops = mutableListOf<BlurStop>()
    if (clampedTop > 0f) {
        stops += BlurStop(0f, maxRadius)
        stops += BlurStop(clampedTop, 0.dp)
    } else {
        stops += BlurStop(0f, 0.dp)
    }
    if (clampedBottom > 0f) {
        val bottomStart = (1f - clampedBottom).coerceAtLeast(clampedTop)
        if (stops.last().fraction < bottomStart) {
            stops += BlurStop(bottomStart, 0.dp)
        }
        stops += BlurStop(1f, maxRadius)
    } else if (stops.last().fraction < 1f) {
        stops += BlurStop(1f, 0.dp)
    }
    return stops
}

/**
 * Applies native Compose UI 1.13.1 progressive vertical blur to the top and/or bottom edge bands
 * of an underlying content layer (never apply directly to foreground overlay controls).
 */
@Composable
fun Modifier.progressiveEdgeBlur(
    maxRadius: Dp = 16.dp,
    topEdgeFraction: Float = 0f,
    bottomEdgeFraction: Float = 0f,
    enabled: Boolean = LocalBlurEnabled.current,
): Modifier {
    if (!enabled) return this
    val stops = remember(maxRadius, topEdgeFraction, bottomEdgeFraction) {
        buildEdgeBlurStops(
            maxRadius = maxRadius,
            topEdgeFraction = topEdgeFraction,
            bottomEdgeFraction = bottomEdgeFraction,
        )
    }
    if (stops.isEmpty()) return this
    return this.blur(
        blurRadiusSpec = BlurRadiusSpec.verticalGradient(stops),
        edgeTreatment = BlurredEdgeTreatment.Unbounded,
    )
}

/**
 * Applies a vertical gradient scrim for overlay bars/headers, automatically softening when
 * [blurEnabled] is active on the underlying content layer.
 */
@Composable
fun Modifier.progressiveScrim(
    direction: ProgressiveBlurDirection = ProgressiveBlurDirection.TopToBottom,
    color: Color = MaterialTheme.colorScheme.surface,
    fallbackMaxAlpha: Float = 0.88f,
    blurTintAlpha: Float = 0.55f,
    blurEnabled: Boolean = LocalBlurEnabled.current,
): Modifier {
    val alpha = if (blurEnabled) blurTintAlpha else fallbackMaxAlpha
    val gradientColors = when (direction) {
        ProgressiveBlurDirection.TopToBottom -> listOf(
            color.copy(alpha = alpha),
            color.copy(alpha = 0f),
        )
        ProgressiveBlurDirection.BottomToTop -> listOf(
            color.copy(alpha = 0f),
            color.copy(alpha = alpha),
        )
    }
    return this.background(Brush.verticalGradient(gradientColors))
}
