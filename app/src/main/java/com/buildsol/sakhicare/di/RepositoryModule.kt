package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.data.repository.AppConfigRepositoryImpl
import com.buildsol.sakhicare.data.repository.AuthRepositoryImpl
import com.buildsol.sakhicare.data.repository.ResourceRepositoryImpl
import com.buildsol.sakhicare.domain.repository.AppConfigRepository
import com.buildsol.sakhicare.domain.repository.AuthRepository
import com.buildsol.sakhicare.domain.repository.ResourceRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        repositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindTextRepository(
        repositoryImpl: ResourceRepositoryImpl
    ): ResourceRepository

    @Binds
    @Singleton
    abstract fun bindAppConfigRepository(
        repository: AppConfigRepositoryImpl
    ): AppConfigRepository
}