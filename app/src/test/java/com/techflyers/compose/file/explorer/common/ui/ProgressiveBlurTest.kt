package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressiveBlurTest {

    @Test
    fun eligibleOnApi31PlusWhenNotPowerSaveAndUserEnabled() {
        assertTrue(isProgressiveBlurEligible(sdkInt = 31, isPowerSaveMode = false, userEnabled = true))
        assertTrue(isProgressiveBlurEligible(sdkInt = 35, isPowerSaveMode = false, userEnabled = true))
    }

    @Test
    fun ineligibleBelowApi31() {
        assertFalse(isProgressiveBlurEligible(sdkInt = 30, isPowerSaveMode = false, userEnabled = true))
        assertFalse(isProgressiveBlurEligible(sdkInt = 29, isPowerSaveMode = false, userEnabled = true))
    }

    @Test
    fun ineligibleInPowerSaveMode() {
        assertFalse(isProgressiveBlurEligible(sdkInt = 34, isPowerSaveMode = true, userEnabled = true))
    }

    @Test
    fun ineligibleWhenUserDisabled() {
        assertFalse(isProgressiveBlurEligible(sdkInt = 34, isPowerSaveMode = false, userEnabled = false))
    }

    @Test
    fun buildEdgeBlurStopsConfinesBlurToRequestedEdges() {
        assertTrue(buildEdgeBlurStops(maxRadius = 16.dp, topEdgeFraction = 0f, bottomEdgeFraction = 0f).isEmpty())
        assertTrue(buildEdgeBlurStops(maxRadius = 0.dp, topEdgeFraction = 0.2f).isEmpty())

        val topOnly = buildEdgeBlurStops(maxRadius = 14.dp, topEdgeFraction = 0.12f)
        assertEquals(3, topOnly.size)
        assertEquals(0f, topOnly[0].fraction, 1e-4f)
        assertEquals(14.dp, topOnly[0].radius)
        assertEquals(0.12f, topOnly[1].fraction, 1e-4f)
        assertEquals(0.dp, topOnly[1].radius)
        assertEquals(1f, topOnly[2].fraction, 1e-4f)
        assertEquals(0.dp, topOnly[2].radius)

        val bothEdges = buildEdgeBlurStops(maxRadius = 16.dp, topEdgeFraction = 0.14f, bottomEdgeFraction = 0.16f)
        assertEquals(4, bothEdges.size)
        assertEquals(16.dp, bothEdges.first().radius)
        assertEquals(0.dp, bothEdges[1].radius)
        assertEquals(0.dp, bothEdges[2].radius)
        assertEquals(16.dp, bothEdges.last().radius)
    }
}
