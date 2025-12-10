package com.example.perfmonitor.utils

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.perfmonitor.service.MonitoringForegroundService

/**
 * Boot receiver to restart monitoring service after device reboot
 */
class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return
        
        when (intent.action) {
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            Intent.ACTION_PACKAGE_REPLACED -> {
                // Restart monitoring service after boot
                startMonitoringService(context)
            }
        }
    }
    
    private fun startMonitoringService(context: Context) {
        try {
            MonitoringForegroundService.startService(context)
        } catch (e: Exception) {
            // Log error but don't crash
            e.printStackTrace()
        }
    }
}