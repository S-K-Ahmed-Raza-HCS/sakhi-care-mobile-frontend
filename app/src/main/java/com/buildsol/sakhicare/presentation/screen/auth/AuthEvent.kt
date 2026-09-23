package com.buildsol.sakhicare.presentation.screen.auth

import android.content.Context
import dagger.hilt.android.qualifiers.ActivityContext

sealed interface AuthEvent {

    data class Login(
        val email: String,
        val password: String
    ) : AuthEvent

    data class Signup(
        val email: String,
        val password: String,
        val name: String?
    ) : AuthEvent

    data class GoogleLogin( val context: Context) : AuthEvent

    data object ClearError : AuthEvent
}