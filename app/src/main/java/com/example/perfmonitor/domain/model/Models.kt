package com.example.perfmonitor.domain.model

/**
 * Domain model representing system performance metrics
 */
data class PerformanceMetrics(
    val cpuUsage: Float = 0f,
    val gpuUsage: Float = 0f,
    val memoryUsage: Float = 0f,
    val temperature: Float = 0f,
    val fps: Float = 0f,
    val ping: PingResult = PingResult(),
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Domain model for ping test results
 */
data class PingResult(
    val latency: Long = 0L,
    val isConnected: Boolean = false,
    val serverName: String = "",
    val testType: PingTestType = PingTestType.ICMP
)

/**
 * Types of ping tests available
 */
enum class PingTestType {
    ICMP, TCP
}

/**
 * VPN status information
 */
data class VpnStatus(
    val isConnected: Boolean = false,
    val profileName: String = "",
    val serverLocation: String = "",
    val protocol: String = "",
    val ipAddress: String = ""
)

/**
 * Performance recommendation from the rules engine
 */
data class PerformanceRecommendation(
    val id: String,
    val title: String,
    val description: String,
    val priority: RecommendationPriority,
    val category: RecommendationCategory,
    val action: RecommendationAction,
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Priority levels for recommendations
 */
enum class RecommendationPriority {
    LOW, MEDIUM, HIGH, CRITICAL
}

/**
 * Categories of performance issues
 */
enum class RecommendationCategory {
    CPU, GPU, MEMORY, TEMPERATURE, NETWORK, FPS
}

/**
 * Actions that can be taken for recommendations
 */
sealed class RecommendationAction {
    object ReduceGraphics : RecommendationAction()
    object CloseBackgroundApps : RecommendationAction()
    object EnableCooling : RecommendationAction()
    object SwitchServer : RecommendationAction()
    object DisableFeatures : RecommendationAction()
    data class Custom(val message: String) : RecommendationAction()
}

/**
 * Overlay configuration settings
 */
data class OverlayConfig(
    val isEnabled: Boolean = true,
    val opacity: Float = 0.8f,
    val position: OverlayPosition = OverlayPosition.TOP_RIGHT,
    val showFps: Boolean = true,
    val showPing: Boolean = true,
    val showCpu: Boolean = true,
    val showMemory: Boolean = true,
    val showTemperature: Boolean = true,
    val showVpnStatus: Boolean = true,
    val autoHide: Boolean = false,
    val hideDelayMs: Long = 5000L
)

/**
 * Overlay positions on screen
 */
enum class OverlayPosition {
    TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
}