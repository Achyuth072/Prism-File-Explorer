package com.techflyers.compose.file.explorer.common.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Test

class SegmentedShapeTest {

    private val density = Density(1f)
    private val size = Size(200f, 100f)

    private fun assertCorners(shape: RoundedCornerShape, top: Dp, bottom: Dp) {
        val topPx = with(density) { top.toPx() }
        val bottomPx = with(density) { bottom.toPx() }
        assertEquals(topPx, shape.topStart.toPx(size, density), 0.01f)
        assertEquals(topPx, shape.topEnd.toPx(size, density), 0.01f)
        assertEquals(bottomPx, shape.bottomEnd.toPx(size, density), 0.01f)
        assertEquals(bottomPx, shape.bottomStart.toPx(size, density), 0.01f)
    }

    @Test
    fun singleItemUsesOuterRadiusOnAllCorners() {
        assertCorners(segmentedCardShape(index = 0, count = 1), 24.dp, 24.dp)
        assertCorners(segmentedCardShape(index = 0, count = 0), 24.dp, 24.dp)
        assertCorners(segmentedCardShape(index = 2, count = -3), 24.dp, 24.dp)
    }

    @Test
    fun multiItemGroupAssignsFirstMiddleAndLastCorners() {
        assertCorners(segmentedCardShape(index = 0, count = 4), 24.dp, 4.dp)
        assertCorners(segmentedCardShape(index = 1, count = 4), 4.dp, 4.dp)
        assertCorners(segmentedCardShape(index = 2, count = 4), 4.dp, 4.dp)
        assertCorners(segmentedCardShape(index = 3, count = 4), 4.dp, 24.dp)
    }

    @Test
    fun defaultRadiiReuseCachedInstances() {
        assertSame(segmentedCardShape(0, 1), segmentedCardShape(0, 0))
        assertSame(segmentedCardShape(0, 3), segmentedCardShape(0, 5))
        assertSame(segmentedCardShape(1, 3), segmentedCardShape(2, 5))
        assertSame(segmentedCardShape(2, 3), segmentedCardShape(4, 5))

        assertNotSame(segmentedCardShape(0, 3), segmentedCardShape(1, 3))
        assertNotSame(segmentedCardShape(0, 3), segmentedCardShape(2, 3))
        assertNotSame(segmentedCardShape(0, 1), segmentedCardShape(0, 3))
    }

    @Test
    fun customRadiiApplyWithoutUsingDefaultCache() {
        val first = segmentedCardShape(index = 0, count = 2, outerRadius = 20.dp, innerRadius = 6.dp)
        val last = segmentedCardShape(index = 1, count = 2, outerRadius = 20.dp, innerRadius = 6.dp)
        val single = segmentedCardShape(index = 0, count = 1, outerRadius = 20.dp, innerRadius = 6.dp)

        assertCorners(first, 20.dp, 6.dp)
        assertCorners(last, 6.dp, 20.dp)
        assertCorners(single, 20.dp, 20.dp)
        assertNotSame(first, segmentedCardShape(index = 0, count = 2))
    }
}
