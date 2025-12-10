package com.example.perfmonitor.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import com.example.perfmonitor.R
import com.example.perfmonitor.data.repository.MonitoringRepository
import com.example.perfmonitor.domain.engine.RecommendationsEngine
import com.example.perfmonitor.presentation.overlay.OverlayView
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.collectLatest
import javax.inject.Inject

/**
 * Foreground service that manages the performance monitoring overlay
 */
@AndroidEntryPoint
class MonitoringForegroundService : Service() {
    
    companion object {
        const val CHANNEL_ID = "monitoring_service_channel"
        const val NOTIFICATION_ID = 1001
        const val ACTION_START_OVERLAY = "start_overlay"
        const val ACTION_STOP_OVERLAY = "stop_overlay"
        const val ACTION_TOGGLE_OVERLAY = "toggle_overlay"
        
        fun createStartIntent(context: Context): Intent {
            return Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_START_OVERLAY
            }
        }
        
        fun createStopIntent(context: Context): Intent {
            return Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_STOP_OVERLAY
            }
        }
        
        fun createToggleIntent(context: Context): Intent {
            return Intent(context, MonitoringForegroundService::class.java).apply {
                action = ACTION_TOGGLE_OVERLAY
            }
        }
        
        fun startService(context: Context) {
            context.startForegroundService(createStartIntent(context))
        }
        
        fun stopService(context: Context) {
            context.stopService(createStopIntent(context))
        }
    }
    
    @Inject
    lateinit var monitoringRepository: MonitoringRepository
    
    @Inject
    lateinit var recommendationsEngine: RecommendationsEngine
    
    private var serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var overlayView: OverlayView? = null
    private var windowManager: WindowManager? = null
    private var isOverlayVisible = false
    
    private val overlayWindowManager by lazy {
        getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }
    
    override fun onBind(intent: Intent?): IBinder? = null
    
    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        
        windowManager = overlayWindowManager
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_OVERLAY -> {
                startForegroundService()
                if (hasOverlayPermission()) {
                    showOverlay()
                }
                startMonitoring()
            }
            ACTION_STOP_OVERLAY -> {
                hideOverlay()
                stopMonitoring()
                stopSelf()
            }
            ACTION_TOGGLE_OVERLAY -> {
                if (isOverlayVisible) {
                    hideOverlay()
                } else {
                    if (hasOverlayPermission()) {
                        showOverlay()
                    }
                }
            }
            else -> {
                // Service started by system, default behavior
                startForegroundService()
                if (hasOverlayPermission()) {
                    showOverlay()
                }
                startMonitoring()
            }
        }
        
        return START_STICKY
    }
    
    override fun onDestroy() {
        super.onDestroy()
        hideOverlay()
        stopMonitoring()
        serviceScope.cancel()
    }
    
    private fun startForegroundService() {
        val notification = createNotification()
        startForeground(NOTIFICATION_ID, notification)
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Performance Monitoring Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Monitors device performance and displays overlay"
                setShowBadge(false)
                enableVibration(false)
                setSound(null, null)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun createNotification(): Notification {
        val notificationIntent = Intent(this, com.example.perfmonitor.presentation.MainActivity::class.java)
        val pendingIntent = android.app.PendingIntent.getActivity(
            this, 0, notificationIntent,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                android.app.PendingIntent.FLAG_IMMUTABLE
            } else {
                0
            }
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Performance Monitor")
            .setContentText("Monitoring device performance")
            .setSmallIcon(R.drawable.ic_monitor)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
    
    private fun hasOverlayPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true // Pre-M Android versions don't require this permission
        }
    }
    
    private fun showOverlay() {
        if (isOverlayVisible) return
        
        try {
            overlayView = OverlayView(this)
            
            val layoutParams = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                } else {
                    @Suppress("DEPRECATION")
                    WindowManager.LayoutParams.TYPE_PHONE
                },
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                        WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                x = 16 // 16dp margin from right edge
                y = 16 // 16dp margin from top
            }
            
            overlayWindowManager.addView(overlayView, layoutParams)
            isOverlayVisible = true
            
        } catch (e: Exception) {
            // Log error but don't crash
            e.printStackTrace()
        }
    }
    
    private fun hideOverlay() {
        if (!isOverlayVisible) return
        
        try {
            overlayView?.let {
                overlayWindowManager.removeView(it)
            }
            overlayView = null
            isOverlayVisible = false
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    private fun startMonitoring() {
        serviceScope.launch {
            try {
                monitoringRepository.startMonitoring()
                
                // Collect recommendations and update overlay
                monitoringRepository.currentMetrics.collectLatest { metrics ->
                    val recommendations = recommendationsEngine.analyzeMetrics(metrics)
                    overlayView?.updateMetrics(metrics, recommendations)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    private fun stopMonitoring() {
        serviceScope.launch {
            try {
                monitoringRepository.stopMonitoring()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
    
    /**
     * Check if overlay is currently visible
     */
    fun isOverlayVisible(): Boolean = isOverlayVisible
}