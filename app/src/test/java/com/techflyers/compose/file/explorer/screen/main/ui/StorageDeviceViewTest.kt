package com.techflyers.compose.file.explorer.screen.main.ui

import com.techflyers.compose.file.explorer.screen.main.tab.files.misc.StorageDeviceType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageDeviceViewTest {

    @Test
    fun rootStorageFullNeverWarnsAndShowsReadOnly() {
        val state = resolveStorageDisplayState(
            type = StorageDeviceType.ROOT,
            totalSize = 10_000L,
            usedSize = 10_000L,
        )
        assertEquals(0L, state.freeBytes)
        assertEquals(1f, state.progress, 0.001f)
        assertFalse(state.isWarning)
        assertTrue(state.showReadOnlyLabel)
    }

    @Test
    fun rootStorageAbove85PercentWithFreeSpaceDoesNotWarnOrHideFreeSpace() {
        val state = resolveStorageDisplayState(
            type = StorageDeviceType.ROOT,
            totalSize = 10_000L,
            usedSize = 9_200L,
        )
        assertEquals(800L, state.freeBytes)
        assertEquals(0.92f, state.progress, 0.001f)
        assertFalse(state.isWarning)
        assertFalse(state.showReadOnlyLabel)
    }

    @Test
    fun internalStorageWarnsAbove85PercentAndShowsFreeBytes() {
        val state = resolveStorageDisplayState(
            type = StorageDeviceType.INTERNAL_STORAGE,
            totalSize = 10_000L,
            usedSize = 9_000L,
        )
        assertEquals(1_000L, state.freeBytes)
        assertEquals(0.9f, state.progress, 0.001f)
        assertTrue(state.isWarning)
        assertFalse(state.showReadOnlyLabel)
    }

    @Test
    fun internalStorageAtOrBelow85PercentDoesNotWarn() {
        val state = resolveStorageDisplayState(
            type = StorageDeviceType.INTERNAL_STORAGE,
            totalSize = 10_000L,
            usedSize = 8_500L,
        )
        assertFalse(state.isWarning)
        assertFalse(state.showReadOnlyLabel)
    }

    @Test
    fun zeroTotalSizeProducesSafeZeroProgress() {
        val state = resolveStorageDisplayState(
            type = StorageDeviceType.USB_OTG,
            totalSize = 0L,
            usedSize = 0L,
        )
        assertEquals(0f, state.progress, 0.001f)
        assertEquals(0L, state.freeBytes)
        assertFalse(state.isWarning)
        assertFalse(state.showReadOnlyLabel)
    }
}
