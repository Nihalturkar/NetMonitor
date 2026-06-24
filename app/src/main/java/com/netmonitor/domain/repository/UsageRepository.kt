package com.netmonitor.domain.repository

import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.domain.model.DailyUsage
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    fun observeTodayUsage(): Flow<DailyUsage>
    fun observeRecentUsage(days: Int = 7): Flow<List<DailyUsage>>
    fun observeTodayAppUsage(): Flow<List<AppUsageInfo>>
    fun observeTopApps(limit: Int = 5): Flow<List<AppUsageInfo>>
    suspend fun getTodayUsageOnce(): DailyUsage?
    suspend fun refreshTodayUsage()
    suspend fun refreshAppUsage()
}
