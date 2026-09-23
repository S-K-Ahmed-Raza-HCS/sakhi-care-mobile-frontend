package com.buildsol.sakhicare.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.buildsol.sakhicare.data.local.datastore.DataStoreHelper
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.buildsol.sakhicare.data.local.datastore.DataStore
import dagger.Module
import dagger.Provides


@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideDataStore(
        @ApplicationContext context: Context
    ): DataStore<Preferences> {
        return DataStore(context)
    }

    @Provides
    @Singleton
    fun provideDataStoreHelper(
        dataStore: DataStore<Preferences>
    ): DataStoreHelper {
        return DataStoreHelper(dataStore)
    }
}