package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.SyncMetadataEntity

@Dao
interface SyncMetadataDao {
    @Query("SELECT lastSyncedAt FROM sync_metadata WHERE `key` = :key LIMIT 1")
    suspend fun getLastSyncedAt(key: String): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(metadata: SyncMetadataEntity)
}
