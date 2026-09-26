package com.buildsol.sakhicare.core.notification.firebase

import com.buildsol.sakhicare.core.notification.FcmTokenProvider
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseFcmTokenProvider @Inject constructor() :
    FcmTokenProvider {

    override suspend fun getToken(): String {
        return FirebaseMessaging
            .getInstance()
            .token
            .await()
    }
}