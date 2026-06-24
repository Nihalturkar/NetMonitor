package com.netmonitor.data.repository

import android.content.Context
import android.net.TrafficStats
import com.netmonitor.domain.model.SpeedInfo
import com.netmonitor.domain.repository.SpeedRepository
import com.netmonitor.util.NetworkUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Measures real-time network speed using TrafficStats.
 * Emits SpeedInfo every ~1 second by computing byte deltas.
 */
@Singleton
class SpeedRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : SpeedRepository {

    override fun observeSpeed(): Flow<SpeedInfo> = flow {
        var prevRx = TrafficStats.getTotalRxBytes()
        var prevTx = TrafficStats.getTotalTxBytes()
        var prevTime = System.currentTimeMillis()

        while (true) {
            delay(1000)

            val currentRx = TrafficStats.getTotalRxBytes()
            val currentTx = TrafficStats.getTotalTxBytes()
            val currentTime = System.currentTimeMillis()

            val elapsed = (currentTime - prevTime) / 1000.0
            if (elapsed <= 0) continue

            val rxDelta = ((currentRx - prevRx) / elapsed).toLong().coerceAtLeast(0)
            val txDelta = ((currentTx - prevTx) / elapsed).toLong().coerceAtLeast(0)

            val networkType = NetworkUtil.getActiveNetworkType(context)

            emit(
                SpeedInfo(
                    downloadBytesPerSec = rxDelta,
                    uploadBytesPerSec = txDelta,
                    networkType = networkType
                )
            )

            prevRx = currentRx
            prevTx = currentTx
            prevTime = currentTime
        }
    }
}
