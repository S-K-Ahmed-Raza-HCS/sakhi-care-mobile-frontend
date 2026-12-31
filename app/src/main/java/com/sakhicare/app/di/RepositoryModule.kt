package com.sakhicare.app.di

import com.sakhicare.app.data.repository.AppConfigRepositoryImpl
import com.sakhicare.app.data.repository.AuthRepositoryImpl
import com.sakhicare.app.data.repository.CompanionNoteRepositoryImpl
import com.sakhicare.app.data.repository.HelpSupportRepositoryImpl
import com.sakhicare.app.data.repository.ProfileApiRepository
import com.sakhicare.app.data.repository.RecommendationRepositoryImpl
import com.sakhicare.app.data.repository.ResourceRepositoryImpl
import com.sakhicare.app.data.repository.StreakPopupRepositoryImpl
import com.sakhicare.app.data.repository.cycle.DerivedCycleRepository
import com.sakhicare.app.data.repository.cycle.RemoteCycleSettingsRepository
import com.sakhicare.app.data.repository.cycle.RemoteDayLogRepository
import com.sakhicare.app.domain.repository.AppConfigRepository
import com.sakhicare.app.domain.repository.AuthRepository
import com.sakhicare.app.domain.repository.CompanionNoteRepository
import com.sakhicare.app.domain.repository.CycleRepository
import com.sakhicare.app.domain.repository.CycleSettingsRepository
import com.sakhicare.app.domain.repository.DayLogRepository
import com.sakhicare.app.domain.repository.HelpSupportRepository
import com.sakhicare.app.domain.repository.ProfileRepository
import com.sakhicare.app.domain.repository.RecommendationRepository
import com.sakhicare.app.domain.repository.ResourceRepository
import com.sakhicare.app.domain.repository.StreakPopupRepository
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

    @Module
    @InstallIn(SingletonComponent::class)
    interface StreakPopupModule {
        @Binds
        fun bindStreakPopupRepository(impl: StreakPopupRepositoryImpl): StreakPopupRepository
    }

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