package com.buildsol.sakhicare.core.notification.mapper

import com.buildsol.sakhicare.core.notification.model.AppNotification
import com.buildsol.sakhicare.core.notification.model.NotificationType
import com.google.firebase.messaging.RemoteMessage

object NotificationMapper {

    fun map(
        message: RemoteMessage
    ): AppNotification? {

        val data = message.data

        val type = data["type"]
            ?.let { value ->
                runCatching {
                    NotificationType.valueOf(value)
                }.getOrNull()
            }
            ?: NotificationType.GENERAL

        val title = data["title"]
            ?: message.notification?.title
            ?: return null

        val body = data["body"]
            ?: message.notification?.body
            ?: return null

        return AppNotification(
            id = data["notificationId"],
            type = type,
            title = title,
            body = body,
            deepLink = data["deepLink"],
            entityId = data["entityId"]
        )
    }
}