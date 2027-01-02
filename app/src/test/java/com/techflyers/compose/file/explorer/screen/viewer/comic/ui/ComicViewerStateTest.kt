package com.techflyers.compose.file.explorer.screen.viewer.comic.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class ComicViewerStateTest {

    @Test
    fun screenStateResolvesLoadingErrorEmptyAndContent() {
        assertEquals(
            ComicViewerScreenState.Loading,
            resolveComicViewerScreenState(isLoading = true, errorMessage = null, pageCount = 0),
        )
        assertEquals(
            ComicViewerScreenState.Error,
            resolveComicViewerScreenState(isLoading = false, errorMessage = "Corrupt archive", pageCount = 0),
        )
        assertEquals(
            ComicViewerScreenState.Empty,
            resolveComicViewerScreenState(isLoading = false, errorMessage = null, pageCount = 0),
        )
        assertEquals(
            ComicViewerScreenState.Empty,
            resolveComicViewerScreenState(isLoading = false, errorMessage = null, pageCount = -1),
        )
        assertEquals(
            ComicViewerScreenState.Content,
            resolveComicViewerScreenState(isLoading = false, errorMessage = null, pageCount = 12),
        )
    }

    @Test
    fun tapZonesSplitScreenIntoThirds() {
        assertEquals(ComicTapZone.Previous, resolveComicTapZone(0f))
        assertEquals(ComicTapZone.Previous, resolveComicTapZone(0.32f))
        assertEquals(ComicTapZone.ToggleControls, resolveComicTapZone(0.33f))
        assertEquals(ComicTapZone.ToggleControls, resolveComicTapZone(0.50f))
        assertEquals(ComicTapZone.ToggleControls, resolveComicTapZone(0.67f))
        assertEquals(ComicTapZone.Next, resolveComicTapZone(0.68f))
        assertEquals(ComicTapZone.Next, resolveComicTapZone(1f))
    }
}
