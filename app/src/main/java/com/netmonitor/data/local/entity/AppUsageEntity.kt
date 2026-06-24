package com.netmonitor.data.local.entity

import androidx.room.Entity

/**
 * Per-app data usage for a given date.
 * Composite key of date + packageName ensures one row per app per day.
 */
@Entity(
    tableName = "app_usage",
    primaryKeys = ["date", "packageName"]
)
data class AppUsageEntity(
    val date: String,                // yyyy-MM-dd
    val packageName: String,
    val appName: String,
    val mobileRxBytes: Long = 0L,
    val mobileTxBytes: Long = 0L,
    val wifiRxBytes: Long = 0L,
    val wifiTxBytes: Long = 0L,
    val foregroundTimeMs: Long = 0L, // Screen time in milliseconds
    val lastUpdated: Long = System.currentTimeMillis()
)
