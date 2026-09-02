package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.core.presentation.snackbar.SnackbarManager
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.FertileWindowProvider
import com.buildsol.sakhicare.presentation.screen.estimatedFertileDays.StubFertileWindowProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SnackbarManagerEntryPoint {

    fun snackbarManager(): SnackbarManager
}

@Module
@InstallIn(SingletonComponent::class)
abstract class FertileWindowModule{

    @Binds
    abstract fun bindFertileWindowProvider(
        stubFertileWindowProvider: StubFertileWindowProvider
    ): FertileWindowProvider
}
