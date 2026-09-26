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
            Log.d("GoogleAuth", "1. Starting Google sign-in")

            Log.d(
                "GoogleAuth",
                "2. Client ID = ${BuildConfig.GOOGLE_AUTH_ID}"
            )

            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(
                    BuildConfig.GOOGLE_AUTH_ID
                )
                .setFilterByAuthorizedAccounts(false)
                .build()

            Log.d("GoogleAuth", "3. GoogleIdOption created")

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            Log.d("GoogleAuth", "4. Credential request created")

            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            Log.d("GoogleAuth", "5. Credential received")

            val credential = result.credential

            Log.d(
                "GoogleAuth",
                "6. Credential type = ${credential::class.java.name}"
            )

            if (
                credential is CustomCredential &&
                credential.type ==
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                Log.d("GoogleAuth", "7. Google ID credential detected")

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(
                        credential.data
                    )

                Log.d(
                    "GoogleAuth",
                    "8. ID token received = ${googleCredential.idToken.isNotBlank()}"
                )

                return googleCredential.idToken
            }

            throw IllegalStateException(
                "Unexpected Google credential: ${credential.type}"
            )

        } catch (e: Exception) {

            Log.e(
                "GoogleAuth",
                "GOOGLE SIGN-IN FAILED",
                e
            )

            throw e
        }
    }
}