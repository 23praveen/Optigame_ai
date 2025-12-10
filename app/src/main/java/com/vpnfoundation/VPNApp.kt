package com.vpnfoundation

import android.app.Application
import com.vpnfoundation.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.slf4j.LoggerFactory

class VPNApp : Application() {
    private val logger = LoggerFactory.getLogger("VPNApp")

    override fun onCreate() {
        super.onCreate()
        logger.info("VPNApp initializing")

        startKoin {
            androidLogger()
            androidContext(this@VPNApp)
            modules(appModule)
        }

        logger.info("Koin initialized")
    }
}
