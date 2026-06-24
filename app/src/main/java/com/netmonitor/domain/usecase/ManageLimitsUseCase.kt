package com.netmonitor.domain.usecase

import com.netmonitor.domain.model.UserLimit
import com.netmonitor.domain.repository.LimitRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ManageLimitsUseCase @Inject constructor(
    private val limitRepository: LimitRepository
) {
    fun observeGlobalLimit(): Flow<UserLimit?> = limitRepository.observeGlobalLimit()
    fun observeAllLimits(): Flow<List<UserLimit>> = limitRepository.observeAllLimits()
    fun observeAppLimit(packageName: String): Flow<UserLimit?> =
        limitRepository.observeAppLimit(packageName)
    suspend fun setLimit(limit: UserLimit) = limitRepository.setLimit(limit)
    suspend fun deleteLimit(id: Long) = limitRepository.deleteLimit(id)
}
