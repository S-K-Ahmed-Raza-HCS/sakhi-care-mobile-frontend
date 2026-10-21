package com.buildsol.sakhicare.data.local.datastore

interface TokenProvider {
    fun getAccessToken(): String?
}