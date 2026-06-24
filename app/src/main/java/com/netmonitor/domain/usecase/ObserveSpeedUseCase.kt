package com.netmonitor.domain.usecase

import com.netmonitor.domain.model.SpeedInfo
import com.netmonitor.domain.repository.SpeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSpeedUseCase @Inject constructor(
    private val speedRepository: SpeedRepository
) {
    operator fun invoke(): Flow<SpeedInfo> = speedRepository.observeSpeed()
}
