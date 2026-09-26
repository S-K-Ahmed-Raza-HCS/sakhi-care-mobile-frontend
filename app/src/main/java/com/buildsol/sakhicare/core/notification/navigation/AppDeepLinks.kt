package com.buildsol.sakhicare.core.notification.navigation

import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.deeplink.DeepLinkRequest
import androidx.navigation3.runtime.deeplink.DeepLinkUri
import androidx.navigation3.runtime.deeplink.UriDeepLinkMatcher
import com.buildsol.sakhicare.core.navigation.AppDestination
import kotlinx.serialization.serializer

object AppDeepLinks {

    val appointment = UriDeepLinkMatcher(
        DeepLinkUri("sakhicare.com/appointment/{appointmentId}"),
        serializer<AppDestination.Splash>()
    )

    val notification = UriDeepLinkMatcher(
        DeepLinkUri("sakhicare.com/notification/{notificationId}"),
        serializer<AppDestination.Splash>()
    )

    val matchers = listOf(
        appointment,
        notification
    )

    fun match(request: DeepLinkRequest): AppDestination? {
        val match = AppDeepLinks.matchers
            .mapNotNull { matcher ->
                matcher.match(request)
            }
            .maxOrNull()
        return match?.key
    }
}