package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pain_logs")
data class PainLogEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val logDate: Long,
    val zone: String,
    val intensityLevel: Int,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isMarkedForDeletion: Boolean = false
)
