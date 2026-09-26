package com.buildsol.sakhicare.di

import android.content.Context
import com.buildsol.sakhicare.core.notification.SakhiNotificationManager
import com.buildsol.sakhicare.core.notification.FcmTokenProvider
import com.buildsol.sakhicare.core.notification.firebase.FirebaseFcmTokenProvider
import com.buildsol.sakhicare.data.repository.NotificationRepositoryImpl
import com.buildsol.sakhicare.domain.repository.NotificationRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NotificationModule{
    @Provides
    @Singleton
    fun provideSakhiNotificationManager(
        @ApplicationContext context: Context
    ): SakhiNotificationManager {
        return SakhiNotificationManager(context)
    }

    @Provides
    @Singleton
    fun provideFcmTokenProvider(): FcmTokenProvider {
        return FirebaseFcmTokenProvider()
    }

    @Provides
    @Singleton
    fun provideNotificationRepository(): NotificationRepository {
        return NotificationRepositoryImpl()
    }
}