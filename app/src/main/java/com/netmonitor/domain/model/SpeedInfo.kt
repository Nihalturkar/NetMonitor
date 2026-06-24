package com.netmonitor.domain.model

import com.netmonitor.util.NetworkUtil

/**
 * Real-time speed snapshot emitted every second.
 */
data class SpeedInfo(
    val downloadBytesPerSec: Long = 0L,
    val uploadBytesPerSec: Long = 0L,
    val networkType: NetworkUtil.NetworkType = NetworkUtil.NetworkType.NONE
) {
    val downloadFormatted: String get() = NetworkUtil.formatSpeed(downloadBytesPerSec)
    val uploadFormatted: String get() = NetworkUtil.formatSpeed(uploadBytesPerSec)
}
