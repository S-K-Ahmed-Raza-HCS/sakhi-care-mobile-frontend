package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.data.remote.api.TextApi
import com.buildsol.sakhicare.data.local.text.ResMap
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TextModule {

    @Provides
    @Singleton
    fun provideTextMap(): ResMap {
        return ResMap()
    }

    @Provides
    @Singleton
    fun provideTextApiService(
        retrofit: Retrofit
    ): TextApi {
        return retrofit.create(
            TextApi::class.java
        )
    }
}