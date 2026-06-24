package com.netmonitor.di

import android.content.Context
import androidx.room.Room
import com.netmonitor.data.local.dao.AppUsageDao
import com.netmonitor.data.local.dao.DailyUsageDao
import com.netmonitor.data.local.dao.UserLimitDao
import com.netmonitor.data.local.database.NetMonitorDatabase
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
    fun provideDatabase(@ApplicationContext context: Context): NetMonitorDatabase {
        return Room.databaseBuilder(
            context,
            NetMonitorDatabase::class.java,
            "netmonitor.db"
        ).addMigrations(NetMonitorDatabase.MIGRATION_1_2)
        .build()
    }

    @Provides
    fun provideDailyUsageDao(db: NetMonitorDatabase): DailyUsageDao = db.dailyUsageDao()

    @Provides
    fun provideAppUsageDao(db: NetMonitorDatabase): AppUsageDao = db.appUsageDao()

    @Provides
    fun provideUserLimitDao(db: NetMonitorDatabase): UserLimitDao = db.userLimitDao()
}
