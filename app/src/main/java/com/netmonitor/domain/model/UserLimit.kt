package com.netmonitor.domain.model

import com.netmonitor.util.NetworkUtil

data class UserLimit(
    val id: Long = 0L,
    val packageName: String? = null,
    val limitBytes: Long,
    val isEnabled: Boolean = true
) {
    val isGlobal: Boolean get() = packageName == null
    val limitFormatted: String get() = NetworkUtil.formatBytes(limitBytes)
}
