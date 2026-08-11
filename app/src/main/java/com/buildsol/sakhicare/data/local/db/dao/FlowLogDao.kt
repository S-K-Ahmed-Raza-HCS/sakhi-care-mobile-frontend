package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.FlowLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FlowLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: FlowLogEntity)

    @Query("SELECT * FROM flow_logs WHERE profileId = :profileId AND isMarkedForDeletion = 0 AND logDate BETWEEN :start AND :end ORDER BY logDate DESC")
    fun getInRange(profileId: String, start: Long, end: Long): Flow<List<FlowLogEntity>>

    @Query("SELECT * FROM flow_logs WHERE isSynced = 0")
    suspend fun getUnsynced(): List<FlowLogEntity>

    @Query("SELECT * FROM flow_logs WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): FlowLogEntity?

    @Query("UPDATE flow_logs SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("DELETE FROM flow_logs WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
