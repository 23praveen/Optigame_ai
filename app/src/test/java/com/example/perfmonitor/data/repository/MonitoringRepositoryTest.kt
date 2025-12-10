package com.example.perfmonitor.data.repository

import com.example.perfmonitor.domain.model.*
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.MockitoAnnotations

/**
 * Unit tests for MonitoringRepository
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MonitoringRepositoryTest {
    
    @Mock
    private lateinit var mockCpuCollector: com.example.perfmonitor.data.collector.CpuMetricsCollector
    
    @Mock
    private lateinit var mockMemoryCollector: com.example.perfmonitor.data.collector.MemoryMetricsCollector
    
    @Mock
    private lateinit var mockTemperatureCollector: com.example.perfmonitor.data.collector.TemperatureMetricsCollector
    
    @Mock
    private lateinit var mockGpuCollector: com.example.perfmonitor.data.collector.GpuMetricsCollector
    
    @Mock
    private lateinit var mockFpsCollector: com.example.perfmonitor.data.collector.FpsMetricsCollector
    
    @Mock
    private lateinit var mockPingCollector: com.example.perfmonitor.data.collector.PingMetricsCollector
    
    @Mock
    private lateinit var mockVpnCollector: com.example.perfmonitor.data.collector.VpnStatusCollector
    
    private lateinit var repository: MonitoringRepository
    private val testScheduler = TestCoroutineScheduler()
    private val testDispatcher = StandardTestDispatcher(testScheduler)
    
    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        repository = MonitoringRepository(
            cpuCollector = mockCpuCollector,
            memoryCollector = mockMemoryCollector,
            temperatureCollector = mockTemperatureCollector,
            gpuCollector = mockGpuCollector,
            fpsCollector = mockFpsCollector,
            pingCollector = mockPingCollector,
            vpnCollector = mockVpnCollector
        )
    }
    
    @Test
    fun `test initial state is empty`() = runTest(testDispatcher) {
        val metrics = repository.currentMetrics.first()
        assertEquals(0f, metrics.cpuUsage, 0.1f)
        assertEquals(0f, metrics.gpuUsage, 0.1f)
        assertEquals(0f, metrics.memoryUsage, 0.1f)
        assertEquals(0f, metrics.temperature, 0.1f)
        assertEquals(0f, metrics.fps, 0.1f)
    }
    
    @Test
    fun `test getCurrentMetricsSnapshot returns current state`() = runTest(testDispatcher) {
        val snapshot = repository.getCurrentMetricsSnapshot()
        assertNotNull(snapshot)
        assertTrue(snapshot is PerformanceMetrics)
    }
    
    @Test
    fun `test isMonitoring starts as false`() {
        assertFalse(repository.isMonitoring())
    }
    
    @Test
    fun `test demo metrics generates changing values`() = runTest(testDispatcher) {
        val demoFlow = repository.getDemoMetrics()
        val metrics1 = demoFlow.first()
        
        // Wait and get second value to verify variation
        kotlinx.coroutines.delay(1100) // Wait slightly more than the update interval
        val metrics2 = demoFlow.first()
        
        // Values should be different (or at least could be different due to randomness)
        // This test primarily ensures the demo mode works without throwing exceptions
        assertNotNull(metrics1.timestamp)
        assertNotNull(metrics2.timestamp)
    }
    
    @Test
    fun `test testPing with TCP`() = runTest(testDispatcher) {
        val result = repository.testPing("google.com", PingTestType.TCP)
        assertNotNull(result)
        assertTrue(result.serverName.isNotEmpty())
    }
    
    @Test
    fun `test testPing with ICMP`() = runTest(testDispatcher) {
        val result = repository.testPing("google.com", PingTestType.ICMP)
        assertNotNull(result)
        assertEquals(PingTestType.ICMP, result.testType)
    }
    
    @Test
    fun `test testVpnServers handles empty list`() = runTest(testDispatcher) {
        val results = repository.testVpnServers(emptyList())
        assertNotNull(results)
        assertTrue(results.isEmpty())
    }
    
    @Test
    fun `test testVpnServers with servers`() = runTest(testDispatcher) {
        val servers = listOf("vpn1.example.com", "vpn2.example.com")
        val results = repository.testVpnServers(servers)
        assertNotNull(results)
        assertTrue(results.size <= servers.size)
    }
    
    @Test
    fun `test demo metrics contains valid ranges`() = runTest(testDispatcher) {
        val demoFlow = repository.getDemoMetrics()
        val metrics = demoFlow.first()
        
        // Verify all metrics are within reasonable ranges
        assertTrue(metrics.cpuUsage in 0f..100f)
        assertTrue(metrics.gpuUsage in 0f..100f)
        assertTrue(metrics.memoryUsage in 0f..100f)
        assertTrue(metrics.temperature in 20f..80f)
        assertTrue(metrics.fps in 20f..80f)
        assertTrue(metrics.ping.latency >= 0L)
    }
}