package com.example.perfmonitor.data.repository

import com.example.perfmonitor.data.collector.*
import com.example.perfmonitor.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that aggregates and exposes all performance metrics via flows
 */
@Singleton
class MonitoringRepository @Inject constructor(
    private val cpuCollector: CpuMetricsCollector,
    private val memoryCollector: MemoryMetricsCollector,
    private val temperatureCollector: TemperatureMetricsCollector,
    private val gpuCollector: GpuMetricsCollector,
    private val fpsCollector: FpsMetricsCollector,
    private val pingCollector: PingMetricsCollector,
    private val vpnCollector: VpnStatusCollector
) {
    
    private val repositoryMutex = Mutex()
    private var isCollecting = false
    
    // State holders for latest metrics
    private val _currentMetrics = MutableStateFlow(PerformanceMetrics())
    val currentMetrics: StateFlow<PerformanceMetrics> = _currentMetrics.asStateFlow()
    
    private val _vpnStatus = MutableStateFlow(VpnStatus())
    val vpnStatus: StateFlow<VpnStatus> = _vpnStatus.asStateFlow()
    
    private val _pingResults = MutableStateFlow<List<PingResult>>(emptyList())
    val pingResults: StateFlow<List<PingResult>> = _pingResults.asStateFlow()
    
    /**
     * Start collecting all metrics
     */
    suspend fun startMonitoring() = repositoryMutex.withLock {
        if (isCollecting) return@withLock
        
        isCollecting = true
        
        // Start collecting CPU metrics
        launch {
            cpuCollector.collectCpuUsage().collect { cpuUsage ->
                updateMetrics { it.copy(cpuUsage = cpuUsage) }
            }
        }
        
        // Start collecting memory metrics
        launch {
            memoryCollector.collectMemoryUsage().collect { memoryUsage ->
                updateMetrics { it.copy(memoryUsage = memoryUsage) }
            }
        }
        
        // Start collecting temperature metrics
        launch {
            temperatureCollector.collectTemperature().collect { temperature ->
                updateMetrics { it.copy(temperature = temperature) }
            }
        }
        
        // Start collecting GPU metrics
        launch {
            gpuCollector.collectGpuUsage().collect { gpuUsage ->
                updateMetrics { it.copy(gpuUsage = gpuUsage) }
            }
        }
        
        // Start collecting FPS metrics
        launch {
            fpsCollector.getFpsFlow().collect { fps ->
                updateMetrics { it.copy(fps = fps) }
            }
        }
        
        // Start collecting VPN status
        launch {
            vpnCollector.collectVpnStatus().collect { vpnStatus ->
                _vpnStatus.value = vpnStatus
            }
        }
        
        // Periodically test VPN server connectivity
        launch {
            testVpnConnectivity()
        }
    }
    
    /**
     * Stop collecting metrics
     */
    suspend fun stopMonitoring() = repositoryMutex.withLock {
        isCollecting = false
        fpsCollector.stopCollecting()
    }
    
    /**
     * Test ping to a specific host
     */
    suspend fun testPing(host: String, testType: PingTestType = PingTestType.TCP): PingResult {
        return if (testType == PingTestType.ICMP) {
            pingCollector.pingICMP(host).take(1).toList().firstOrNull() ?: PingResult()
        } else {
            pingCollector.pingTCP(host).take(1).toList().firstOrNull() ?: PingResult()
        }
    }
    
    /**
     * Test multiple VPN servers
     */
    suspend fun testVpnServers(servers: List<String>): List<PingResult> {
        return try {
            pingCollector.testVpnServers(servers).take(1).toList().firstOrNull() ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get current performance metrics snapshot
     */
    fun getCurrentMetricsSnapshot(): PerformanceMetrics = _currentMetrics.value
    
    /**
     * Get demo mode metrics for testing overlay
     */
    fun getDemoMetrics(): Flow<PerformanceMetrics> = flow {
        var demoFps = 60f
        var demoCpu = 25f
        var demoMemory = 60f
        var demoTemp = 35f
        var demoGpu = 30f
        
        while (true) {
            // Add some variation to demo metrics
            demoFps = 60f + (Math.random().toFloat() - 0.5f) * 10f
            demoCpu = 25f + (Math.random().toFloat() - 0.5f) * 20f
            demoMemory = 60f + (Math.random().toFloat() - 0.5f) * 15f
            demoTemp = 35f + (Math.random().toFloat() - 0.5f) * 10f
            demoGpu = 30f + (Math.random().toFloat() - 0.5f) * 25f
            
            val demoMetrics = PerformanceMetrics(
                cpuUsage = demoCpu.coerceIn(0f, 100f),
                gpuUsage = demoGpu.coerceIn(0f, 100f),
                memoryUsage = demoMemory.coerceIn(0f, 100f),
                temperature = demoTemp,
                fps = demoFps.coerceIn(30f, 120f),
                ping = PingResult(
                    latency = (50 + (Math.random() * 100).toLong()),
                    isConnected = true,
                    serverName = "demo.vpn.server",
                    testType = PingTestType.TCP
                )
            )
            
            emit(demoMetrics)
            kotlinx.coroutines.delay(1000) // Update every second
        }
    }
    
    /**
     * Check if monitoring is active
     */
    fun isMonitoring(): Boolean = isCollecting
    
    private suspend fun updateMetrics(update: (PerformanceMetrics) -> PerformanceMetrics) {
        val newMetrics = update(_currentMetrics.value)
        _currentMetrics.value = newMetrics
    }
    
    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun testVpnConnectivity() {
        val vpnServers = listOf(
            "vpn1.example.com",
            "vpn2.example.com",
            "vpn3.example.com"
        )
        
        while (isCollecting) {
            try {
                val results = pingCollector.testVpnServers(vpnServers).take(1).toList().firstOrNull() ?: emptyList()
                _pingResults.value = results
            } catch (e: Exception) {
                // Log error but continue
            }
            
            kotlinx.coroutines.delay(30000) // Test every 30 seconds
        }
    }
}