package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.core.presentation.snackbar.SnackbarManager
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface SnackbarManagerEntryPoint {

    fun snackbarManager(): SnackbarManager
}


