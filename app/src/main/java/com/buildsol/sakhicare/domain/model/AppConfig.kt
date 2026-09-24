package com.buildsol.sakhicare.domain.model

data class AppConfig(
    val isUnderMaintenance: Boolean,
    val minAppVersion: String,
    val latestAppVersion: String,
    val maintenanceMessage: String?
)