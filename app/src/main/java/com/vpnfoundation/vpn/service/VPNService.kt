package com.vpnfoundation.vpn.service

import android.content.Intent
import android.net.VpnService
import android.os.ParcelFileDescriptor
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.slf4j.LoggerFactory

class VPNService : VpnService() {
    private val logger = LoggerFactory.getLogger("VPNService")
    private val scope = CoroutineScope(Dispatchers.Main)
    private var vpnInterface: ParcelFileDescriptor? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        logger.info("VPN Service started")
        scope.launch {
            setupVPN()
        }
        return START_STICKY
    }

    private suspend fun setupVPN() {
        try {
            val builder = Builder()
            builder.setSession("VPN Foundation")
            builder.addAddress("10.0.0.2", 24)
            builder.addRoute("0.0.0.0", 0)
            builder.addDnsServer("1.1.1.1")

            vpnInterface = builder.establish()
            logger.info("VPN interface established")
        } catch (e: Exception) {
            logger.error("Failed to setup VPN", e)
            stopSelf()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        vpnInterface?.close()
        logger.info("VPN Service destroyed")
    }
}
