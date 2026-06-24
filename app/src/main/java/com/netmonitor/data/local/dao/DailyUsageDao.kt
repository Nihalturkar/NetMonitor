package com.netmonitor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.netmonitor.data.local.entity.DailyUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyUsageDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: DailyUsageEntity)

    @Query("SELECT * FROM daily_usage WHERE date = :date")
    fun getByDate(date: String): Flow<DailyUsageEntity?>

    @Query("SELECT * FROM daily_usage WHERE date = :date")
    suspend fun getByDateOnce(date: String): DailyUsageEntity?

    @Query("SELECT * FROM daily_usage ORDER BY date DESC LIMIT :limit")
    fun getRecent(limit: Int = 7): Flow<List<DailyUsageEntity>>

    @Query("DELETE FROM daily_usage WHERE date < :beforeDate")
    suspend fun deleteOlderThan(beforeDate: String)
}
