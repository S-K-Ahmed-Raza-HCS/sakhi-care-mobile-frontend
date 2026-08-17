package com.buildsol.sakhicare

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.buildsol.sakhicare.data.local.db.database.SakhiDatabase
import com.buildsol.sakhicare.data.local.db.entity.CycleEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class OfflineFirstRoomTest {

    private lateinit var db: SakhiDatabase
    private val profileId = "profile-test"

    @Before
    fun setup() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            SakhiDatabase::class.java
        ).allowMainThreadQueries().build()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun localWrite_isImmediatelyAvailable_withoutNetwork() = runBlocking {
        db.cycleDao().insert(
            CycleEntity(
                id = "cycle-1",
                profileId = profileId,
                startDate = 1_000L,
                endDate = null,
                avgCycleLength = 28,
                avgPeriodLength = 5,
                updatedAt = 1_000L,
                isSynced = false,
                isMarkedForDeletion = false
            )
        )

        val result = db.cycleDao().getAllCycles(profileId).first()

        Assert.assertEquals(1, result.size)
        Assert.assertEquals("cycle-1", result.first().id)
        Assert.assertFalse(result.first().isSynced)
    }

    @Test
    fun localWrite_isDetectedAsUnsynced() = runBlocking {
        db.cycleDao().insert(
            CycleEntity(
                id = "cycle-2",
                profileId = profileId,
                startDate = 2_000L,
                endDate = null,
                avgCycleLength = 28,
                avgPeriodLength = 5,
                updatedAt = 2_000L,
                isSynced = false,
                isMarkedForDeletion = false
            )
        )

        val pending = db.cycleDao().getUnsynced()

        Assert.assertEquals(1, pending.size)
        Assert.assertEquals("cycle-2", pending.first().id)
    }

    @Test
    fun successfulPush_removesRecordFromUnsynced() = runBlocking {
        db.cycleDao().insert(
            CycleEntity(
                id = "cycle-3",
                profileId = profileId,
                startDate = 3_000L,
                endDate = null,
                avgCycleLength = 28,
                avgPeriodLength = 5,
                updatedAt = 3_000L,
                isSynced = false,
                isMarkedForDeletion = false
            )
        )

        db.cycleDao().markSynced(listOf("cycle-3"))

        Assert.assertTrue(db.cycleDao().getUnsynced().isEmpty())
        Assert.assertTrue(db.cycleDao().getAllCycles(profileId).first().first().isSynced)
    }

    @Test
    fun markedForDeletion_isHiddenFromUi_butRemainsInRoom() = runBlocking {
        db.cycleDao().insert(
            CycleEntity(
                id = "cycle-4",
                profileId = profileId,
                startDate = 4_000L,
                endDate = null,
                avgCycleLength = 28,
                avgPeriodLength = 5,
                updatedAt = 4_000L,
                isSynced = false,
                isMarkedForDeletion = true
            )
        )

        // Your normal UI query must exclude isMarkedForDeletion = true.
        val visible = db.cycleDao().getAllCycles(profileId).first()
        Assert.assertTrue(visible.isEmpty())

        // But the physical row must remain until the server confirms deletion.
        Assert.assertNotNull(db.cycleDao().getById("cycle-4"))

        // It must also remain pending for SyncManager.
        Assert.assertTrue(db.cycleDao().getUnsynced().first().isMarkedForDeletion)
    }

    @Test
    fun serverConfirmedDeletion_removesLocalRecord() = runBlocking {
        db.cycleDao().insert(
            CycleEntity(
                id = "cycle-5",
                profileId = profileId,
                startDate = 5_000L,
                endDate = null,
                avgCycleLength = 28,
                avgPeriodLength = 5,
                updatedAt = 5_000L,
                isSynced = false,
                isMarkedForDeletion = true
            )
        )

        // Represents SyncManager receiving a successful delete response.
        db.cycleDao().markSynced(listOf("cycle-5"))
        db.cycleDao().deleteByIds(listOf("cycle-5"))

        Assert.assertNull(db.cycleDao().getById("cycle-5"))
    }
}