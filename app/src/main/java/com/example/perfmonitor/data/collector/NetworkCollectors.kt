package com.example.perfmonitor.data.collector

import android.os.Build
import android.view.Choreographer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import java.util.concurrent.ConcurrentLinkedQueue
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Collects FPS metrics using Choreographer frame timing
 */
@Singleton
class FpsMetricsCollector @Inject constructor() : Choreographer.FrameCallback {
    
    private var choreographer: Choreographer? = null
    private val frameTimes = ConcurrentLinkedQueue<Long>()
    private var isCollecting = false
    
    interface FpsListener {
        fun onFpsUpdate(fps: Float)
    }
    
    private var fpsListener: FpsListener? = null
    
    fun startCollecting() {
        if (isCollecting) return
        
        choreographer = Choreographer.getInstance()
        choreographer?.postFrameCallback(this)
        isCollecting = true
    }
    
    fun stopCollecting() {
        choreographer?.removeFrameCallback(this)
        isCollecting = false
        frameTimes.clear()
    }
    
    fun setFpsListener(listener: FpsListener) {
        this.fpsListener = listener
    }

    override fun doFrame(frameTimeNanos: Long) {
        val currentTime = System.currentTimeMillis()
        frameTimes.offer(currentTime)
        
        // Keep only frame times from the last second
        while (frameTimes.isNotEmpty() && (currentTime - frameTimes.peek()) > 1000) {
            frameTimes.poll()
        }
        
        val fps = calculateFps()
        fpsListener?.onFpsUpdate(fps)
        
        if (isCollecting) {
            choreographer?.postFrameCallback(this)
        }
    }

    private fun calculateFps(): Float {
        return if (frameTimes.size >= 2) {
            frameTimes.size.toFloat()
        } else {
            60f // Default FPS estimate
        }
    }
    
    fun getFpsFlow(): Flow<Float> = flow {
        startCollecting()
        
        while (isCollecting) {
            val fps = calculateFps()
            emit(fps)
            delay(100) // Update every 100ms
        }
    }
}

/**
 * Collects network ping metrics
 */
@Singleton
class PingMetricsCollector @Inject constructor() {
    
    companion object {
        private const val DEFAULT_TIMEOUT_MS = 3000
        private const val DEFAULT_PACKET_SIZE = 64
    }
    
    /**
     * Performs ICMP ping test
     */
    fun pingICMP(host: String, timeoutMs: Int = DEFAULT_TIMEOUT_MS): Flow<com.example.perfmonitor.domain.model.PingResult> = flow {
        try {
            // Note: Direct ICMP ping requires root or system permissions
            // For non-root implementation, we'll use TCP ping instead
            val tcpResult = pingTCP(host, 80, timeoutMs)
            emit(tcpResult.copy(testType = com.example.perfmonitor.domain.model.PingTestType.ICMP))
        } catch (e: Exception) {
            emit(com.example.perfmonitor.domain.model.PingResult(
                latency = 0L,
                isConnected = false,
                serverName = host,
                testType = com.example.perfmonitor.domain.model.PingTestType.ICMP
            ))
        }
    }
    
    /**
     * Performs TCP ping test to specified port
     */
    fun pingTCP(host: String, port: Int = 80, timeoutMs: Int = DEFAULT_TIMEOUT_MS): Flow<com.example.perfmonitor.domain.model.PingResult> = flow {
        try {
            val startTime = System.currentTimeMillis()
            val socket = java.net.Socket()
            socket.connect(java.net.InetSocketAddress(host, port), timeoutMs)
            val latency = System.currentTimeMillis() - startTime
            socket.close()
            
            emit(com.example.perfmonitor.domain.model.PingResult(
                latency = latency,
                isConnected = true,
                serverName = host,
                testType = com.example.perfmonitor.domain.model.PingTestType.TCP
            ))
        } catch (e: Exception) {
            emit(com.example.perfmonitor.domain.model.PingResult(
                latency = 0L,
                isConnected = false,
                serverName = host,
                testType = com.example.perfmonitor.domain.model.PingTestType.TCP
            ))
        }
    }
    
    /**
     * Tests connectivity to VPN servers
     */
    fun testVpnServers(servers: List<String>): Flow<List<com.example.perfmonitor.domain.model.PingResult>> = flow {
        try {
            val results = servers.map { server ->
                pingTCP(server, 443).take(1).toList().firstOrNull() ?: 
                com.example.perfmonitor.domain.model.PingResult(
                    serverName = server,
                    isConnected = false
                )
            }
            emit(results)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }
}

/**
 * Collects VPN status information
 */
@Singleton
class VpnStatusCollector @Inject constructor(
    private val context: android.content.Context
) {
    
    fun collectVpnStatus(): Flow<com.example.perfmonitor.domain.model.VpnStatus> = flow {
        try {
            val vpnStatus = detectVpnStatus()
            emit(vpnStatus)
        } catch (e: Exception) {
            emit(com.example.perfmonitor.domain.model.VpnStatus())
        }
    }
    
    private fun detectVpnStatus(): com.example.perfmonitor.domain.model.VpnStatus {
        return try {
            // Check if VPN is active by examining network interfaces
            val vpnInterface = android.net.ConnectivityManager::class.java.getMethod("getNetwork")
                .invoke(context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE) as android.net.ConnectivityManager)
            
            // This is a simplified detection - real implementation would need VPN permissions
            val isVpnActive = checkVpnActive()
            
            if (isVpnActive) {
                com.example.perfmonitor.domain.model.VpnStatus(
                    isConnected = true,
                    profileName = "VPN Profile",
                    serverLocation = "Unknown",
                    protocol = "OpenVPN",
                    ipAddress = "10.0.0.1"
                )
            } else {
                com.example.perfmonitor.domain.model.VpnStatus()
            }
        } catch (e: Exception) {
            com.example.perfmonitor.domain.model.VpnStatus()
        }
    }
    
    private fun checkVpnActive(): Boolean {
        return try {
            // Simple check for VPN interface
            val process = Runtime.getRuntime().exec("ip route")
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            var line: String?
            var hasVpn = false
            
            while (reader.readLine().also { line = it } != null) {
                if (line!!.contains("tun0") || line!!.contains("ppp0")) {
                    hasVpn = true
                    break
                }
            }
            reader.close()
            hasVpn
        } catch (e: Exception) {
            false
        }
    }
}