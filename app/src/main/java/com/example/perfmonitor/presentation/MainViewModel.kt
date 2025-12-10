package com.example.perfmonitor.presentation

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.perfmonitor.data.repository.MonitoringRepository
import com.example.perfmonitor.domain.engine.RecommendationsEngine
import com.example.perfmonitor.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the main activity
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val monitoringRepository: MonitoringRepository,
    private val recommendationsEngine: RecommendationsEngine,
    private val sharedPreferences: SharedPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {
    
    private val _currentMetrics = MutableStateFlow(PerformanceMetrics())
    val currentMetrics: StateFlow<PerformanceMetrics> = _currentMetrics.asStateFlow()
    
    private val _vpnStatus = MutableStateFlow(VpnStatus())
    val vpnStatus: StateFlow<VpnStatus> = _vpnStatus.asStateFlow()
    
    private val _recommendations = MutableStateFlow<List<PerformanceRecommendation>>(emptyList())
    val recommendations: StateFlow<List<PerformanceRecommendation>> = _recommendations.asStateFlow()
    
    private val _overlayConfig = MutableStateFlow(loadOverlayConfig())
    val overlayConfig: StateFlow<OverlayConfig> = _overlayConfig.asStateFlow()
    
    val isServiceRunning = monitoringRepository.isMonitoring()
    val isDemoRunning = MutableStateFlow(false)
    
    init {
        observeMetricsAndRecommendations()
        loadSavedData()
    }
    
    private fun observeMetricsAndRecommendations() {
        viewModelScope.launch {
            monitoringRepository.currentMetrics.collect { metrics ->
                _currentMetrics.value = metrics
                
                // Generate recommendations based on current metrics
                val recommendations = recommendationsEngine.analyzeMetrics(metrics)
                _recommendations.value = recommendations
            }
        }
        
        viewModelScope.launch {
            monitoringRepository.vpnStatus.collect { vpnStatus ->
                _vpnStatus.value = vpnStatus
            }
        }
    }
    
    private fun loadSavedData() {
        // Load overlay config from SharedPreferences
        val config = loadOverlayConfig()
        _overlayConfig.value = config
    }
    
    private fun loadOverlayConfig(): OverlayConfig {
        return OverlayConfig(
            isEnabled = sharedPreferences.getBoolean("overlay_enabled", true),
            opacity = sharedPreferences.getFloat("overlay_opacity", 0.8f),
            position = OverlayPosition.valueOf(
                sharedPreferences.getString("overlay_position", "TOP_RIGHT") ?: "TOP_RIGHT"
            ),
            showFps = sharedPreferences.getBoolean("show_fps", true),
            showPing = sharedPreferences.getBoolean("show_ping", true),
            showCpu = sharedPreferences.getBoolean("show_cpu", true),
            showMemory = sharedPreferences.getBoolean("show_memory", true),
            showTemperature = sharedPreferences.getBoolean("show_temperature", true),
            showVpnStatus = sharedPreferences.getBoolean("show_vpn_status", true),
            autoHide = sharedPreferences.getBoolean("auto_hide", false),
            hideDelayMs = sharedPreferences.getLong("hide_delay", 5000L)
        )
    }
    
    fun startMonitoringService() {
        viewModelScope.launch {
            try {
                monitoringRepository.startMonitoring()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun stopMonitoringService() {
        viewModelScope.launch {
            try {
                monitoringRepository.stopMonitoring()
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun updateOverlayConfig(config: OverlayConfig) {
        _overlayConfig.value = config
        saveOverlayConfig(config)
    }
    
    private fun saveOverlayConfig(config: OverlayConfig) {
        sharedPreferences.edit().apply {
            putBoolean("overlay_enabled", config.isEnabled)
            putFloat("overlay_opacity", config.opacity)
            putString("overlay_position", config.position.name)
            putBoolean("show_fps", config.showFps)
            putBoolean("show_ping", config.showPing)
            putBoolean("show_cpu", config.showCpu)
            putBoolean("show_memory", config.showMemory)
            putBoolean("show_temperature", config.showTemperature)
            putBoolean("show_vpn_status", config.showVpnStatus)
            putBoolean("auto_hide", config.autoHide)
            putLong("hide_delay", config.hideDelayMs)
            apply()
        }
    }
    
    fun startDemoMode() {
        isDemoRunning.value = true
        viewModelScope.launch {
            monitoringRepository.getDemoMetrics().collect { metrics ->
                _currentMetrics.value = metrics
                
                // Generate recommendations based on demo metrics
                val recommendations = recommendationsEngine.analyzeMetrics(metrics)
                _recommendations.value = recommendations
            }
        }
    }
    
    fun stopDemoMode() {
        isDemoRunning.value = false
        viewModelScope.launch {
            monitoringRepository.stopMonitoring()
        }
    }
    
    fun testPing(host: String, testType: PingTestType = PingTestType.TCP) {
        viewModelScope.launch {
            try {
                val result = monitoringRepository.testPing(host, testType)
                // Update current metrics with ping result
                _currentMetrics.value = _currentMetrics.value.copy(ping = result)
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun testVpnServers(servers: List<String>) {
        viewModelScope.launch {
            try {
                val results = monitoringRepository.testVpnServers(servers)
                // Process VPN server test results
                results.firstOrNull { it.isConnected }?.let { bestServer ->
                    val updatedPing = _currentMetrics.value.ping.copy(
                        serverName = bestServer.serverName,
                        latency = bestServer.latency
                    )
                    _currentMetrics.value = _currentMetrics.value.copy(ping = updatedPing)
                }
            } catch (e: Exception) {
                // Handle error
            }
        }
    }
    
    fun getCurrentMetricsSnapshot(): PerformanceMetrics {
        return _currentMetrics.value
    }
    
    fun isServiceRunning(): Boolean {
        return isServiceRunning
    }
    
    override fun onCleared() {
        super.onCleared()
        if (isDemoRunning.value) {
            stopDemoMode()
        }
    }
}