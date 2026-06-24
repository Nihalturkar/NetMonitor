package com.netmonitor.domain.repository

import com.netmonitor.domain.model.UserLimit
import kotlinx.coroutines.flow.Flow

interface LimitRepository {
    fun observeGlobalLimit(): Flow<UserLimit?>
    fun observeAppLimit(packageName: String): Flow<UserLimit?>
    fun observeAllAppLimits(): Flow<List<UserLimit>>
    fun observeAllLimits(): Flow<List<UserLimit>>
    suspend fun setLimit(limit: UserLimit)
    suspend fun deleteLimit(id: Long)
}
