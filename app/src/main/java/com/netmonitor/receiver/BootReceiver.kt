package com.netmonitor.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.netmonitor.service.SpeedMonitorService

/**
 * Restarts the speed monitoring service after device reboot.
 */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefs = context.getSharedPreferences("settings", Context.MODE_PRIVATE)
            if (prefs.getBoolean("service_enabled", true)) {
                SpeedMonitorService.start(context)
            }
        }
    }
}
