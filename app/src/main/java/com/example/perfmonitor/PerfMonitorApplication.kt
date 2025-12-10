package com.example.perfmonitor

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class for Performance Monitor
 */
@HiltAndroidApp
class PerfMonitorApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize any app-wide components
        initializeApp()
    }
    
    private fun initializeApp() {
        // Initialize logging, analytics, or other app-wide components
        // This is where you'd set up crash reporting, analytics, etc.
    }
}