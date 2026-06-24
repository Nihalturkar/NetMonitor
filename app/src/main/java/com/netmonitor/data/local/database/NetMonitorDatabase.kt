package com.netmonitor.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.netmonitor.data.local.dao.AppUsageDao
import com.netmonitor.data.local.dao.DailyUsageDao
import com.netmonitor.data.local.dao.UserLimitDao
import com.netmonitor.data.local.entity.AppUsageEntity
import com.netmonitor.data.local.entity.DailyUsageEntity
import com.netmonitor.data.local.entity.UserLimitEntity

@Database(
    entities = [
        DailyUsageEntity::class,
        AppUsageEntity::class,
        UserLimitEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class NetMonitorDatabase : RoomDatabase() {
    abstract fun dailyUsageDao(): DailyUsageDao
    abstract fun appUsageDao(): AppUsageDao
    abstract fun userLimitDao(): UserLimitDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_usage ADD COLUMN foregroundTimeMs INTEGER NOT NULL DEFAULT 0")
            }
        }
    }
}
