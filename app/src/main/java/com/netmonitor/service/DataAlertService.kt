package com.netmonitor.service

import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import com.netmonitor.NetMonitorApp
import com.netmonitor.R
import com.netmonitor.util.NetworkUtil
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Checks current usage against user-defined limits and fires
 * notifications at 50%, 80%, and 100% thresholds.
 * Uses SharedPreferences to avoid sending duplicate alerts for the same threshold on the same day.
 */
@Singleton
class DataAlertService @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private val prefs = context.getSharedPreferences("alert_prefs", Context.MODE_PRIVATE)

    /**
     * Called periodically. Checks if usedBytes exceeds thresholds of limitBytes.
     * @param key unique key for deduplication (e.g., "global" or package name)
     * @param label display label (e.g., "Daily data" or app name)
     * @param usedBytes current usage
     * @param limitBytes configured limit
     * @param date current date string for daily dedup
     */
    fun checkAndAlert(
        key: String,
        label: String,
        usedBytes: Long,
        limitBytes: Long,
        date: String
    ) {
        if (limitBytes <= 0) return

        val percentage = (usedBytes.toDouble() / limitBytes * 100).toInt()
        val thresholds = listOf(50, 80, 100)

        for (threshold in thresholds) {
            if (percentage >= threshold) {
                val dedupKey = "${date}_${key}_$threshold"
                if (!prefs.getBoolean(dedupKey, false)) {
                    prefs.edit().putBoolean(dedupKey, true).apply()
                    sendAlert(key, label, threshold, usedBytes, limitBytes)
                }
            }
        }
    }

    /** Clear dedup flags for a new day. */
    fun clearAlerts() {
        prefs.edit().clear().apply()
    }

    private fun sendAlert(
        key: String,
        label: String,
        threshold: Int,
        usedBytes: Long,
        limitBytes: Long
    ) {
        val usedStr = NetworkUtil.formatBytes(usedBytes)
        val limitStr = NetworkUtil.formatBytes(limitBytes)
        val title = when {
            threshold >= 100 -> "$label: Limit Exceeded!"
            else -> "$label: ${threshold}% Used"
        }
        val text = "$usedStr of $limitStr used"

        val notification = NotificationCompat.Builder(context, NetMonitorApp.ALERT_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_warning)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        // Unique ID per key+threshold to avoid overwriting different alerts
        val notifId = "${key}_$threshold".hashCode()
        notificationManager.notify(notifId, notification)
    }
}
