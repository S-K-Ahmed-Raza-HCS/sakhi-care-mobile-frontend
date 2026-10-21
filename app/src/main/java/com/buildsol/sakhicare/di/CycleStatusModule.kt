package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.data.repository.DataStoreFertileWindowPreferences
import com.buildsol.sakhicare.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CycleStatusModule {



    @Binds
    @Singleton
    abstract fun bindFertileWindowPreferences(impl: DataStoreFertileWindowPreferences): UserPreferencesRepository

    companion object {
        // Skip this if you already provide a Clock elsewhere (duplicate bindings fail the build).
        @Provides
        @Singleton
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}