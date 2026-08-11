package com.buildsol.sakhicare.data.sync

data class SyncResult(
    val success: Boolean,
    val pushedCount: Int = 0,
    val pulledCount: Int = 0,
    val failedCount: Int = 0,
    val errorMessage: String? = null
)
