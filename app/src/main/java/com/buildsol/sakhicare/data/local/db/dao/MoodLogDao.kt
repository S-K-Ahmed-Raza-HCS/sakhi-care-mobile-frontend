package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.MoodLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MoodLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: MoodLogEntity)

    @Query("SELECT * FROM mood_logs WHERE profileId = :profileId AND isMarkedForDeletion = 0 AND logDate BETWEEN :start AND :end ORDER BY logDate DESC")
    fun getInRange(profileId: String, start: Long, end: Long): Flow<List<MoodLogEntity>>

    @Query("SELECT * FROM mood_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<MoodLogEntity>

    @Query("SELECT * FROM mood_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): MoodLogEntity?

    @Query("UPDATE mood_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("DELETE FROM mood_logs WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
