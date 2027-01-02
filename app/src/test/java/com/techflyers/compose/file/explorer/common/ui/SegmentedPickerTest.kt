package com.techflyers.compose.file.explorer.common.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class SegmentedPickerTest {

    @Test
    fun singleAndDegenerateCountsResolveToSingle() {
        assertEquals(SegmentedPosition.Single, segmentedPosition(index = 0, count = 1))
        assertEquals(SegmentedPosition.Single, segmentedPosition(index = 0, count = 0))
        assertEquals(SegmentedPosition.Single, segmentedPosition(index = 2, count = -1))
    }

    @Test
    fun twoItemsResolveToLeadingAndTrailing() {
        assertEquals(SegmentedPosition.Leading, segmentedPosition(index = 0, count = 2))
        assertEquals(SegmentedPosition.Trailing, segmentedPosition(index = 1, count = 2))
    }

    @Test
    fun multiItemsResolveLeadingMiddleAndTrailing() {
        assertEquals(SegmentedPosition.Leading, segmentedPosition(index = 0, count = 4))
        assertEquals(SegmentedPosition.Middle, segmentedPosition(index = 1, count = 4))
        assertEquals(SegmentedPosition.Middle, segmentedPosition(index = 2, count = 4))
        assertEquals(SegmentedPosition.Trailing, segmentedPosition(index = 3, count = 4))
    }

    @Test
    fun outOfBoundsIndicesClampToEdges() {
        assertEquals(SegmentedPosition.Leading, segmentedPosition(index = -2, count = 3))
        assertEquals(SegmentedPosition.Trailing, segmentedPosition(index = 5, count = 3))
    }

    @Test
    fun toggleMultiSelectionAddsAndRemovesWhenAllowEmpty() {
        assertEquals(setOf("a"), toggleMultiSelection(emptySet(), "a", allowEmpty = true))
        assertEquals(setOf("a", "b"), toggleMultiSelection(setOf("a"), "b", allowEmpty = true))
        assertEquals(emptySet<String>(), toggleMultiSelection(setOf("a"), "a", allowEmpty = true))
    }

    @Test
    fun toggleMultiSelectionRetainsLastItemWhenAllowEmptyIsFalse() {
        assertEquals(setOf("a"), toggleMultiSelection(setOf("a"), "a", allowEmpty = false))
        assertEquals(setOf("b"), toggleMultiSelection(setOf("a", "b"), "a", allowEmpty = false))
    }
}
