package com.techflyers.compose.file.explorer.screen.viewer.video.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoScrubberGeometryTest {

    @Test
    fun zeroProgressSuppressesActiveTrackAndClampsThumbLeft() {
        val g = computeVideoScrubberGeometry(
            progress = 0f,
            trackWidth = 300f,
            thumbWidth = 16f,
            strokeWidth = 12f,
            gap = 0f,
        )
        assertEquals(0f, g.clampedProgress, 0.0001f)
        assertEquals(0f, g.activeX, 0.0001f)
        assertEquals(0f, g.thumbLeft, 0.0001f)
        assertFalse(g.shouldDrawActive)
        assertTrue(g.shouldDrawInactive)
    }

    @Test
    fun nearZeroProgressSuppressesOverlappingActiveCap() {
        val g = computeVideoScrubberGeometry(
            progress = 0.01f, // activeX = 3f < capRadius 6f
            trackWidth = 300f,
            thumbWidth = 16f,
            strokeWidth = 12f,
            gap = 0f,
        )
        assertFalse(g.shouldDrawActive)
        assertTrue(g.shouldDrawInactive)
        assertEquals(0f, g.thumbLeft, 0.0001f)
    }

    @Test
    fun fullProgressSuppressesInactiveTrackAndClampsThumbRight() {
        val g = computeVideoScrubberGeometry(
            progress = 1f,
            trackWidth = 300f,
            thumbWidth = 16f,
            strokeWidth = 12f,
            gap = 0f,
        )
        assertEquals(1f, g.clampedProgress, 0.0001f)
        assertEquals(300f, g.activeX, 0.0001f)
        assertEquals(284f, g.thumbLeft, 0.0001f)
        assertTrue(g.shouldDrawActive)
        assertFalse(g.shouldDrawInactive)
    }

    @Test
    fun nearFullProgressSuppressesOverlappingInactiveCap() {
        val g = computeVideoScrubberGeometry(
            progress = 0.99f, // remaining = 3f < capRadius 6f
            trackWidth = 300f,
            thumbWidth = 16f,
            strokeWidth = 12f,
            gap = 0f,
        )
        assertTrue(g.shouldDrawActive)
        assertFalse(g.shouldDrawInactive)
        assertEquals(284f, g.thumbLeft, 0.0001f)
    }

    @Test
    fun midpointWithGapSplitsTracksSymmetrically() {
        val g = computeVideoScrubberGeometry(
            progress = 0.5f,
            trackWidth = 400f,
            thumbWidth = 10f,
            strokeWidth = 12f,
            gap = 8f,
        )
        assertEquals(200f, g.activeX, 0.0001f)
        assertEquals(192f, g.activeEnd, 0.0001f)
        assertEquals(208f, g.inactiveStart, 0.0001f)
        assertEquals(195f, g.thumbLeft, 0.0001f)
        assertTrue(g.shouldDrawActive)
        assertTrue(g.shouldDrawInactive)
    }

    @Test
    fun outOfRangeAndNanProgressClampSafely() {
        val nan = computeVideoScrubberGeometry(Float.NaN, 200f, 12f, 8f, 0f)
        assertEquals(0f, nan.clampedProgress, 0.0001f)
        assertFalse(nan.shouldDrawActive)

        val negative = computeVideoScrubberGeometry(-0.4f, 200f, 12f, 8f, 0f)
        assertEquals(0f, negative.clampedProgress, 0.0001f)
        assertEquals(0f, negative.thumbLeft, 0.0001f)

        val over = computeVideoScrubberGeometry(1.7f, 200f, 12f, 8f, 0f)
        assertEquals(1f, over.clampedProgress, 0.0001f)
        assertEquals(188f, over.thumbLeft, 0.0001f)

        val zeroWidth = computeVideoScrubberGeometry(0.5f, 0f, 12f, 8f, 4f)
        assertEquals(0f, zeroWidth.activeX, 0.0001f)
        assertEquals(0f, zeroWidth.thumbLeft, 0.0001f)
        assertFalse(zeroWidth.shouldDrawActive)
        assertFalse(zeroWidth.shouldDrawInactive)
    }

    @Test
    fun interpolateAdvancesSmoothlyBetweenTicksWhenPlaying() {
        val base = interpolateScrubberProgress(
            anchorPositionMs = 2_000L,
            elapsedSinceAnchorMs = 0L,
            durationMs = 10_000L,
            isPlaying = true,
        )
        val mid = interpolateScrubberProgress(
            anchorPositionMs = 2_000L,
            elapsedSinceAnchorMs = 125L,
            durationMs = 10_000L,
            isPlaying = true,
        )
        val fast = interpolateScrubberProgress(
            anchorPositionMs = 2_000L,
            elapsedSinceAnchorMs = 200L,
            durationMs = 10_000L,
            isPlaying = true,
            playbackSpeed = 2f,
        )
        assertEquals(0.2f, base, 0.0001f)
        assertEquals(0.2125f, mid, 0.0001f)
        assertEquals(0.24f, fast, 0.0001f)
    }

    @Test
    fun interpolateFreezesWhenPausedAndCapsExtrapolation() {
        val paused = interpolateScrubberProgress(
            anchorPositionMs = 3_000L,
            elapsedSinceAnchorMs = 250L,
            durationMs = 10_000L,
            isPlaying = false,
        )
        val stalled = interpolateScrubberProgress(
            anchorPositionMs = 3_000L,
            elapsedSinceAnchorMs = 5_000L,
            durationMs = 10_000L,
            isPlaying = true,
            maxExtrapolationMs = 500L,
        )
        assertEquals(0.3f, paused, 0.0001f)
        assertEquals(0.35f, stalled, 0.0001f)
    }

    @Test
    fun interpolateClampsToUnitRangeAndZeroDuration() {
        assertEquals(0f, interpolateScrubberProgress(5_000L, 100L, 0L, isPlaying = true), 0.0001f)
        assertEquals(0f, interpolateScrubberProgress(-500L, 0L, 10_000L, isPlaying = false), 0.0001f)
        assertEquals(1f, interpolateScrubberProgress(9_900L, 400L, 10_000L, isPlaying = true), 0.0001f)
    }

    @Test
    fun shouldSnapScrubberAnchorDetectsSeekAndDiscontinuity() {
        assertFalse(shouldSnapScrubberAnchor(previousAnchorMs = 5_000L, incomingPositionMs = 5_100L))
        assertFalse(shouldSnapScrubberAnchor(previousAnchorMs = 5_000L, incomingPositionMs = 5_250L))
        assertTrue(shouldSnapScrubberAnchor(previousAnchorMs = 5_000L, incomingPositionMs = 4_900L))
        assertTrue(shouldSnapScrubberAnchor(previousAnchorMs = 5_000L, incomingPositionMs = 6_500L))
    }
}
