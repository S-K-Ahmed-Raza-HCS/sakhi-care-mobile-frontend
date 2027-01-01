package com.sakhicare.app

import android.app.Application
import com.sakhicare.app.core.notification.SakhiNotificationChannelManager
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class MyApp : Application()