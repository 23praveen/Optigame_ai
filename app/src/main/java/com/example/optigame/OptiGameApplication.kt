package com.example.optigame

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class OptiGameApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Application initialization
    }
}