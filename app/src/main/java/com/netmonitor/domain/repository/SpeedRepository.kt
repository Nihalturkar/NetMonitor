package com.netmonitor.domain.repository

import com.netmonitor.domain.model.SpeedInfo
import kotlinx.coroutines.flow.Flow

interface SpeedRepository {
    /** Emits a SpeedInfo snapshot every ~1 second. */
    fun observeSpeed(): Flow<SpeedInfo>
}
