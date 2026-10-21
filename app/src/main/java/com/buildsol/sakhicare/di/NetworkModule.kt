package com.buildsol.sakhicare.di

import android.content.Context
import com.buildsol.sakhicare.BuildConfig
import com.buildsol.sakhicare.data.auth.GoogleSignInManager
import com.buildsol.sakhicare.data.local.datastore.SessionDataSource
import com.buildsol.sakhicare.data.remote.api.AuthApiService
import com.buildsol.sakhicare.data.remote.api.ConfigApi
import com.buildsol.sakhicare.data.remote.api.ProfileApiService
import com.buildsol.sakhicare.data.remote.api.TextApi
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
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL =
        "https://apis.sakhicare.healcancersupport.com/"

    @Provides
    @Singleton
    fun provideJson(): Json {
        return Json {
            ignoreUnknownKeys = true
            coerceInputValues = true
        }
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        sessionDataSource: SessionDataSource
    ): OkHttpClient {

        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val request = chain.request()
                    .newBuilder()
                    .addHeader(
                        "x-api-key",
                        BuildConfig.CLIENT_ID
                    )

                sessionDataSource.getAccessToken()?.let { token ->
                    request.addHeader("Authorization", "Bearer $token")
                }

                chain.proceed(request.build())
            }
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
            )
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
    ): AuthApiService {
        return retrofit.create(
            AuthApiService::class.java
        )
    }

    @Provides
    @Singleton
    fun provideGoogleSignInManager(
        @ApplicationContext context: Context
    ): GoogleSignInManager {
        return GoogleSignInManager(context)
    }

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
    ): ProfileApiService{
        return retrofit.create(
            ProfileApiService::class.java
        )
    }

}