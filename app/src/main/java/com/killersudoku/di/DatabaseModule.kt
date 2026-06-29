package com.killersudoku.di

import android.content.Context
import androidx.room.Room
import com.killersudoku.data.local.database.KillerSudokuDatabase
import com.killersudoku.data.local.database.dao.AchievementDao
import com.killersudoku.data.local.database.dao.ChallengeDao
import com.killersudoku.data.local.database.dao.EconomyDao
import com.killersudoku.data.local.database.dao.GameDao
import com.killersudoku.data.local.database.dao.ProfileDao
import com.killersudoku.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): KillerSudokuDatabase =
        Room.databaseBuilder(context, KillerSudokuDatabase::class.java, "killersudoku.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: KillerSudokuDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: KillerSudokuDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: KillerSudokuDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: KillerSudokuDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: KillerSudokuDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: KillerSudokuDatabase): ProfileDao = db.profileDao()
}
