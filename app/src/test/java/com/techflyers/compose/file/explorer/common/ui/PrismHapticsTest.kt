package com.techflyers.compose.file.explorer.common.ui

import android.os.Build
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PrismHapticsTest {

    @Test
    fun resolveTickAndSliderTickUseSegmentConstantsOnApi34Plus() {
        assertEquals(
            HapticFeedbackType.SegmentTick,
            PrismHaptics.resolveTick(Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackType.SegmentFrequentTick,
            PrismHaptics.resolveSliderTick(Build.VERSION_CODES.UPSIDE_DOWN_CAKE),
        )
        assertEquals(
            HapticFeedbackType.TextHandleMove,
            PrismHaptics.resolveTick(Build.VERSION_CODES.TIRAMISU),
        )
        assertEquals(
            HapticFeedbackType.TextHandleMove,
            PrismHaptics.resolveSliderTick(Build.VERSION_CODES.TIRAMISU),
        )
    }

    @Test
    fun resolveConfirmAndRejectUseApi30ConstantsWithFallbacks() {
        assertEquals(
            HapticFeedbackType.Confirm,
            PrismHaptics.resolveConfirm(Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackType.Reject,
            PrismHaptics.resolveReject(Build.VERSION_CODES.R),
        )
        assertEquals(
            HapticFeedbackType.ContextClick,
            PrismHaptics.resolveConfirm(Build.VERSION_CODES.Q),
        )
        assertEquals(
            HapticFeedbackType.LongPress,
            PrismHaptics.resolveReject(Build.VERSION_CODES.Q),
        )
    }

    @Test
    fun gatePassesThroughWhenEnabledAndSuppressesWhenDisabled() {
        val recorded = mutableListOf<HapticFeedbackType>()
        val delegate = object : HapticFeedback {
            override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) {
                recorded += hapticFeedbackType
            }
        }

        val enabledGate = PrismHaptics.gate(delegate, enabled = true)
        assertSame(delegate, enabledGate)
        enabledGate.performHapticFeedback(PrismHaptics.click)
        assertEquals(listOf(PrismHaptics.click), recorded)

        val disabledGate = PrismHaptics.gate(delegate, enabled = false)
        disabledGate.performHapticFeedback(PrismHaptics.heavy)
        assertEquals(listOf(PrismHaptics.click), recorded)
    }
}
