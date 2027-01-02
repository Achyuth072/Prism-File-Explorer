package com.techflyers.compose.file.explorer.common.ui

import android.os.Build
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType

/**
 * Centralized Material 3 Expressive haptic feedback vocabulary with API-level fallbacks
 * and a global [gate] wrapper wired into `FileExplorerTheme` via `LocalHapticFeedback`.
 */
object PrismHaptics {

    private object NoOpHapticFeedback : HapticFeedback {
        override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
    }

    /** Subtle discrete tick for segmented pickers, tabs, and snapped steps. */
    val tick: HapticFeedbackType
        get() = resolveTick(Build.VERSION.SDK_INT)

    /** Light frequent tick for continuous sliders, scrubbers, and fast-scroll handles. */
    val sliderTick: HapticFeedbackType
        get() = resolveSliderTick(Build.VERSION.SDK_INT)

    /** Positive confirmation feedback (e.g., unlock succeeded, bookmark saved). */
    val confirm: HapticFeedbackType
        get() = resolveConfirm(Build.VERSION.SDK_INT)

    /** Negative / error feedback (e.g., wrong PIN, invalid action). */
    val reject: HapticFeedbackType
        get() = resolveReject(Build.VERSION.SDK_INT)

    /** Standard click / selection feedback. */
    val click: HapticFeedbackType = HapticFeedbackType.ContextClick

    /** Heavy / long-press feedback (e.g., drag start, multi-select activation). */
    val heavy: HapticFeedbackType = HapticFeedbackType.LongPress

    internal fun resolveTick(sdkInt: Int): HapticFeedbackType =
        if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackType.SegmentTick
        } else {
            HapticFeedbackType.TextHandleMove
        }

    internal fun resolveSliderTick(sdkInt: Int): HapticFeedbackType =
        if (sdkInt >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            HapticFeedbackType.SegmentFrequentTick
        } else {
            HapticFeedbackType.TextHandleMove
        }

    internal fun resolveConfirm(sdkInt: Int): HapticFeedbackType =
        if (sdkInt >= Build.VERSION_CODES.R) {
            HapticFeedbackType.Confirm
        } else {
            HapticFeedbackType.ContextClick
        }

    internal fun resolveReject(sdkInt: Int): HapticFeedbackType =
        if (sdkInt >= Build.VERSION_CODES.R) {
            HapticFeedbackType.Reject
        } else {
            HapticFeedbackType.LongPress
        }

    /**
     * Returns [delegate] when [enabled] is true, or a no-op [HapticFeedback] when false.
     */
    fun gate(delegate: HapticFeedback, enabled: Boolean): HapticFeedback =
        if (enabled) delegate else NoOpHapticFeedback
}
