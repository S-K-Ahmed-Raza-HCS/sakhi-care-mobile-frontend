package com.sakhicare.app.data.local.encryptedProfleStore

import android.content.Context
import com.sakhicare.app.domain.model.RememberMeProfile
import com.sakhicare.app.domain.repository.ProfileStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import android.annotation.SuppressLint
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

class EncryptedProfileStorage(
    context: Context
) : ProfileStorage {

    private val preferences = context.getSharedPreferences(
        "sakhicare_secure_storage",
        Context.MODE_PRIVATE
    )

    companion object {
        private const val KEY_PAYLOAD = "profile_payload"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12
        private const val TAG_SIZE = 128
    }

    override suspend fun getProfile(): RememberMeProfile? =
        withContext(Dispatchers.IO) {

            val encrypted = preferences.getString(KEY_PAYLOAD, null)
                ?: return@withContext null

            val combined = Base64.decode(encrypted, Base64.NO_WRAP)

            require(combined.size > IV_SIZE) {
                "Invalid encrypted profile payload"
            }

            val iv = combined.copyOfRange(0, IV_SIZE)
            val ciphertext = combined.copyOfRange(
                IV_SIZE,
                combined.size
            )

            val cipher = Cipher.getInstance(TRANSFORMATION)

            cipher.init(
                Cipher.DECRYPT_MODE,
                getOrCreateKey(),
                GCMParameterSpec(TAG_SIZE, iv)
            )

            val decrypted = cipher.doFinal(ciphertext)

            val json = JSONObject(
                decrypted.toString(Charsets.UTF_8)
            )

            RememberMeProfile(
                email = json.getString("email"),
                password = json.getString("password")
            )
        }

    @SuppressLint("UseKtx")
    override suspend fun saveProfile(profile: RememberMeProfile) {
        withContext(Dispatchers.IO) {

            val json = JSONObject().apply {
                put("email", profile.email)
                put("password", profile.password)
            }.toString()

            val cipher = Cipher.getInstance(TRANSFORMATION)

            cipher.init(
                Cipher.ENCRYPT_MODE,
                getOrCreateKey()
            )

            val encrypted = cipher.doFinal(
                json.toByteArray(Charsets.UTF_8)
            )

            val combined = cipher.iv + encrypted

            val encoded = Base64.encodeToString(
                combined,
                Base64.NO_WRAP
            )

            check(
                preferences.edit()
                    .putString(KEY_PAYLOAD, encoded)
                    .commit()
            ) {
                "Unable to save profile"
            }
        }
    }

    @SuppressLint("UseKtx")
    override suspend fun clearProfile() {
        withContext(Dispatchers.IO) {

            check(
                preferences.edit()
                    .remove(KEY_PAYLOAD)
                    .commit()
            ) {
                "Unable to clear profile"
            }
        }
    }

    private fun getOrCreateKey(): SecretKey {

        val keyStore = KeyStore.getInstance(
            ANDROID_KEYSTORE
        ).apply {
            load(null)
        }

        keyStore.getKey(
            NetworkConfig.TOKEN_KEY_ALIAS,
            null
        )?.let {
            return it as SecretKey
        }

        val generator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            ANDROID_KEYSTORE
        )

        generator.init(
            KeyGenParameterSpec.Builder(
                NetworkConfig.TOKEN_KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or
                    KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(
                    KeyProperties.ENCRYPTION_PADDING_NONE
                )
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
        )

        return generator.generateKey()
    }
}

object NetworkConfig {
    const val TOKEN_KEY_ALIAS = "sakhicare_auth_key"
}