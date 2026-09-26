package com.buildsol.sakhicare.core.notification

import android.app.NotificationManager
import android.content.Context

class SakhiNotificationChannelManager(
    private val context: Context
) {

    fun createChannels() {

        val channel = android.app.NotificationChannel(
            NotificationChannel.GENERAL_ID,
            NotificationChannel.GENERAL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {

            description =
                NotificationChannel.GENERAL_DESCRIPTION
        }

        val notificationManager =
            context.getSystemService(
                NotificationManager::class.java
            )

        notificationManager.createNotificationChannel(channel)
    }
}