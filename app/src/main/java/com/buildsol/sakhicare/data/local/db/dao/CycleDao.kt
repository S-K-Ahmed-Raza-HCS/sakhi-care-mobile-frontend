package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.CycleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CycleDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(cycle: CycleEntity)

    @Query("SELECT * FROM cycles WHERE profileId = :profileId AND isMarkedForDeletion = 0 ORDER BY startDate DESC")
    fun getAllCycles(profileId: String): Flow<List<CycleEntity>>

    @Query("SELECT * FROM cycles WHERE profileId = :profileId AND isMarkedForDeletion = 0 ORDER BY startDate DESC LIMIT 1")
    fun getCurrentCycle(profileId: String): Flow<CycleEntity?>

    @Query("SELECT * FROM cycles WHERE isSynced = 0")
    suspend fun getUnsynced(): List<CycleEntity>

    @Query("SELECT * FROM cycles WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CycleEntity?

    @Query("UPDATE cycles SET isSynced = 1 WHERE id IN (:ids)")
    suspend fun markSynced(ids: List<String>)

    @Query("DELETE FROM cycles WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<String>)
}
