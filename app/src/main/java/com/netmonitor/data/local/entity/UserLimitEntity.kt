package com.netmonitor.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * User-configured data usage limits.
 * A null packageName means it's the global daily limit.
 * A non-null packageName is a per-app limit.
 */
@Entity(tableName = "user_limits")
data class UserLimitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val packageName: String? = null,  // null = global daily limit
    val limitBytes: Long,             // limit in bytes
    val isEnabled: Boolean = true
)
