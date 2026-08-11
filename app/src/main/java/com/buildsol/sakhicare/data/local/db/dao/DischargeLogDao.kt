package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.DischargeLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DischargeLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DischargeLogEntity)

    @Query("SELECT * FROM discharge_logs WHERE profileId = :profileId AND isMarkedForDeletion = 0 AND logDate BETWEEN :start AND :end ORDER BY logDate DESC")
    fun getInRange(profileId: String, start: Long, end: Long): Flow<List<DischargeLogEntity>>

    @Query("SELECT * FROM discharge_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<DischargeLogEntity>

    @Query("SELECT * FROM discharge_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): DischargeLogEntity?

    @Query("UPDATE discharge_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("DELETE FROM discharge_logs WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
