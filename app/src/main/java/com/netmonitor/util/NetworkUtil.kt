package com.netmonitor.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities

/**
 * Utility for detecting current network type and formatting speeds.
 */
object NetworkUtil {

    enum class NetworkType { WIFI, MOBILE, NONE }

    fun getActiveNetworkType(context: Context): NetworkType {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return NetworkType.NONE
        val caps = cm.getNetworkCapabilities(network) ?: return NetworkType.NONE
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> NetworkType.WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> NetworkType.MOBILE
            else -> NetworkType.NONE
        }
    }

    /**
     * Formats bytes-per-second into a human-readable speed string.
     * Dynamically switches between KB/s and MB/s.
     */
    fun formatSpeed(bytesPerSecond: Long): String {
        val kbps = bytesPerSecond / 1024.0
        return if (kbps >= 1024) {
            String.format("%.1f MB/s", kbps / 1024.0)
        } else {
            String.format("%.1f KB/s", kbps)
        }
    }

    /**
     * Formats total bytes into a human-readable size (KB, MB, GB).
     */
    fun formatBytes(bytes: Long): String {
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        val gb = mb / 1024.0
        return when {
            gb >= 1.0 -> String.format("%.2f GB", gb)
            mb >= 1.0 -> String.format("%.1f MB", mb)
            else -> String.format("%.0f KB", kb)
        }
    }
}
