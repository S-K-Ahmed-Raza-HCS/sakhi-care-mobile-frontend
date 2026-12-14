package com.sakhicare.app.data.local.datastore

interface TokenProvider {
    fun getAccessToken(): String?
}