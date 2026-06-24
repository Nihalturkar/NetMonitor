package com.netmonitor.domain.usecase

import com.netmonitor.domain.model.AppUsageInfo
import com.netmonitor.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveAppUsageUseCase @Inject constructor(
    private val usageRepository: UsageRepository
) {
    fun all(): Flow<List<AppUsageInfo>> = usageRepository.observeTodayAppUsage()
    fun top(limit: Int = 5): Flow<List<AppUsageInfo>> = usageRepository.observeTopApps(limit)
}
