
package com.buildsol.sakhicare.core.network

import android.util.Base64
import com.buildsol.sakhicare.BuildConfig
import com.buildsol.sakhicare.data.local.datastore.SessionManager
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import org.json.JSONObject
import kotlinx.coroutines.runBlocking
import java.io.IOException
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class PayloadEncryptionInterceptor(
    private val authTokenProvider: () -> String?,
    private val userIdProvider: () -> String?,
    private val sessionManager: SessionManager
) : Interceptor {

    private val publicPrefixes = listOf(
        "/api/v1/texts",
        "/api/v1/config",
        "/api/v1/auth/otp",
        "/api/v1/auth/signup",
        "/api/v1/auth/login",
        "/api/v1/auth/google",
        "/api/v1/auth/refresh-token",
        "/api/v1/auth/password-reset",
        "/api/v1/auth/restore-account",
        "/api/v1/health",
        "/api/v1/companion-notes",
        "/api/v1/help",
        "/api/v1/suggestion"
    )

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val path = originalRequest.url.encodedPath

        val isPublicEndpoint = publicPrefixes.any {
            path == it || path.startsWith("$it/")
        }

        val baseRequest = originalRequest.newBuilder()
            .header("x-api-key", BuildConfig.CLIENT_ID)

        // Do not attach an old session token to public/auth endpoints.
        if (isPublicEndpoint) {
            return chain.proceed(baseRequest.build())
        }

        val userId = userIdProvider().orEmpty()
        val token = authTokenProvider()

        // No session token: send without payload encryption.
        if (token.isNullOrBlank()) {
            return chain.proceed(baseRequest.build())
        }

        // Capture the original body before encrypting it.
        val originalBodyBytes = originalRequest.body?.let { body ->
            val buffer = Buffer()
            body.writeTo(buffer)
            buffer.readByteArray()
        }

        val firstRequest = buildAuthenticatedRequest(
            originalRequest = originalRequest,
            token = token,
            userId = userId,
            originalBodyBytes = originalBodyBytes
        )


        var response = chain.proceed(firstRequest)

        if (response.code == 401) {
            val refreshedToken = runBlocking {
                sessionManager.refreshAccessToken(token)
            }

            if (!refreshedToken.isNullOrBlank()) {
                response.close()

                val retryRequest = buildAuthenticatedRequest(
                    originalRequest = originalRequest,
                    token = refreshedToken,
                    userId = userId,
                    originalBodyBytes = originalBodyBytes
                )

                response = chain.proceed(retryRequest)

                return decryptResponseSafely(
                    response = response,
                    token = refreshedToken,
                    userId = userId,
                    request = originalRequest
                )
            }
        }

        // Either the first request succeeded, or refresh failed.
        // Keep the original response intact.
        return decryptResponseSafely(
            response = response,
            token = token,
            userId = userId,
            request = originalRequest
        )

    }

    private fun buildAuthenticatedRequest(
        originalRequest: Request,
        token: String,
        userId: String,
        originalBodyBytes: ByteArray?
    ): Request {
        val path = originalRequest.url.encodedPath
        val method = originalRequest.method
        val aad = "$method:$path:$userId"

        val builder = originalRequest.newBuilder()
            .header("x-api-key", BuildConfig.CLIENT_ID)
            .header("Authorization", "Bearer $token")
            .header("x-payload-encrypted", "true")

        if (
            originalBodyBytes != null &&
            method in setOf("POST", "PUT", "PATCH")
        ) {
            val key = SecretKeySpec(Hkdf.deriveKey(token), "AES")

            val plaintext = String(
                originalBodyBytes,
                StandardCharsets.UTF_8
            )

            val encryptedBody = encryptEnvelope(
                plaintext = plaintext,
                key = key,
                aad = aad
            ).toRequestBody(
                "application/json; charset=utf-8".toMediaType()
            )

            builder.method(method, encryptedBody)
        }

        return builder.build()
    }

    private fun decryptResponse(
        response: Response,
        token: String,
        userId: String,
        request: Request
    ): Response {
        if (
            !response.isSuccessful ||
            response.header("x-payload-encrypted") != "true"
        ) {
            return response
        }

        val responseBody = response.body ?: return response
        val rawBody = responseBody.string()

        if (rawBody.isBlank()) {
            return response.newBuilder()
                .body(
                    rawBody.toResponseBody(responseBody.contentType())
                )
                .build()
        }

        val aad = "${request.method}:${request.url.encodedPath}:$userId"
        val key = SecretKeySpec(Hkdf.deriveKey(token), "AES")

        val decrypted = decryptEnvelope(
            envelopeJson = rawBody,
            key = key,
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

        val combined = cipher.doFinal(
            plaintext.toByteArray(StandardCharsets.UTF_8)
        )

        val ciphertextLength = combined.size - 16
        val ciphertext = combined.copyOfRange(0, ciphertextLength)
        val tag = combined.copyOfRange(ciphertextLength, combined.size)

        return JSONObject().apply {
            put("iv", Base64.encodeToString(iv, Base64.NO_WRAP))
            put("ciphertext", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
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

        require(iv.size == 12) { "Invalid AES-GCM IV length" }
        require(tag.size == 16) { "Invalid AES-GCM authentication tag length" }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            key,
            GCMParameterSpec(128, iv)
        )
        cipher.updateAAD(aad.toByteArray(StandardCharsets.UTF_8))

        return String(
            cipher.doFinal(ciphertext + tag),
            StandardCharsets.UTF_8
        )
    }

    private fun decryptResponseSafely(
        response: Response,
        token: String,
        userId: String,
        request: Request
    ): Response {
        return try {
            decryptResponse(
                response = response,
                token = token,
                userId = userId,
                request = request
            )
        } catch (e: Exception) {
            response.close()

            throw IOException(
                "Response decryption failed: ${request.url.encodedPath}",
                e
            )
        }
    }
}
