
package com.buildsol.sakhicare.di

import android.content.Context
import com.buildsol.sakhicare.BuildConfig
import com.buildsol.sakhicare.core.network.PayloadEncryptionInterceptor
import com.buildsol.sakhicare.data.auth.GoogleSignInManager
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.data.remote.api.AuthApiService
import com.buildsol.sakhicare.data.remote.api.ConfigApi
import com.buildsol.sakhicare.data.remote.api.CycleSettingsApiService
import com.buildsol.sakhicare.data.remote.api.PeriodLogApiService
import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.data.remote.api.RecommendationApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL =
        "https://apis.sakhicare.healcancersupport.com/"

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = true
        classDiscriminator = "type"

    }

    @Provides
    @Singleton
    fun providePayloadEncryptionInterceptor(
        sessionDataSource: SessionDataSource
    ): PayloadEncryptionInterceptor {
        return PayloadEncryptionInterceptor(
            authTokenProvider = {
                sessionDataSource.getAccessToken()
            },
            // The backend binds the GCM AAD to "${METHOD}:${PATHNAME}:${USER_ID}".
            userIdProvider = {
                sessionDataSource.getCachedUserId()
            }
        )
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        sessionDataSource: SessionDataSource,
        payloadEncryptionInterceptor: PayloadEncryptionInterceptor
    ): OkHttpClient {

        val loggingInterceptor = HttpLoggingInterceptor().apply {
            // Avoid logging plaintext bodies or sensitive headers.
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            // Encrypt/decrypt payloads around the downstream interceptors.
            .addInterceptor(payloadEncryptionInterceptor)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            // Attach authentication and the existing API client ID.
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()

                    .header("x-api-key", BuildConfig.CLIENT_ID)

                sessionDataSource.getAccessToken()
                    ?.takeIf { it.isNotBlank() }
                    ?.let { token ->
                        println("Bearer $token")
                        request.header(
                            "Authorization",
                            "Bearer $token"
                        )
                    }

                chain.proceed(request.build())
            }

            // This logger sees encrypted request bodies.
            .addInterceptor(loggingInterceptor)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(
        json: Json,
        okHttpClient: OkHttpClient
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(
                json.asConverterFactory(
                    "application/json".toMediaType()
                )
            )
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(
        retrofit: Retrofit
    ): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideGoogleSignInManager(
        @ApplicationContext context: Context
    ): GoogleSignInManager =
        GoogleSignInManager(context)

    @Provides
    @Singleton
    fun provideConfigApi(
        retrofit: Retrofit
    ): ConfigApi =
        retrofit.create(ConfigApi::class.java)

    @Provides
    @Singleton
    fun provideProfileApiService(
        retrofit: Retrofit
    ): ProfileApiService =
        retrofit.create(ProfileApiService::class.java)

    @Provides
    @Singleton
    fun providePeriodLogApiService(
        retrofit: Retrofit
    ): PeriodLogApiService =
        retrofit.create(PeriodLogApiService::class.java)

    @Provides
    @Singleton
    fun provideCycleSettingsApiService(
        retrofit: Retrofit
    ): CycleSettingsApiService =
        retrofit.create(CycleSettingsApiService::class.java)

    @Provides
    @Singleton
    fun provideRecommendationApiService(
        retrofit: Retrofit
    ): RecommendationApi =
        retrofit.create(RecommendationApi::class.java)


}