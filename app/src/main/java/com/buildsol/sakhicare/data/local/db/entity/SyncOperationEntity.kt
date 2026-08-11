package com.buildsol.sakhicare.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sync_operations")
data class SyncOperationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val entityId: String,
    val entityType: String,
    val operation: String,
    val createdAt: Long,
    val retryCount: Int = 0
)