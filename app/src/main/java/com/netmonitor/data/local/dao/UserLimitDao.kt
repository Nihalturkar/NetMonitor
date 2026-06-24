package com.netmonitor.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.netmonitor.data.local.entity.UserLimitEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserLimitDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: UserLimitEntity)

    /** Get the global daily limit (packageName IS NULL). */
    @Query("SELECT * FROM user_limits WHERE packageName IS NULL AND isEnabled = 1 LIMIT 1")
    fun getGlobalLimit(): Flow<UserLimitEntity?>

    /** Get limit for a specific app. */
    @Query("SELECT * FROM user_limits WHERE packageName = :packageName AND isEnabled = 1 LIMIT 1")
    fun getAppLimit(packageName: String): Flow<UserLimitEntity?>

    @Query("SELECT * FROM user_limits WHERE packageName IS NOT NULL AND isEnabled = 1")
    fun getAllAppLimits(): Flow<List<UserLimitEntity>>

    @Query("SELECT * FROM user_limits")
    fun getAll(): Flow<List<UserLimitEntity>>

    @Query("DELETE FROM user_limits WHERE id = :id")
    suspend fun delete(id: Long)
}
