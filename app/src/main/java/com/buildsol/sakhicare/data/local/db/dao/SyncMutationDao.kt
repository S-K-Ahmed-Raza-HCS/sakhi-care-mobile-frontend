package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*

@Dao
interface SyncMutationDao {
    @Query("UPDATE cycles SET isSynced = 0, isMarkedForDeletion = 1 WHERE id = :id")
    suspend fun markCycleDeleted(id: String)

    @Query("UPDATE mood_logs SET isSynced = 0, isMarkedForDeletion = 1 WHERE id = :id")
    suspend fun markMoodLogDeleted(id: String)

    @Query("UPDATE flow_logs SET isSynced = 0, isMarkedForDeletion = 1 WHERE id = :id")
    suspend fun markFlowLogDeleted(id: String)

    @Query("UPDATE discharge_logs SET isSynced = 0, isMarkedForDeletion = 1 WHERE id = :id")
    suspend fun markDischargeLogDeleted(id: String)

    @Query("UPDATE pain_logs SET isSynced = 0, isMarkedForDeletion = 1 WHERE id = :id")
    suspend fun markPainLogDeleted(id: String)
}
