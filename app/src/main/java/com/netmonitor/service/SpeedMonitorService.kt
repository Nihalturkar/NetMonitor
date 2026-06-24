package com.netmonitor.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.TrafficStats
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import com.netmonitor.NetMonitorApp
import com.netmonitor.R
import com.netmonitor.domain.model.SpeedInfo
import com.netmonitor.domain.repository.UsageRepository
import com.netmonitor.presentation.MainActivity
import com.netmonitor.util.NetworkUtil
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that:
 * 1. Measures real-time download/upload speed every second using TrafficStats
 * 2. Shows a persistent notification with download speed + today's total usage
 * 3. Periodically refreshes daily/app usage stats
 */
@AndroidEntryPoint
class SpeedMonitorService : Service() {

    @Inject
    lateinit var usageRepository: UsageRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var speedJob: Job? = null
    private var usageRefreshJob: Job? = null

    // Today's total usage for notification display
    @Volatile
    private var todayTotalBytes: Long = 0L

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification(SpeedInfo()))
        startSpeedMonitoring()
        startUsageRefresh()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        return START_STICKY
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    private fun startSpeedMonitoring() {
        speedJob = scope.launch {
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

                val rxSpeed = ((currentRx - prevRx) / elapsed).toLong().coerceAtLeast(0)
                val txSpeed = ((currentTx - prevTx) / elapsed).toLong().coerceAtLeast(0)
                val networkType = NetworkUtil.getActiveNetworkType(this@SpeedMonitorService)

                val info = SpeedInfo(rxSpeed, txSpeed, networkType)

                // Update shared state for other components
                _speedFlow.value = info

                // Update notification
                val notification = buildNotification(info)
                getSystemService(android.app.NotificationManager::class.java)
                    ?.notify(NOTIFICATION_ID, notification)

                prevRx = currentRx
                prevTx = currentTx
                prevTime = currentTime
            }
        }
    }

    /**
     * Refresh usage data every 30 seconds to balance accuracy with battery.
     * Also updates todayTotalBytes for the notification.
     */
    private fun startUsageRefresh() {
        usageRefreshJob = scope.launch {
            while (true) {
                try {
                    usageRepository.refreshTodayUsage()
                    usageRepository.refreshAppUsage()
                    // Get today's total for notification
                    val todayUsage = usageRepository.getTodayUsageOnce()
                    if (todayUsage != null) {
                        todayTotalBytes = todayUsage.totalBytes
                    }
                } catch (_: Exception) { }
                delay(30_000)
            }
        }
    }

    private fun buildNotification(info: SpeedInfo): Notification {
        val contentIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = PendingIntent.getService(
            this, 1,
            Intent(this, SpeedMonitorService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val speedText = "↓ ${info.downloadFormatted}"
        val todayUsageText = "Today: ${NetworkUtil.formatBytes(todayTotalBytes)}"

        // Generate dynamic icon showing speed text in status bar
        val speedIcon = createSpeedIcon(info.downloadBytesPerSec)

        return NotificationCompat.Builder(this, NetMonitorApp.SPEED_CHANNEL_ID)
            .setContentTitle(speedText)
            .setContentText(todayUsageText)
            .setSmallIcon(speedIcon)
            .setOngoing(true)
            .setSilent(true)
            .setShowWhen(false)
            .setContentIntent(contentIntent)
            .addAction(R.drawable.ic_stop, "Stop", stopIntent)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .build()
    }

    /**
     * Creates a dynamic status bar icon that shows the download speed as text.
     * This makes the speed visible in the status bar next to WiFi/battery icons.
     * Two lines: speed value on top, unit below (e.g. "1.5" / "MB/s").
     */
    private fun createSpeedIcon(bytesPerSec: Long): IconCompat {
        val size = 96 // icon size in pixels
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val kbps = bytesPerSec / 1024.0
        val speedValue: String
        val speedUnit: String

        if (kbps >= 1024) {
            speedValue = String.format("%.1f", kbps / 1024.0)
            speedUnit = "MB/s"
        } else {
            speedValue = String.format("%.0f", kbps)
            speedUnit = "KB/s"
        }

        // Paint for speed value (top line, bigger)
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT_BOLD
            textSize = if (speedValue.length > 3) 34f else 38f
        }

        // Paint for unit (bottom line, smaller)
        val unitPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            typeface = Typeface.DEFAULT
            textSize = 24f
        }

        val cx = size / 2f
        canvas.drawText(speedValue, cx, 42f, valuePaint)
        canvas.drawText(speedUnit, cx, 76f, unitPaint)

        return IconCompat.createWithBitmap(bitmap)
    }

    companion object {
        const val NOTIFICATION_ID = 1001
        const val ACTION_STOP = "com.netmonitor.STOP_SPEED_MONITOR"

        // Shared flow so the UI and floating widget can read the latest speed
        private val _speedFlow = MutableStateFlow(SpeedInfo())
        val speedFlow = _speedFlow.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, SpeedMonitorService::class.java)
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, SpeedMonitorService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
