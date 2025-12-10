package com.example.perfmonitor.domain.engine

import com.example.perfmonitor.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Rule-based recommendations engine that analyzes performance metrics
 * and provides actionable recommendations
 */
@Singleton
class RecommendationsEngine @Inject constructor() {
    
    companion object {
        // Threshold values for triggering recommendations
        private const val HIGH_CPU_THRESHOLD = 80f
        private const val CRITICAL_CPU_THRESHOLD = 95f
        private const val HIGH_GPU_THRESHOLD = 85f
        private const val CRITICAL_GPU_THRESHOLD = 95f
        private const val HIGH_MEMORY_THRESHOLD = 85f
        private const val CRITICAL_MEMORY_THRESHOLD = 95f
        private const val HIGH_TEMPERATURE_THRESHOLD = 45f
        private const val CRITICAL_TEMPERATURE_THRESHOLD = 55f
        private const val LOW_FPS_THRESHOLD = 30f
        private const val POOR_FPS_THRESHOLD = 15f
        private const val HIGH_PING_THRESHOLD = 200L
        private const val POOR_PING_THRESHOLD = 500L
    }
    
    /**
     * Analyze metrics and generate recommendations
     */
    fun analyzeMetrics(metrics: PerformanceMetrics): List<PerformanceRecommendation> {
        val recommendations = mutableListOf<PerformanceRecommendation>()
        
        // Analyze CPU usage
        analyzeCpuUsage(metrics.cpuUsage)?.let { recommendations.add(it) }
        
        // Analyze GPU usage
        analyzeGpuUsage(metrics.gpuUsage)?.let { recommendations.add(it) }
        
        // Analyze memory usage
        analyzeMemoryUsage(metrics.memoryUsage)?.let { recommendations.add(it) }
        
        // Analyze temperature
        analyzeTemperature(metrics.temperature)?.let { recommendations.add(it) }
        
        // Analyze FPS
        analyzeFps(metrics.fps)?.let { recommendations.add(it) }
        
        // Analyze network ping
        analyzePing(metrics.ping)?.let { recommendations.add(it) }
        
        // Analyze combined issues
        analyzeCombinedIssues(metrics)?.let { recommendations.addAll(it) }
        
        return recommendations
    }
    
    /**
     * Get a flow of recommendations based on continuous metric analysis
     */
    fun getRecommendationsFlow(metricsFlow: Flow<PerformanceMetrics>): Flow<PerformanceRecommendation> = flow {
        var lastAnalysis = emptyList<PerformanceRecommendation>()
        var lastAnalysisTime = 0L
        
        metricsFlow.collect { metrics ->
            // Throttle analysis to avoid too many recommendations
            val currentTime = System.currentTimeMillis()
            if (currentTime - lastAnalysisTime > 5000) { // Analyze every 5 seconds
                val newRecommendations = analyzeMetrics(metrics)
                
                // Only emit new recommendations (avoid duplicates)
                newRecommendations.filter { newRec ->
                    lastAnalysis.none { it.id == newRec.id }
                }.forEach { recommendation ->
                    emit(recommendation)
                }
                
                lastAnalysis = newRecommendations
                lastAnalysisTime = currentTime
            }
        }
    }
    
    private fun analyzeCpuUsage(cpuUsage: Float): PerformanceRecommendation? {
        return when {
            cpuUsage >= CRITICAL_CPU_THRESHOLD -> PerformanceRecommendation(
                id = "cpu_critical_${System.currentTimeMillis()}",
                title = "Critical CPU Usage",
                description = "CPU usage is critically high at ${"%.1f".format(cpuUsage)}%. Consider reducing graphics quality or closing background apps.",
                priority = RecommendationPriority.CRITICAL,
                category = RecommendationCategory.CPU,
                action = RecommendationAction.ReduceGraphics
            )
            cpuUsage >= HIGH_CPU_THRESHOLD -> PerformanceRecommendation(
                id = "cpu_high_${System.currentTimeMillis()}",
                title = "High CPU Usage",
                description = "CPU usage is high at ${"%.1f".format(cpuUsage)}%. Close background apps to improve performance.",
                priority = RecommendationPriority.HIGH,
                category = RecommendationCategory.CPU,
                action = RecommendationAction.CloseBackgroundApps
            )
            else -> null
        }
    }
    
    private fun analyzeGpuUsage(gpuUsage: Float): PerformanceRecommendation? {
        return when {
            gpuUsage >= CRITICAL_GPU_THRESHOLD -> PerformanceRecommendation(
                id = "gpu_critical_${System.currentTimeMillis()}",
                title = "Critical GPU Usage",
                description = "GPU usage is critically high at ${"%.1f".format(gpuUsage)}%. Reduce graphics settings immediately.",
                priority = RecommendationPriority.CRITICAL,
                category = RecommendationCategory.GPU,
                action = RecommendationAction.ReduceGraphics
            )
            gpuUsage >= HIGH_GPU_THRESHOLD -> PerformanceRecommendation(
                id = "gpu_high_${System.currentTimeMillis()}",
                title = "High GPU Usage",
                description = "GPU usage is high at ${"%.1f".format(gpuUsage)}%. Consider lowering graphics quality.",
                priority = RecommendationPriority.HIGH,
                category = RecommendationCategory.GPU,
                action = RecommendationAction.ReduceGraphics
            )
            else -> null
        }
    }
    
    private fun analyzeMemoryUsage(memoryUsage: Float): PerformanceRecommendation? {
        return when {
            memoryUsage >= CRITICAL_MEMORY_THRESHOLD -> PerformanceRecommendation(
                id = "memory_critical_${System.currentTimeMillis()}",
                title = "Critical Memory Usage",
                description = "Memory usage is critically high at ${"%.1f".format(memoryUsage)}%. Close apps immediately.",
                priority = RecommendationPriority.CRITICAL,
                category = RecommendationCategory.MEMORY,
                action = RecommendationAction.CloseBackgroundApps
            )
            memoryUsage >= HIGH_MEMORY_THRESHOLD -> PerformanceRecommendation(
                id = "memory_high_${System.currentTimeMillis()}",
                title = "High Memory Usage",
                description = "Memory usage is high at ${"%.1f".format(memoryUsage)}%. Close some background apps.",
                priority = RecommendationPriority.HIGH,
                category = RecommendationCategory.MEMORY,
                action = RecommendationAction.CloseBackgroundApps
            )
            else -> null
        }
    }
    
    private fun analyzeTemperature(temperature: Float): PerformanceRecommendation? {
        return when {
            temperature >= CRITICAL_TEMPERATURE_THRESHOLD -> PerformanceRecommendation(
                id = "temp_critical_${System.currentTimeMillis()}",
                title = "Critical Device Temperature",
                description = "Device temperature is dangerously high at ${"%.1f".format(temperature)}°C. Enable cooling or reduce performance.",
                priority = RecommendationPriority.CRITICAL,
                category = RecommendationCategory.TEMPERATURE,
                action = RecommendationAction.EnableCooling
            )
            temperature >= HIGH_TEMPERATURE_THRESHOLD -> PerformanceRecommendation(
                id = "temp_high_${System.currentTimeMillis()}",
                title = "High Device Temperature",
                description = "Device temperature is high at ${"%.1f".format(temperature)}°C. Monitor performance.",
                priority = RecommendationPriority.MEDIUM,
                category = RecommendationCategory.TEMPERATURE,
                action = RecommendationAction.EnableCooling
            )
            else -> null
        }
    }
    
    private fun analyzeFps(fps: Float): PerformanceRecommendation? {
        return when {
            fps <= POOR_FPS_THRESHOLD -> PerformanceRecommendation(
                id = "fps_poor_${System.currentTimeMillis()}",
                title = "Poor Frame Rate",
                description = "Frame rate is very poor at ${"%.1f".format(fps)} FPS. Reduce all graphics settings.",
                priority = RecommendationPriority.CRITICAL,
                category = RecommendationCategory.FPS,
                action = RecommendationAction.ReduceGraphics
            )
            fps <= LOW_FPS_THRESHOLD -> PerformanceRecommendation(
                id = "fps_low_${System.currentTimeMillis()}",
                title = "Low Frame Rate",
                description = "Frame rate is low at ${"%.1f".format(fps)} FPS. Consider lowering graphics quality.",
                priority = RecommendationPriority.HIGH,
                category = RecommendationCategory.FPS,
                action = RecommendationAction.ReduceGraphics
            )
            else -> null
        }
    }
    
    private fun analyzePing(ping: PingResult): PerformanceRecommendation? {
        return when {
            ping.latency >= POOR_PING_THRESHOLD -> PerformanceRecommendation(
                id = "ping_poor_${System.currentTimeMillis()}",
                title = "Poor Network Latency",
                description = "Network latency is very high at ${ping.latency}ms. Switch to a different VPN server.",
                priority = RecommendationPriority.HIGH,
                category = RecommendationCategory.NETWORK,
                action = RecommendationAction.SwitchServer
            )
            ping.latency >= HIGH_PING_THRESHOLD -> PerformanceRecommendation(
                id = "ping_high_${System.currentTimeMillis()}",
                title = "High Network Latency",
                description = "Network latency is high at ${ping.latency}ms. Consider switching VPN servers.",
                priority = RecommendationPriority.MEDIUM,
                category = RecommendationCategory.NETWORK,
                action = RecommendationAction.SwitchServer
            )
            else -> null
        }
    }
    
    private fun analyzeCombinedIssues(metrics: PerformanceMetrics): List<PerformanceRecommendation>? {
        val recommendations = mutableListOf<PerformanceRecommendation>()
        
        // Detect thermal throttling scenario
        if (metrics.temperature > HIGH_TEMPERATURE_THRESHOLD && 
            (metrics.cpuUsage > HIGH_CPU_THRESHOLD || metrics.gpuUsage > HIGH_GPU_THRESHOLD)) {
            recommendations.add(
                PerformanceRecommendation(
                    id = "thermal_combined_${System.currentTimeMillis()}",
                    title = "Thermal Throttling Risk",
                    description = "High temperature combined with high CPU/GPU usage may cause thermal throttling. Reduce performance settings.",
                    priority = RecommendationPriority.HIGH,
                    category = RecommendationCategory.TEMPERATURE,
                    action = RecommendationAction.ReduceGraphics
                )
            )
        }
        
        // Detect memory pressure scenario
        if (metrics.memoryUsage > HIGH_MEMORY_THRESHOLD && metrics.fps < LOW_FPS_THRESHOLD) {
            recommendations.add(
                PerformanceRecommendation(
                    id = "memory_fps_combined_${System.currentTimeMillis()}",
                    title = "Memory Pressure Affecting Performance",
                    description = "High memory usage may be causing frame drops. Close background apps.",
                    priority = RecommendationPriority.HIGH,
                    category = RecommendationCategory.MEMORY,
                    action = RecommendationAction.CloseBackgroundApps
                )
            )
        }
        
        return if (recommendations.isNotEmpty()) recommendations else null
    }
    
    /**
     * Get recommendation priority color for UI
     */
    fun getPriorityColor(priority: RecommendationPriority): String {
        return when (priority) {
            RecommendationPriority.CRITICAL -> "#FF4444"
            RecommendationPriority.HIGH -> "#FF8800"
            RecommendationPriority.MEDIUM -> "#FFBB00"
            RecommendationPriority.LOW -> "#44AA44"
        }
    }
    
    /**
     * Get recommendation category icon for UI
     */
    fun getCategoryIcon(category: RecommendationCategory): String {
        return when (category) {
            RecommendationCategory.CPU -> "🔧"
            RecommendationCategory.GPU -> "🎮"
            RecommendationCategory.MEMORY -> "💾"
            RecommendationCategory.TEMPERATURE -> "🌡️"
            RecommendationCategory.NETWORK -> "📶"
            RecommendationCategory.FPS -> "⚡"
        }
    }
}