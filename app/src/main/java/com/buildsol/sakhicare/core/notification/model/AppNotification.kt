package com.buildsol.sakhicare.core.notification.model

data class AppNotification(
    val id: String?,
    val type: NotificationType,
    val title: String,
    val body: String,
    val deepLink: String? = null,
    val entityId: String? = null
)