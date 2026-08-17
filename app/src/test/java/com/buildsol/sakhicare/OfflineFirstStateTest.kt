package com.buildsol.sakhicare

import com.buildsol.sakhicare.data.local.db.entity.CycleEntity
import org.junit.Assert
import org.junit.Test

class OfflineFirstStateTest {

    @Test
    fun newLocalRecord_isPendingUpload() {
        val entity = testEntity(
            isSynced = false,
            isMarkedForDeletion = false
        )

        Assert.assertFalse(entity.isSynced)
        Assert.assertFalse(entity.isMarkedForDeletion)
    }

    @Test
    fun offlineDeletion_isPendingDelete() {
        val entity = testEntity(
            isSynced = false,
            isMarkedForDeletion = true
        )

        Assert.assertFalse(entity.isSynced)
        Assert.assertTrue(entity.isMarkedForDeletion)
    }

    @Test
    fun syncedRecord_isClean() {
        val entity = testEntity(
            isSynced = true,
            isMarkedForDeletion = false
        )

        Assert.assertTrue(entity.isSynced)
        Assert.assertFalse(entity.isMarkedForDeletion)
    }

    private fun testEntity(
        isSynced: Boolean,
        isMarkedForDeletion: Boolean
    ) = CycleEntity(
        id = "cycle-test",
        profileId = "profile-test",
        startDate = 1L,
        endDate = null,
        avgCycleLength = 28,
        avgPeriodLength = 5,
        updatedAt = 1L,
        isSynced = isSynced,
        isMarkedForDeletion = isMarkedForDeletion
    )
}