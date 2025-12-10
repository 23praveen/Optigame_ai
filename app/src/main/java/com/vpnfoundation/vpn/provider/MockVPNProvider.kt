package com.vpnfoundation.vpn.provider

import com.vpnfoundation.data.model.VPNCredentials
import com.vpnfoundation.data.model.VPNServer
import com.vpnfoundation.vpn.abstraction.IVPNProvider
import com.vpnfoundation.vpn.abstraction.VPNTelemetry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.slf4j.LoggerFactory
import kotlin.random.Random

class MockVPNProvider : IVPNProvider {
    private val logger = LoggerFactory.getLogger("MockVPNProvider")
    private val _connectionStatus = MutableStateFlow(false)
    private val credentialsMap = mutableMapOf<String, VPNCredentials>()
    private var currentServer: VPNServer? = null
    private var connectionStartTime: Long = 0

    override suspend fun connect(server: VPNServer, credentials: VPNCredentials): Result<Unit> {
        return try {
            logger.info("Connecting to ${server.displayName}")
            delay(1500) // Simulate connection delay
            currentServer = server
            connectionStartTime = System.currentTimeMillis()
            _connectionStatus.value = true
            logger.info("Connected to ${server.displayName}")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to connect", e)
            Result.failure(e)
        }
    }

    override suspend fun disconnect(): Result<Unit> {
        return try {
            logger.info("Disconnecting from VPN")
            delay(800)
            currentServer = null
            _connectionStatus.value = false
            logger.info("Disconnected from VPN")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to disconnect", e)
            Result.failure(e)
        }
    }

    override suspend fun isConnected(): Boolean {
        return _connectionStatus.value
    }

    override fun observeConnectionStatus(): Flow<Boolean> {
        return _connectionStatus.asStateFlow()
    }

    override suspend fun ping(server: VPNServer): Result<Int> {
        return try {
            // Simulate ping with random latency between 5-150ms
            val latency = Random.nextInt(5, 150)
            delay(500) // Simulate ping operation
            logger.info("Ping to ${server.displayName}: ${latency}ms")
            Result.success(latency)
        } catch (e: Exception) {
            logger.error("Ping failed", e)
            Result.failure(e)
        }
    }

    override suspend fun getTelemetry(): VPNTelemetry {
        val duration = if (connectionStartTime > 0) {
            System.currentTimeMillis() - connectionStartTime
        } else {
            0
        }
        return VPNTelemetry(
            bytesIn = Random.nextLong(1000, 1000000),
            bytesOut = Random.nextLong(1000, 1000000),
            packetsIn = Random.nextLong(100, 10000),
            packetsOut = Random.nextLong(100, 10000),
            connectionDuration = duration
        )
    }

    override suspend fun storeCredentials(credentials: VPNCredentials): Result<Unit> {
        return try {
            credentialsMap[credentials.serverId] = credentials
            logger.info("Credentials stored for ${credentials.serverId}")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to store credentials", e)
            Result.failure(e)
        }
    }

    override suspend fun getCredentials(serverId: String): Result<VPNCredentials?> {
        return try {
            val creds = credentialsMap[serverId]
            Result.success(creds)
        } catch (e: Exception) {
            logger.error("Failed to retrieve credentials", e)
            Result.failure(e)
        }
    }

    override suspend fun deleteCredentials(serverId: String): Result<Unit> {
        return try {
            credentialsMap.remove(serverId)
            logger.info("Credentials deleted for $serverId")
            Result.success(Unit)
        } catch (e: Exception) {
            logger.error("Failed to delete credentials", e)
            Result.failure(e)
        }
    }

    override fun getSupportedProtocols(): List<String> {
        return listOf("WireGuard", "OpenVPN")
    }
}
