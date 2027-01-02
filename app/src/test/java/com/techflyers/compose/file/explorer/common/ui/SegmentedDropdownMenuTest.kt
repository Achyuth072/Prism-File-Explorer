package com.techflyers.compose.file.explorer.common.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SegmentedDropdownMenuTest {

    @Test
    fun compactPhoneUsesHalfViewportHeight() {
        assertEquals(320f, segmentedDropdownMaxHeightDp(screenHeightDp = 640), 0.01f)
        assertEquals(400f, segmentedDropdownMaxHeightDp(screenHeightDp = 800), 0.01f)
    }

    @Test
    fun tallPhoneAndTabletClampAtCap() {
        assertEquals(420f, segmentedDropdownMaxHeightDp(screenHeightDp = 915), 0.01f)
        assertEquals(420f, segmentedDropdownMaxHeightDp(screenHeightDp = 1280), 0.01f)
    }

    @Test
    fun explicitOverrideWinsOverDefaultClamp() {
        assertEquals(260f, segmentedDropdownMaxHeightDp(screenHeightDp = 915, overrideMaxHeightDp = 260f), 0.01f)
        assertEquals(600f, segmentedDropdownMaxHeightDp(screenHeightDp = 915, overrideMaxHeightDp = 600f), 0.01f)
    }

    @Test
    fun nonPositiveValuesClampToZero() {
        assertEquals(0f, segmentedDropdownMaxHeightDp(screenHeightDp = 0), 0.01f)
        assertEquals(0f, segmentedDropdownMaxHeightDp(screenHeightDp = -400), 0.01f)
        assertEquals(0f, segmentedDropdownMaxHeightDp(screenHeightDp = 800, overrideMaxHeightDp = -20f), 0.01f)
    }

    @Test
    fun fadeEdgesHiddenWhenContentFits() {
        assertEquals(ScrollFadeEdges(showTop = false, showBottom = false), computeScrollFadeEdges(0, 0))
        assertEquals(ScrollFadeEdges(showTop = false, showBottom = false), computeScrollFadeEdges(10, -5))
    }

    @Test
    fun fadeEdgesTrackTopMiddleBottomAndClampOutOfRange() {
        val top = computeScrollFadeEdges(scrollValuePx = 0, maxScrollValuePx = 200)
        val mid = computeScrollFadeEdges(scrollValuePx = 100, maxScrollValuePx = 200)
        val bottom = computeScrollFadeEdges(scrollValuePx = 200, maxScrollValuePx = 200)
        val under = computeScrollFadeEdges(scrollValuePx = -50, maxScrollValuePx = 200)
        val over = computeScrollFadeEdges(scrollValuePx = 400, maxScrollValuePx = 200)

        assertFalse(top.showTop)
        assertTrue(top.showBottom)
        assertTrue(mid.showTop)
        assertTrue(mid.showBottom)
        assertTrue(bottom.showTop)
        assertFalse(bottom.showBottom)
        assertEquals(top, under)
        assertEquals(bottom, over)
    }
}
