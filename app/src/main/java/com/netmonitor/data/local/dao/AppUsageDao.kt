package com.netmonitor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.netmonitor.data.local.entity.AppUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<AppUsageEntity>)

    @Query("SELECT * FROM app_usage WHERE date = :date ORDER BY (mobileRxBytes + mobileTxBytes + wifiRxBytes + wifiTxBytes) DESC")
    fun getByDate(date: String): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE date = :date ORDER BY (mobileRxBytes + mobileTxBytes + wifiRxBytes + wifiTxBytes) DESC LIMIT :limit")
    fun getTopByDate(date: String, limit: Int = 5): Flow<List<AppUsageEntity>>

    @Query("SELECT * FROM app_usage WHERE date = :date AND packageName = :packageName")
    suspend fun getByDateAndPackage(date: String, packageName: String): AppUsageEntity?

    /** Get all historical entries for a specific app, ordered by date descending. */
    @Query("SELECT * FROM app_usage WHERE packageName = :packageName ORDER BY date DESC")
    fun getHistoryForApp(packageName: String): Flow<List<AppUsageEntity>>

    @Query("DELETE FROM app_usage WHERE date < :beforeDate")
    suspend fun deleteOlderThan(beforeDate: String)
}
