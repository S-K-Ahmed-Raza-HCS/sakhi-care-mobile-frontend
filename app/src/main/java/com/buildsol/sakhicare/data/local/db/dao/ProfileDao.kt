package com.buildsol.sakhicare.data.local.db.dao

import androidx.room.*
import com.buildsol.sakhicare.data.local.db.entity.ProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(profile: ProfileEntity)

    @Query("SELECT * FROM profiles LIMIT 1")
    fun getActiveProfile(): Flow<ProfileEntity?>
}