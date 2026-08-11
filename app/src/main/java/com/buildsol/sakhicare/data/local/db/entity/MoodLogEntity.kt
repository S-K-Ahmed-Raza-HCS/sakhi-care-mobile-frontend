package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mood_logs")
data class MoodLogEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val cycleId: String?,
    val logDate: Long,
    val stressLevel: Int,
    val moodLabel: String,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isMarkedForDeletion: Boolean = false
)
