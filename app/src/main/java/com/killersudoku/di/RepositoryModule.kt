package com.killersudoku.di

import com.killersudoku.data.repository.ChallengeRepositoryImpl
import com.killersudoku.data.repository.GameRepositoryImpl
import com.killersudoku.data.repository.PreferencesRepositoryImpl
import com.killersudoku.data.repository.ProgressionRepositoryImpl
import com.killersudoku.domain.repository.ChallengeRepository
import com.killersudoku.domain.repository.GameRepository
import com.killersudoku.domain.repository.PreferencesRepository
import com.killersudoku.domain.repository.ProgressionRepository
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
