package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildsol.sakhicare.data.local.db.entity.PainLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PainLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: PainLogEntity)

    @Query("SELECT * FROM pain_logs WHERE profileId = :profileId AND logDate BETWEEN :start AND :end ORDER BY logDate DESC")
    fun getInRange(profileId: String, start: Long, end: Long): Flow<List<PainLogEntity>>

    @Query("SELECT * FROM pain_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<PainLogEntity>

    @Query("UPDATE pain_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}