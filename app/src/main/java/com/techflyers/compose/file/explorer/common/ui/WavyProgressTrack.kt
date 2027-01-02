package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.isActive
import kotlin.math.sin

internal const val DefaultWavyProgressPeriodSeconds = 2.2f

internal fun advanceWavyPhase(
    currentPhase: Float,
    dtSeconds: Float,
    periodSeconds: Float = DefaultWavyProgressPeriodSeconds,
): Float {
    val twoPi = (2.0 * Math.PI).toFloat()
    val radiansPerSecond = twoPi / periodSeconds
    return (currentPhase + dtSeconds * radiansPerSecond) % twoPi
}

@Composable
internal fun rememberWavyProgressPhase(
    active: Boolean,
    periodSeconds: Float = DefaultWavyProgressPeriodSeconds,
): State<Float> {
    val wavePhase = remember { Animatable(0f) }
    LaunchedEffect(active, periodSeconds) {
        if (active) {
            var lastTimeNanos = withFrameNanos { it }
            while (isActive) {
                val now = withFrameNanos { it }
                val dt = ((now - lastTimeNanos) / 1_000_000_000f).coerceIn(0f, 0.1f)
                lastTimeNanos = now
                wavePhase.snapTo(advanceWavyPhase(wavePhase.value, dt, periodSeconds))
            }
        }
    }
    return wavePhase.asState()
}

internal fun DrawScope.drawWavyActiveTrack(
    activeEnd: Float,
    centerY: Float,
    strokeWidth: Float,
    amplitudePx: Float,
    phase: Float,
    color: Color,
    path: Path = Path(),
) {
    if (amplitudePx < 0.15f) {
        drawLine(
            color = color,
            start = Offset(0f, centerY),
            end = Offset(activeEnd, centerY),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round,
        )
        return
    }
    val wavelengthPx = 80.dp.toPx()
    val taperPx = 18.dp.toPx()
    val twoPi = (2f * Math.PI).toFloat()
    val stepPx = 10f
    // Taper amplitude smoothly to zero at activeEnd so the curve attaches cleanly to the thumb center.
    fun taperedAmplitude(posX: Float): Float {
        val endTaper = ((activeEnd - posX) / taperPx).coerceIn(0f, 1f)
        val startTaper = (posX / (taperPx * 0.5f)).coerceIn(0f, 1f)
        return amplitudePx * endTaper * startTaper
    }
    path.rewind()
    var x = 0f
    var prevX = 0f
    var prevY = centerY + sin(-phase) * taperedAmplitude(0f)
    path.moveTo(prevX, prevY)
    while (x + stepPx < activeEnd) {
        x += stepPx
        val y = centerY + sin((x / wavelengthPx) * twoPi - phase) * taperedAmplitude(x)
        path.quadraticTo(prevX, prevY, (prevX + x) / 2f, (prevY + y) / 2f)
        prevX = x
        prevY = y
    }
    path.quadraticTo(prevX, prevY, activeEnd, centerY)
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}
