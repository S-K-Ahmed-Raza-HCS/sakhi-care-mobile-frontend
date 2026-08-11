package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discharge_logs")
data class DischargeLogEntity(
    @PrimaryKey val id: String,
    val profileId: String,
    val logDate: Long,
    val colorCategory: String,
    val shade: String,
    val texture: String?,
    val odor: String?,
    val updatedAt: Long,
    val isSynced: Boolean = false,
    val isMarkedForDeletion: Boolean = false
)
