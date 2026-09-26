package com.buildsol.sakhicare.core.notification.navigation

import android.content.Intent
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.invoke
import com.buildsol.sakhicare.core.navigation.AppDestination
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DeepLinkHandler @Inject constructor(
    private val appDeepLinks: AppDeepLinks
) {

    fun handle(intent: Intent?) : AppDestination? {
        if (intent == null) return null

        val request = DeepLinkRequest(intent)

        val key = AppDeepLinks.match(request)
            ?: return null

        return key
    }
}