package com.sakhicare.app.data.local.datastore

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object DataStoreKey {

    val USER_ID = stringPreferencesKey("user_id")

    val ACCESS_TOKEN = stringPreferencesKey("access_token")

    val AUTHENTICATED = booleanPreferencesKey("authenticated")

    val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")

    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")

    val FERTILE_WINDOW_ENABLED = booleanPreferencesKey("fertile_window_enabled")

    val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
    val SESSION_ID = stringPreferencesKey("session_id")

    val LAST_OPENED_TIME = longPreferencesKey("last_opened_time")
    val CURRENT_STREAK = intPreferencesKey("current_streak")

    val STREAK_POPUP_SEEN = booleanPreferencesKey("streak_popup_seen")
}