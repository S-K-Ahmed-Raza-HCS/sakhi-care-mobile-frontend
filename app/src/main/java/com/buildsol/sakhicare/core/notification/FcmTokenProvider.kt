package com.buildsol.sakhicare.core.notification

interface FcmTokenProvider {

    suspend fun getToken(): String

}