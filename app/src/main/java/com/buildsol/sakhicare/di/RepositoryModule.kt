package com.buildsol.sakhicare.di

import com.buildsol.sakhicare.data.repository.AppConfigRepositoryImpl
import com.buildsol.sakhicare.data.repository.AuthRepositoryImpl
import com.buildsol.sakhicare.data.repository.CompanionNoteRepositoryImpl
import com.buildsol.sakhicare.data.repository.HelpSupportRepositoryImpl
import com.buildsol.sakhicare.data.repository.ProfileApiRepository
import com.buildsol.sakhicare.data.repository.RecommendationRepositoryImpl
import com.buildsol.sakhicare.data.repository.ResourceRepositoryImpl
import com.buildsol.sakhicare.data.repository.cycle.DerivedCycleRepository
import com.buildsol.sakhicare.data.repository.cycle.RemoteCycleSettingsRepository
import com.buildsol.sakhicare.data.repository.cycle.RemoteDayLogRepository
import com.buildsol.sakhicare.domain.repository.AppConfigRepository
import com.buildsol.sakhicare.domain.repository.AuthRepository
import com.buildsol.sakhicare.domain.repository.CompanionNoteRepository
import com.buildsol.sakhicare.domain.repository.CycleRepository
import com.buildsol.sakhicare.domain.repository.CycleSettingsRepository
import com.buildsol.sakhicare.domain.repository.DayLogRepository
import com.buildsol.sakhicare.domain.repository.HelpSupportRepository
import com.buildsol.sakhicare.domain.repository.ProfileRepository
import com.buildsol.sakhicare.domain.repository.RecommendationRepository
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

    @Binds
    @Singleton
    abstract fun bindProfileRepository(
        repository: ProfileApiRepository
    ): ProfileRepository

    @Binds
    @Singleton
    abstract fun bindRecommendationRepository(
        repository: RecommendationRepositoryImpl
    ): RecommendationRepository


    @Binds
    @Singleton
    abstract fun bindDayLogRepository(
        repository: RemoteDayLogRepository
    ): DayLogRepository

    @Binds
    @Singleton
    abstract fun bindCycleSettingsRepository(
        repository: RemoteCycleSettingsRepository
    ): CycleSettingsRepository


    @Binds
    @Singleton
    abstract fun bindCycleRepository(impl: DerivedCycleRepository): CycleRepository

    @Binds
    @Singleton
    abstract fun bindCompanionNoteRepository(impl: CompanionNoteRepositoryImpl): CompanionNoteRepository

    @Binds
    @Singleton
    abstract fun bindHelpSupportRepository(impl: HelpSupportRepositoryImpl): HelpSupportRepository
}