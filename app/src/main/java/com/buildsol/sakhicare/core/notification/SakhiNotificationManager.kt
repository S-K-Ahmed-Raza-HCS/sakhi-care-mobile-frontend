package com.buildsol.sakhicare.core.notification

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.buildsol.sakhicare.MainActivity
import com.buildsol.sakhicare.R
import com.buildsol.sakhicare.core.notification.model.AppNotification
import javax.inject.Inject
import kotlin.jvm.java
import androidx.core.net.toUri

class SakhiNotificationManager @Inject constructor(
    private val context: Context
) {

    fun show(notification: AppNotification) {

        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val pendingIntent =
            createPendingIntent(notification)

        val builder =
            NotificationCompat.Builder(
                context,
                NotificationChannel.GENERAL_ID
            )
                .setSmallIcon(R.drawable.sakhi_care_flower)
                .setContentTitle(notification.title)
                .setContentText(notification.body)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)

        pendingIntent?.let {
            builder.setContentIntent(it)
        }

        NotificationManagerCompat
            .from(context)
            .notify(
                notification.id?.hashCode()
                    ?: System.currentTimeMillis().toInt(),
                builder.build()
            )
    }

    private fun createPendingIntent(
        notification: AppNotification
    ): PendingIntent? {

        val deepLink = notification.deepLink
            ?: return null

        val intent = Intent(
            Intent.ACTION_VIEW,
            deepLink.toUri(),
            context,
            MainActivity::class.java
        ).apply {
            flags =
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        return PendingIntent.getActivity(
            context,
            notification.id?.hashCode()
                ?: deepLink.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )
    }
}