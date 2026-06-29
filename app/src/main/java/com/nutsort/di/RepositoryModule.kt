package com.nutsort.di

import com.nutsort.data.repository.ChallengeRepositoryImpl
import com.nutsort.data.repository.GameRepositoryImpl
import com.nutsort.data.repository.PreferencesRepositoryImpl
import com.nutsort.data.repository.ProgressionRepositoryImpl
import com.nutsort.domain.repository.ChallengeRepository
import com.nutsort.domain.repository.GameRepository
import com.nutsort.domain.repository.PreferencesRepository
import com.nutsort.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
