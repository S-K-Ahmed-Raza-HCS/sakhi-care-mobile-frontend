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
import timber.log.Timber
import javax.inject.Inject

class GoogleSignInManager @Inject constructor(
    context: Context
) {
    private val credentialManager = CredentialManager.create(context)

    suspend fun getIdToken(activityContext: Context): String {

        try {
            Timber.tag("GoogleAuth").d("1. Starting Google sign-in")

            Timber.tag("GoogleAuth").d("2. Client ID = ${BuildConfig.GOOGLE_AUTH_ID}")

            val googleIdOption = GetGoogleIdOption.Builder()
                .setServerClientId(
                    BuildConfig.GOOGLE_AUTH_ID
                )
                .setFilterByAuthorizedAccounts(false)
                .build()

            Timber.tag("GoogleAuth").d("3. GoogleIdOption created")

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            Timber.tag("GoogleAuth").d("4. Credential request created")

            val result = credentialManager.getCredential(
                context = activityContext,
                request = request
            )

            Timber.tag("GoogleAuth").d("5. Credential received")

            val credential = result.credential

            Timber.tag("GoogleAuth").d("6. Credential type = ${credential::class.java.name}")

            if (
                credential is CustomCredential &&
                credential.type ==
                GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
            ) {

                Timber.tag("GoogleAuth").d("7. Google ID credential detected")

                val googleCredential =
                    GoogleIdTokenCredential.createFrom(
                        credential.data
                    )

                Timber.tag("GoogleAuth")
                    .d("8. ID token received = ${googleCredential.idToken.isNotBlank()}")

                return googleCredential.idToken
            }

            throw IllegalStateException(
                "Unexpected Google credential: ${credential.type}"
            )

        } catch (e: Exception) {

            Timber.tag("GoogleAuth").e(e, "GOOGLE SIGN-IN FAILED")

            throw e
        }
    }
}