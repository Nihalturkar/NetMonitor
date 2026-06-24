package com.netmonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Stores aggregate daily data usage split by network type.
 * One row per date.
 */
@Entity(tableName = "daily_usage")
data class DailyUsageEntity(
    @PrimaryKey
    val date: String,                // yyyy-MM-dd
    val mobileRxBytes: Long = 0L,    // mobile download bytes
    val mobileTxBytes: Long = 0L,    // mobile upload bytes
    val wifiRxBytes: Long = 0L,      // wifi download bytes
    val wifiTxBytes: Long = 0L,      // wifi upload bytes
    val lastUpdated: Long = System.currentTimeMillis()
)
