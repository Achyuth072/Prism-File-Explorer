package com.techflyers.compose.file.explorer.screen.main.tab.files.holder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.file.AccessDeniedException

class DirectoryListingPolicyTest {

    @Test
    fun systemDirectoryDetectionExcludesUserStorage() {
        assertTrue(isSystemDirectoryPath("/apex"))
        assertTrue(isSystemDirectoryPath("/data/app"))
        assertTrue(isSystemDirectoryPath("/"))
        assertFalse(isSystemDirectoryPath("/storage/emulated/0"))
        assertFalse(isSystemDirectoryPath("/storage"))
        assertFalse(isSystemDirectoryPath("/sdcard/Download"))
        assertFalse(isSystemDirectoryPath("/sdcard"))
    }

    @Test
    fun shizukuFallbackRunsOnNullOrEmptySystemDirectoryWhenPrivileged() {
        assertTrue(shouldAttemptShizukuFallback("/apex", isPrivileged = true, localItemsCount = null))
        assertTrue(shouldAttemptShizukuFallback("/apex", isPrivileged = true, localItemsCount = 0))
        assertFalse(shouldAttemptShizukuFallback("/apex", isPrivileged = true, localItemsCount = 5))
        assertFalse(shouldAttemptShizukuFallback("/apex", isPrivileged = false, localItemsCount = null))
        assertFalse(shouldAttemptShizukuFallback("/storage/emulated/0/Empty", isPrivileged = true, localItemsCount = 0))
        assertTrue(shouldAttemptShizukuFallback("/storage/emulated/0/Android/data", isPrivileged = true, localItemsCount = null))
    }

    @Test
    fun classifyFailureDistinguishesEmptyFolderFromAccessDenied() {
        assertEquals(
            DirectoryListingFailure.NONE,
            classifyDirectoryListingFailure(
                path = "/storage/emulated/0/Empty",
                localError = null,
                localReturnedNull = false,
                localCanRead = true,
                resultIsEmpty = true,
            )
        )
        assertEquals(
            DirectoryListingFailure.ACCESS_DENIED,
            classifyDirectoryListingFailure(
                path = "/apex",
                localError = AccessDeniedException("/apex"),
                localReturnedNull = true,
                localCanRead = false,
                resultIsEmpty = true,
            )
        )
        assertEquals(
            DirectoryListingFailure.ACCESS_DENIED,
            classifyDirectoryListingFailure(
                path = "/apex",
                localError = null,
                localReturnedNull = false,
                localCanRead = true,
                resultIsEmpty = true,
                shizukuAccessDenied = true,
            )
        )
        assertEquals(
            DirectoryListingFailure.NONE,
            classifyDirectoryListingFailure(
                path = "/apex",
                localError = SecurityException("denied"),
                localReturnedNull = true,
                localCanRead = false,
                resultIsEmpty = false,
                shizukuAccessDenied = true,
            )
        )
        assertEquals(
            DirectoryListingFailure.ACCESS_DENIED,
            classifyDirectoryListingFailure(
                path = "/data/system",
                localError = null,
                localReturnedNull = true,
                localCanRead = true,
                resultIsEmpty = true,
            )
        )
    }

    @Test
    fun permissionDeniedErrorRecognizesAccessDeniedAndMessages() {
        assertTrue(isPermissionDeniedError(AccessDeniedException("/apex")))
        assertTrue(isPermissionDeniedError(SecurityException("no permission")))
        assertTrue(isPermissionDeniedError(RuntimeException("open failed: EACCES (Permission denied)")))
        assertTrue(isPermissionDeniedError(RuntimeException("wrapper", RuntimeException("Operation not permitted"))))
        assertFalse(isPermissionDeniedError(RuntimeException("No such file or directory")))
        assertFalse(isPermissionDeniedError(null))
    }
}
