package com.buildsol.sakhicare.data.auth

import android.content.Context
import android.util.Log
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import com.buildsol.sakhicare.BuildConfig
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import javax.inject.Inject

class GoogleSignInManager @Inject constructor(
    context: Context
) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun getIdToken(activityContext: Context): String {

        try {
            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(
                    BuildConfig.GOOGLE_AUTH_ID
                )
                .setFilterByAuthorizedAccounts(false)
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )
            val credential = result.credential
            if (
                credential is CustomCredential &&
                credential.type ==
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {
                try {
                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(
                            credential.data
                        )

                    return googleCredential.idToken

                } catch (e: GoogleIdTokenParsingException) {
                    throw IllegalStateException("Invalid Google ID token", e)
                }
            }

            throw IllegalStateException(
                "Unexpected Google credential"
            )

        } catch (e: Exception) {
            throw e
        }
    }
}