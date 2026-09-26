package com.buildsol.sakhicare

import android.app.Application
import android.util.Log
import com.buildsol.sakhicare.core.notification.SakhiNotificationChannelManager
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MyApp : Application(){
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) { Timber.plant(Timber.DebugTree()) }
        SakhiNotificationChannelManager(this).createChannels()
        FirebaseMessaging.getInstance().token
            .addOnCompleteListener { task ->

                if (!task.isSuccessful) {
                    Timber.tag("SakhiFCM").e(task.exception, "Token retrieval failed")
                    return@addOnCompleteListener
                }

                Timber.tag("SakhiFCM").d("FCM Token: ${task.result}")
            }
    }
}