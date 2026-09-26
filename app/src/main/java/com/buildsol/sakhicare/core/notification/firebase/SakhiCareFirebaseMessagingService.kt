package com.buildsol.sakhicare.core.notification.firebase

import android.content.ContentValues.TAG
import android.util.Log
import com.buildsol.sakhicare.core.notification.SakhiNotificationManager
import com.buildsol.sakhicare.core.notification.mapper.NotificationMapper
import com.buildsol.sakhicare.core.notification.model.AppNotification
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import dagger.hilt.android.AndroidEntryPoint
import timber.log.Timber
import javax.inject.Inject


@AndroidEntryPoint
class SakhiCareFirebaseMessagingService(): FirebaseMessagingService() {

    @Inject
    lateinit var notificationManager: SakhiNotificationManager

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val notification = NotificationMapper.map(message)

        if (notification == null) {
            Timber.tag(TAG).w("Unable to map FCM message: ${message.data}")
            return
        }

        notificationManager.show(notification)


        Timber.tag(TAG).d("Notification received: $notification")

        Timber.tag(TAG).d("FCM message received")

        Timber.tag(TAG).d("From: ${message.from}")

        Timber.tag(TAG).d("Data: ${message.data}")

        message.notification?.let {
            Timber.tag(TAG).d("Title: ${it.title}")
            Timber.tag(TAG).d("Body: ${it.body}")
        }


    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Timber.tag(TAG).d("New token : $token")

        // here we will update the token saved in backend through post
        // whenever the token changes
    }
}