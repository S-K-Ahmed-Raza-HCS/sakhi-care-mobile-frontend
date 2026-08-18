package com.buildsol.sakhicare.data.sync

import org.junit.Assert.*
import org.junit.Test

class SyncResultTest {

    @Test
    fun successfulSync_hasNoFailures() {
        val result = SyncResult(
            success = true,
            pushedCount = 3,
            pulledCount = 5,
            failedCount = 0
        )

        assertTrue(result.success)
        assertEquals(3, result.pushedCount)
        assertEquals(5, result.pulledCount)
        assertEquals(0, result.failedCount)
    }

    @Test
    fun failedSync_containsFailureInformation() {
        val result = SyncResult(
            success = false,
            pushedCount = 2,
            pulledCount = 0,
            failedCount = 1,
            errorMessage = "Network unavailable"
        )

        assertFalse(result.success)
        assertEquals(1, result.failedCount)
        assertEquals("Network unavailable", result.errorMessage)
    }
}
