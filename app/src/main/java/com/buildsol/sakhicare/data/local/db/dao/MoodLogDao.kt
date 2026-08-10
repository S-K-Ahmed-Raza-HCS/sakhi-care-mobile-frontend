package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.buildsol.sakhicare.data.local.db.entity.MoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MoodLogEntity)

    @Query("SELECT * FROM mood_logs WHERE profileId = :profileId AND logDate BETWEEN :start AND :end ORDER BY logDate DESC")
    fun getInRange(profileId: String, start: Long, end: Long): Flow<List<MoodLogEntity>>

    @Query("SELECT * FROM mood_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<MoodLogEntity>

    @Query("UPDATE mood_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)
}