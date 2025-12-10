package com.vpnfoundation.vpn.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vpnfoundation.data.local.db.AppDatabase
import com.vpnfoundation.vpn.provider.MockVPNProvider
import org.slf4j.LoggerFactory

class PingWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    private val logger = LoggerFactory.getLogger("PingWorker")

    override suspend fun doWork(): Result {
        return try {
            logger.info("Starting ping worker")
            val database = AppDatabase.getDatabase(applicationContext)
            val serverDao = database.vpnServerDao()
            val vpnProvider = MockVPNProvider()

            val servers = serverDao.getAllServers()
            var successCount = 0

            servers.collect { serverList ->
                serverList.forEach { server ->
                    try {
                        val pingResult = vpnProvider.ping(server)
                        pingResult.onSuccess { latency ->
                            serverDao.updateLatency(
                                server.id,
                                latency,
                                System.currentTimeMillis()
                            )
                            logger.info("${server.displayName}: ${latency}ms")
                            successCount++
                        }.onFailure { e ->
                            logger.error("Failed to ping ${server.displayName}", e)
                        }
                    } catch (e: Exception) {
                        logger.error("Exception during ping", e)
                    }
                }
            }

            logger.info("Ping worker completed: $successCount servers updated")
            Result.success()
        } catch (e: Exception) {
            logger.error("Ping worker failed", e)
            Result.retry()
        }
    }
}
