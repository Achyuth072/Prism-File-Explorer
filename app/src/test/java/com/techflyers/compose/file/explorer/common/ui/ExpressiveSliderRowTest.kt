package com.techflyers.compose.file.explorer.common.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressiveSliderRowTest {

    @Test
    fun clampSliderValue_clampsOutOfBoundsAndHandlesDegenerateRange() {
        assertEquals(20f, clampSliderValue(5f, 20f..100f), 1e-4f)
        assertEquals(100f, clampSliderValue(150f, 20f..100f), 1e-4f)
        assertEquals(55f, clampSliderValue(55f, 20f..100f), 1e-4f)
        assertEquals(10f, clampSliderValue(25f, 10f..10f), 1e-4f)
    }

    @Test
    fun resolveStepSize_prefersExplicitStepSizeThenStepsThenDefaultBuckets() {
        assertEquals(5f, resolveStepSize(20f..100f, steps = 15, stepSize = 5f), 1e-4f)
        assertEquals(5f, resolveStepSize(20f..100f, steps = 15, stepSize = null), 1e-4f)
        assertEquals(4f, resolveStepSize(20f..100f, steps = 0, stepSize = null), 1e-4f)
        assertEquals(0f, resolveStepSize(10f..10f, steps = 5, stepSize = 1f), 1e-4f)
    }

    @Test
    fun stepSliderValue_stepsAndSnapsWithinBounds() {
        // Increment and decrement by explicit integer step
        assertEquals(85f, stepSliderValue(80f, +1, 20f..100f, 5f), 1e-4f)
        assertEquals(75f, stepSliderValue(80f, -1, 20f..100f, 5f), 1e-4f)

        // Clamps at lower and upper bounds
        assertEquals(20f, stepSliderValue(20f, -1, 20f..100f, 5f), 1e-4f)
        assertEquals(100f, stepSliderValue(100f, +1, 20f..100f, 5f), 1e-4f)
        assertEquals(100f, stepSliderValue(98f, +1, 20f..100f, 5f), 1e-4f)

        // Snaps fractional steps cleanly (e.g., opacity 0.08..0.85 with 0.05 step)
        assertEquals(0.28f, stepSliderValue(0.23f, +1, 0.08f..0.85f, 0.05f), 1e-4f)
    }

    @Test
    fun quantizedHapticBucket_quantizesDiscreteAndContinuousRanges() {
        // Discrete steps = 15 over 20..100 -> 16 intervals of 5
        assertEquals(0, quantizedHapticBucket(20f, 20f..100f, steps = 15))
        assertEquals(1, quantizedHapticBucket(25f, 20f..100f, steps = 15))
        assertEquals(16, quantizedHapticBucket(100f, 20f..100f, steps = 15))

        // Explicit stepSize without steps
        assertEquals(3, quantizedHapticBucket(35f, 20f..70f, steps = 0, stepSize = 5f))

        // Continuous range defaults to 20 buckets
        assertEquals(0, quantizedHapticBucket(0f, 0f..100f))
        assertEquals(10, quantizedHapticBucket(50f, 0f..100f))
        assertEquals(20, quantizedHapticBucket(100f, 0f..100f))
    }
}
