package com.sakhicare.app.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import com.sakhicare.app.data.local.datastore.DataStore
import com.sakhicare.app.data.local.datastore.DataStoreHelper
import com.sakhicare.app.data.local.encryptedProfleStore.EncryptedProfileStorage
import com.sakhicare.app.domain.repository.ProfileStorage
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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

    @Provides
    @Singleton
    fun provideProfileStorage(
        @ApplicationContext context: Context
    ): ProfileStorage {
        return EncryptedProfileStorage(context)
    }
}
