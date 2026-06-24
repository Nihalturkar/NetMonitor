package com.netmonitor.domain.usecase

import com.netmonitor.domain.model.DailyUsage
import com.netmonitor.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRecentUsageUseCase @Inject constructor(
    private val usageRepository: UsageRepository
) {
    operator fun invoke(days: Int = 7): Flow<List<DailyUsage>> =
        usageRepository.observeRecentUsage(days)
}
