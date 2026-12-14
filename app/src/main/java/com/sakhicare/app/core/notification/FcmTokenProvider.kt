package com.sakhicare.app.core.notification

interface FcmTokenProvider {

    suspend fun getToken(): String

}