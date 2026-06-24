package com.netmonitor.domain.model

import android.graphics.drawable.Drawable
import com.netmonitor.util.NetworkUtil

data class AppUsageInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val mobileRxBytes: Long = 0L,
    val mobileTxBytes: Long = 0L,
    val wifiRxBytes: Long = 0L,
    val wifiTxBytes: Long = 0L,
    val foregroundTimeMs: Long = 0L,
    val date: String = ""
) {
    val totalMobile: Long get() = mobileRxBytes + mobileTxBytes
    val totalWifi: Long get() = wifiRxBytes + wifiTxBytes
    val totalBytes: Long get() = totalMobile + totalWifi
    val totalFormatted: String get() = NetworkUtil.formatBytes(totalBytes)
    val mobileFormatted: String get() = NetworkUtil.formatBytes(totalMobile)
    val wifiFormatted: String get() = NetworkUtil.formatBytes(totalWifi)

    val foregroundTimeFormatted: String get() {
        val totalSeconds = foregroundTimeMs / 1000
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "<1m"
        }
    }
}
