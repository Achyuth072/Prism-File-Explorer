package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

private const val DEFAULT_CONTINUOUS_BUCKETS = 20

internal fun clampSliderValue(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>
): Float {
    if (valueRange.endInclusive <= valueRange.start) return valueRange.start
    return value.coerceIn(valueRange.start, valueRange.endInclusive)
}

internal fun resolveStepSize(
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    stepSize: Float? = null
): Float {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return 0f
    if (stepSize != null && stepSize > 0f) return stepSize
    if (steps > 0) return span / (steps + 1)
    return (span / DEFAULT_CONTINUOUS_BUCKETS).coerceAtLeast(0.01f)
}

internal fun stepSliderValue(
    current: Float,
    deltaSteps: Int,
    valueRange: ClosedFloatingPointRange<Float>,
    stepSize: Float
): Float {
    val clampedCurrent = clampSliderValue(current, valueRange)
    if (valueRange.endInclusive <= valueRange.start || stepSize <= 0f || deltaSteps == 0) {
        return clampedCurrent
    }
    val raw = clampedCurrent + deltaSteps * stepSize
    val snapped = valueRange.start + ((raw - valueRange.start) / stepSize).roundToInt() * stepSize
    return clampSliderValue(snapped, valueRange)
}

internal fun quantizedHapticBucket(
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int = 0,
    stepSize: Float? = null,
    continuousBuckets: Int = DEFAULT_CONTINUOUS_BUCKETS
): Int {
    val span = valueRange.endInclusive - valueRange.start
    if (span <= 0f) return 0
    val clamped = clampSliderValue(value, valueRange)
    return when {
        steps > 0 -> (((clamped - valueRange.start) / span) * (steps + 1)).roundToInt()
        stepSize != null && stepSize > 0f -> ((clamped - valueRange.start) / stepSize).roundToInt()
        else -> (((clamped - valueRange.start) / span) * continuousBuckets.coerceAtLeast(1)).roundToInt()
    }
}

/**
 * Bare Material 3 1.5.0 [Slider] backed by [SliderState] with quantized [PrismHaptics.sliderTick]
 * feedback on step transitions. Use directly for compact inline viewer tracks, or use
 * [ExpressiveSliderRow] for labeled settings/dialog rows.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpressiveSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    stepSize: Float? = null,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors()
) {
    val safeRange = if (valueRange.endInclusive > valueRange.start) {
        valueRange
    } else {
        valueRange.start..(valueRange.start + 1f)
    }
    val clampedValue = clampSliderValue(value, safeRange)
    val sliderState = remember(safeRange.start, safeRange.endInclusive, steps) {
        SliderState(
            clampedValue,
            steps.coerceAtLeast(0),
            safeRange
        )
    }
    val haptic = LocalHapticFeedback.current
    var lastBucket by remember(safeRange.start, safeRange.endInclusive, steps, stepSize) {
        mutableIntStateOf(quantizedHapticBucket(clampedValue, safeRange, steps, stepSize))
    }

    LaunchedEffect(clampedValue, sliderState, safeRange, steps, stepSize) {
        if (abs(sliderState.value - clampedValue) > 1e-4f) {
            sliderState.value = clampedValue
        }
        lastBucket = quantizedHapticBucket(clampedValue, safeRange, steps, stepSize)
    }

    Slider(
        state = sliderState,
        onValueChange = { next ->
            sliderState.value = next
            val bucket = quantizedHapticBucket(next, safeRange, steps, stepSize)
            if (bucket != lastBucket) {
                lastBucket = bucket
                haptic.performHapticFeedback(PrismHaptics.sliderTick)
            }
            onValueChange(next)
        },
        modifier = modifier,
        enabled = enabled,
        onValueChangeFinished = onValueChangeFinished,
        colors = colors
    )
}

/**
 * Shared Material 3 Expressive slider row with a tabular-numeral (`tnum`) value pill,
 * quantized [PrismHaptics.sliderTick] haptics, and optional `+/-` stepper buttons.
 */
@Composable
fun ExpressiveSliderRow(
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    modifier: Modifier = Modifier,
    valueLabel: String = value.roundToInt().toString(),
    supportingText: String? = null,
    steps: Int = 0,
    stepSize: Float? = null,
    showSteppers: Boolean = false,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
    colors: SliderColors = SliderDefaults.colors(),
    labelColor: Color = MaterialTheme.colorScheme.onSurface
) {
    val clampedValue = clampSliderValue(value, valueRange)
    val resolvedStep = remember(valueRange, steps, stepSize) {
        resolveStepSize(valueRange, steps, stepSize)
    }
    val haptic = LocalHapticFeedback.current

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = labelColor,
                modifier = Modifier.weight(1f, fill = false)
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Text(
                    text = valueLabel,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }
        }

        if (!supportingText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = supportingText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (showSteppers) {
                SliderStepperButton(
                    icon = Icons.Rounded.Remove,
                    contentDescription = "Decrease $label",
                    enabled = enabled && clampedValue > valueRange.start + 1e-4f,
                    onStep = {
                        val next = stepSliderValue(clampedValue, -1, valueRange, resolvedStep)
                        if (next != clampedValue) {
                            haptic.performHapticFeedback(PrismHaptics.sliderTick)
                            onValueChange(next)
                            onValueChangeFinished?.invoke()
                        }
                    },
                )
            }

            ExpressiveSlider(
                value = clampedValue,
                onValueChange = onValueChange,
                valueRange = valueRange,
                modifier = Modifier.weight(1f),
                steps = steps,
                stepSize = stepSize,
                enabled = enabled,
                onValueChangeFinished = onValueChangeFinished,
                colors = colors
            )

            if (showSteppers) {
                SliderStepperButton(
                    icon = Icons.Rounded.Add,
                    contentDescription = "Increase $label",
                    enabled = enabled && clampedValue < valueRange.endInclusive - 1e-4f,
                    onStep = {
                        val next = stepSliderValue(clampedValue, +1, valueRange, resolvedStep)
                        if (next != clampedValue) {
                            haptic.performHapticFeedback(PrismHaptics.sliderTick)
                            onValueChange(next)
                            onValueChangeFinished?.invoke()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun SliderStepperButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onStep: () -> Unit,
) {
    FilledTonalIconButton(
        onClick = onStep,
        enabled = enabled,
        modifier = Modifier.size(32.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp)
        )
    }
}
