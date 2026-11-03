
package com.buildsol.sakhicare.core.network

import android.util.Base64
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class PayloadEncryptionInterceptor(
    private val authTokenProvider: () -> String?,
    private val userIdProvider: () -> String?
) : Interceptor {

    private val publicPrefixes = listOf(
        "/api/v1/texts",
        "/api/v1/config",
        "/api/v1/auth",
        "/api/v1/health"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath
        val token = authTokenProvider()

        val isPublicEndpoint = publicPrefixes.any { prefix ->
            path == prefix || path.startsWith("$prefix/")
        }

        // Public APIs and pre-login calls remain unchanged.
        if (isPublicEndpoint || token.isNullOrBlank()) {
            return chain.proceed(originalRequest)
        }

        val keyBytes = Hkdf.deriveKey(token)
        val secretKey = SecretKeySpec(keyBytes, "AES")

        // Backend binds the GCM AAD to "${METHOD}:${PATHNAME}:${USER_ID}".
        val userId = userIdProvider().orEmpty()
        val aad = "${originalRequest.method}:$path:$userId"

        val requestBuilder = originalRequest.newBuilder()
            .header("x-payload-encrypted", "true")

        val body = originalRequest.body
        val method = originalRequest.method

        if (body != null && method in setOf("POST", "PUT", "PATCH")) {
            val buffer = Buffer()
            body.writeTo(buffer)

            val plaintext = buffer.readUtf8()
            val encryptedEnvelope = encryptEnvelope(
                plaintext = plaintext,
                key = secretKey,
                aad = aad
            )

            val encryptedBody = encryptedEnvelope.toRequestBody(
                "application/json; charset=utf-8".toMediaType()
            )

            requestBuilder.method(method, encryptedBody)
        }

        val encryptedRequest = requestBuilder.build()
        val response = chain.proceed(encryptedRequest)

        // Only decrypt responses explicitly marked by the server.
        if (
            response.isSuccessful &&
            response.header("x-payload-encrypted") == "true"
        ) {
            val responseBody = response.body ?: return response
            val rawBody = responseBody.string()

            if (rawBody.isBlank()) {
                return response.newBuilder()
                    .body(
                        rawBody.toResponseBody(
                            responseBody.contentType()
                        )
                    )
                    .build()
            }

            val decrypted = decryptEnvelope(
                envelopeJson = rawBody,
                key = secretKey,
                aad = aad
            )

            return response.newBuilder()
                .body(
                    decrypted.toResponseBody(
                        "application/json; charset=utf-8".toMediaType()
                    )
                )
                .build()
        }

        return response
    }

    private fun encryptEnvelope(
        plaintext: String,
        key: SecretKeySpec,
        aad: String
    ): String {
        val iv = ByteArray(12).apply {
            SecureRandom().nextBytes(this)
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            key,
            GCMParameterSpec(128, iv)
        )
        cipher.updateAAD(aad.toByteArray(StandardCharsets.UTF_8))

        // Java GCM output is ciphertext followed by the 16-byte tag.
        val combined = cipher.doFinal(
            plaintext.toByteArray(StandardCharsets.UTF_8)
        )

        val ciphertextLength = combined.size - 16
        val ciphertext = combined.copyOfRange(0, ciphertextLength)
        val tag = combined.copyOfRange(
            ciphertextLength,
            combined.size
        )

        return JSONObject().apply {
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put(
                "ciphertext",
                Base64.encodeToString(ciphertext, Base64.NO_WRAP)
            )
            put("tag", Base64.encodeToString(tag, Base64.NO_WRAP))
            put("ts", System.currentTimeMillis())
            put("v", 1)
        }.toString()
    }

    private fun decryptEnvelope(
        envelopeJson: String,
        key: SecretKeySpec,
        aad: String
    ): String {
        val envelope = JSONObject(envelopeJson)

        val iv = Base64.decode(
            envelope.getString("iv"),
            Base64.DEFAULT
        )
        val ciphertext = Base64.decode(
            envelope.getString("ciphertext"),
            Base64.DEFAULT
        )
        val tag = Base64.decode(
            envelope.getString("tag"),
            Base64.DEFAULT
        )

        require(iv.size == 12) {
            "Invalid AES-GCM IV length"
        }
        require(tag.size == 16) {
            "Invalid AES-GCM authentication tag length"
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            key,
            GCMParameterSpec(128, iv)
        )
        cipher.updateAAD(aad.toByteArray(StandardCharsets.UTF_8))

        val plaintextBytes = cipher.doFinal(ciphertext + tag)

        return String(plaintextBytes, StandardCharsets.UTF_8)
    }
}
