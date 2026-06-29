package com.nutsort.di

import android.content.Context
import androidx.room.Room
import com.nutsort.data.local.database.NutSortDatabase
import com.nutsort.data.local.database.dao.AchievementDao
import com.nutsort.data.local.database.dao.ChallengeDao
import com.nutsort.data.local.database.dao.EconomyDao
import com.nutsort.data.local.database.dao.GameDao
import com.nutsort.data.local.database.dao.ProfileDao
import com.nutsort.data.local.database.dao.StatsDao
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
    fun provideDatabase(@ApplicationContext context: Context): NutSortDatabase =
        Room.databaseBuilder(context, NutSortDatabase::class.java, "nutsort.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: NutSortDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: NutSortDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: NutSortDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: NutSortDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: NutSortDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: NutSortDatabase): ProfileDao = db.profileDao()
}
