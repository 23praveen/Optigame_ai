package com.vpnfoundation.data.repository

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.vpnfoundation.data.local.dao.VPNServerDao
import com.vpnfoundation.data.model.ConnectionState
import com.vpnfoundation.data.model.VPNCredentials
import com.vpnfoundation.data.model.VPNServer
import com.vpnfoundation.vpn.abstraction.IVPNProvider
import com.vpnfoundation.vpn.worker.PingWorker
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import org.slf4j.LoggerFactory
import java.util.concurrent.TimeUnit

class VPNRepository(
    private val vpnProvider: IVPNProvider,
    private val serverDao: VPNServerDao,
    private val context: Context
) {
    private val logger = LoggerFactory.getLogger("VPNRepository")

    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.Disconnected)
    val connectionState: Flow<ConnectionState> = _connectionState.asStateFlow()

    private val _selectedServer = MutableStateFlow<VPNServer?>(null)
    val selectedServer: Flow<VPNServer?> = _selectedServer.asStateFlow()

    private var currentRetryCount = 0
    private val maxRetries = 3

    init {
        schedulePingWorker()
    }

    suspend fun loadServers() {
        try {
            val servers = getInitialServers()
            serverDao.insertServers(servers)
            logger.info("Loaded ${servers.size} servers")
        } catch (e: Exception) {
            logger.error("Failed to load servers", e)
        }
    }

    fun getServers(): Flow<List<VPNServer>> {
        return serverDao.getAllServersSortedByLatency()
    }

    fun getOnlineServers(): Flow<List<VPNServer>> {
        return serverDao.getOnlineServers()
    }

    suspend fun connect(server: VPNServer): Result<Unit> {
        return try {
            _connectionState.value = ConnectionState.Connecting
            _selectedServer.value = server

            val credentials = VPNCredentials(
                username = "vpn_user",
                password = "vpn_password",
                serverId = server.id
            )

            vpnProvider.storeCredentials(credentials)

            val result = vpnProvider.connect(server, credentials)
            result.onSuccess {
                _connectionState.value = ConnectionState.Connected(server)
                currentRetryCount = 0
                logger.info("Connected to ${server.displayName}")
            }.onFailure { e ->
                _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
                logger.error("Connection failed", e)
                handleConnectionFailure(server)
            }

            result
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
            logger.error("Error during connect", e)
            Result.failure(e)
        }
    }

    suspend fun disconnect(): Result<Unit> {
        return try {
            _connectionState.value = ConnectionState.Disconnecting
            val result = vpnProvider.disconnect()
            result.onSuccess {
                _connectionState.value = ConnectionState.Disconnected
                _selectedServer.value = null
                logger.info("Disconnected successfully")
            }.onFailure { e ->
                _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
                logger.error("Disconnection failed", e)
            }
            result
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.Error(e.message ?: "Unknown error")
            logger.error("Error during disconnect", e)
            Result.failure(e)
        }
    }

    suspend fun isConnected(): Boolean {
        return vpnProvider.isConnected()
    }

    suspend fun updateServerLatency(serverId: String) {
        try {
            val server = serverDao.getServerById(serverId) ?: return
            val pingResult = vpnProvider.ping(server)
            pingResult.onSuccess { latency ->
                val updatedServer = server.copy(
                    latency = latency,
                    lastLatencyUpdate = System.currentTimeMillis()
                )
                serverDao.updateServer(updatedServer)
                logger.info("Updated latency for $serverId: ${latency}ms")
            }
        } catch (e: Exception) {
            logger.error("Failed to update latency", e)
        }
    }

    suspend fun updateAllLatencies() {
        try {
            val servers = serverDao.getOnlineServers()
            servers.collect { serverList ->
                serverList.forEach { server ->
                    updateServerLatency(server.id)
                }
            }
        } catch (e: Exception) {
            logger.error("Failed to update all latencies", e)
        }
    }

    private suspend fun handleConnectionFailure(server: VPNServer) {
        if (currentRetryCount < maxRetries) {
            currentRetryCount++
            logger.info("Retrying connection (attempt $currentRetryCount/$maxRetries)")

            // Find fallback server
            val fallbackServer = serverDao.getServersByCountry(server.country)
                .filter { it.id != server.id }
                .firstOrNull()

            if (fallbackServer != null) {
                logger.info("Attempting fallback to ${fallbackServer.displayName}")
                connect(fallbackServer)
            } else {
                logger.warn("No fallback server available")
            }
        } else {
            logger.error("Max retries reached")
            currentRetryCount = 0
        }
    }

    private fun schedulePingWorker() {
        val pingWorkRequest = PeriodicWorkRequestBuilder<PingWorker>(
            15, TimeUnit.MINUTES
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .setBackoffPolicy(
                BackoffPolicy.EXPONENTIAL,
                PeriodicWorkRequestBuilder.MIN_BACKOFF_MILLIS,
                TimeUnit.MINUTES
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            "ping_worker",
            ExistingPeriodicWorkPolicy.KEEP,
            pingWorkRequest
        )
        logger.info("Ping worker scheduled")
    }

    private fun getInitialServers(): List<VPNServer> {
        return listOf(
            VPNServer(
                id = "us-east-1",
                name = "New York",
                country = "United States",
                city = "New York",
                address = "us-east-1.vpn.example.com",
                port = 51820,
                latitude = 40.7128,
                longitude = -74.0060,
                latency = 45,
                sortIndex = 0
            ),
            VPNServer(
                id = "us-west-1",
                name = "Los Angeles",
                country = "United States",
                city = "Los Angeles",
                address = "us-west-1.vpn.example.com",
                port = 51820,
                latitude = 34.0522,
                longitude = -118.2437,
                latency = 55,
                sortIndex = 1
            ),
            VPNServer(
                id = "eu-west-1",
                name = "London",
                country = "United Kingdom",
                city = "London",
                address = "eu-west-1.vpn.example.com",
                port = 51820,
                latitude = 51.5074,
                longitude = -0.1278,
                latency = 75,
                sortIndex = 2
            ),
            VPNServer(
                id = "eu-central-1",
                name = "Frankfurt",
                country = "Germany",
                city = "Frankfurt",
                address = "eu-central-1.vpn.example.com",
                port = 51820,
                latitude = 50.1109,
                longitude = 8.6821,
                latency = 85,
                sortIndex = 3
            ),
            VPNServer(
                id = "ap-southeast-1",
                name = "Singapore",
                country = "Singapore",
                city = "Singapore",
                address = "ap-southeast-1.vpn.example.com",
                port = 51820,
                latitude = 1.3521,
                longitude = 103.8198,
                latency = 120,
                sortIndex = 4
            ),
            VPNServer(
                id = "ap-northeast-1",
                name = "Tokyo",
                country = "Japan",
                city = "Tokyo",
                address = "ap-northeast-1.vpn.example.com",
                port = 51820,
                latitude = 35.6762,
                longitude = 139.6503,
                latency = 105,
                sortIndex = 5
            ),
            VPNServer(
                id = "ca-central-1",
                name = "Toronto",
                country = "Canada",
                city = "Toronto",
                address = "ca-central-1.vpn.example.com",
                port = 51820,
                latitude = 43.6532,
                longitude = -79.3832,
                latency = 35,
                sortIndex = 6
            ),
            VPNServer(
                id = "au-southeast-1",
                name = "Sydney",
                country = "Australia",
                city = "Sydney",
                address = "au-southeast-1.vpn.example.com",
                port = 51820,
                latitude = -33.8688,
                longitude = 151.2093,
                latency = 180,
                sortIndex = 7
            )
        )
    }
}
