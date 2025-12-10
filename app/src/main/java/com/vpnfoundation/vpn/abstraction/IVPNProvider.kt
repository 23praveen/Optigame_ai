package com.vpnfoundation.vpn.abstraction

import com.vpnfoundation.data.model.VPNCredentials
import com.vpnfoundation.data.model.VPNServer
import kotlinx.coroutines.flow.Flow

interface IVPNProvider {
    /**
     * Connect to a VPN server
     */
    suspend fun connect(server: VPNServer, credentials: VPNCredentials): Result<Unit>

    /**
     * Disconnect from VPN
     */
    suspend fun disconnect(): Result<Unit>

    /**
     * Check current connection status
     */
    suspend fun isConnected(): Boolean

    /**
     * Get connection status flow
     */
    fun observeConnectionStatus(): Flow<Boolean>

    /**
     * Ping a server and return latency in milliseconds
     */
    suspend fun ping(server: VPNServer): Result<Int>

    /**
     * Get telemetry data
     */
    suspend fun getTelemetry(): VPNTelemetry

    /**
     * Store credentials securely
     */
    suspend fun storeCredentials(credentials: VPNCredentials): Result<Unit>

    /**
     * Retrieve stored credentials
     */
    suspend fun getCredentials(serverId: String): Result<VPNCredentials?>

    /**
     * Delete stored credentials
     */
    suspend fun deleteCredentials(serverId: String): Result<Unit>

    /**
     * Get supported protocols
     */
    fun getSupportedProtocols(): List<String>
}

data class VPNTelemetry(
    val bytesIn: Long = 0,
    val bytesOut: Long = 0,
    val packetsIn: Long = 0,
    val packetsOut: Long = 0,
    val connectionDuration: Long = 0
)
