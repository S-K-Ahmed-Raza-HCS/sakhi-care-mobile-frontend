package com.buildsol.sakhicare.data.sync

interface AuthTokenProvider {
    suspend fun getAccessToken(): String?
}
