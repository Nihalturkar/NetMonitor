package com.netmonitor.domain.usecase

import com.netmonitor.domain.model.DailyUsage
import com.netmonitor.domain.repository.UsageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveTodayUsageUseCase @Inject constructor(
    private val usageRepository: UsageRepository
) {
    operator fun invoke(): Flow<DailyUsage> = usageRepository.observeTodayUsage()
}
