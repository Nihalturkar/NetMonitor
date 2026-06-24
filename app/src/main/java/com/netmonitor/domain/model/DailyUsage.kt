package com.netmonitor.domain.model

import com.netmonitor.util.NetworkUtil

data class DailyUsage(
    val date: String,
    val mobileRxBytes: Long = 0L,
    val mobileTxBytes: Long = 0L,
    val wifiRxBytes: Long = 0L,
    val wifiTxBytes: Long = 0L
) {
    val totalMobile: Long get() = mobileRxBytes + mobileTxBytes
    val totalWifi: Long get() = wifiRxBytes + wifiTxBytes
    val totalBytes: Long get() = totalMobile + totalWifi
    val totalFormatted: String get() = NetworkUtil.formatBytes(totalBytes)
    val mobileFormatted: String get() = NetworkUtil.formatBytes(totalMobile)
    val wifiFormatted: String get() = NetworkUtil.formatBytes(totalWifi)
}
