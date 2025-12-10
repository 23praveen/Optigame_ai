package com.example.perfmonitor.presentation.overlay

import android.content.Context
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.perfmonitor.domain.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Compose-based overlay view that displays performance metrics
 */
class OverlayView(context: Context) : FrameLayout(context) {
    
    private var currentMetrics by mutableStateOf(PerformanceMetrics())
    private var currentRecommendations by mutableStateOf<List<PerformanceRecommendation>>(emptyList())
    private var isDemoMode by mutableStateOf(false)
    
    init {
        setupComposeView()
    }
    
    private fun setupComposeView() {
        val composeView = androidx.compose.ui.platform.ComposeView(context).apply {
            setContent {
                MaterialTheme {
                    OverlayContent(
                        metrics = currentMetrics,
                        recommendations = currentRecommendations,
                        isDemoMode = isDemoMode,
                        onToggleDemo = { isDemoMode = !isDemoMode },
                        onClose = { 
                            // This will be handled by the service
                        }
                    )
                }
            }
        }
        
        addView(composeView)
    }
    
    /**
     * Update the metrics displayed in the overlay
     */
    fun updateMetrics(metrics: PerformanceMetrics, recommendations: List<PerformanceRecommendation>) {
        currentMetrics = metrics
        currentRecommendations = recommendations
        
        // Also trigger demo mode if no real metrics for 5 seconds
        startDemoModeTimer()
    }
    
    private var demoModeTimer: kotlinx.coroutines.Job? = null
    
    private fun startDemoModeTimer() {
        demoModeTimer?.cancel()
        demoModeTimer = kotlinx.coroutines.GlobalScope.launch {
            delay(5000)
            isDemoMode = true
        }
    }
}

/**
 * Main overlay content composable
 */
@Composable
fun OverlayContent(
    metrics: PerformanceMetrics,
    recommendations: List<PerformanceRecommendation>,
    isDemoMode: Boolean,
    onToggleDemo: () -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
    ) {
        Card(
            modifier = Modifier
                .width(320.dp)
                .heightIn(max = 400.dp)
                .background(Color.Transparent),
            colors = CardDefaults.cardColors(
                containerColor = Color(0x99000000) // Semi-transparent black
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(scrollState)
            ) {
                // Header
                OverlayHeader(
                    isDemoMode = isDemoMode,
                    onToggleDemo = onToggleDemo,
                    onClose = onClose
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                // Performance Metrics
                Text(
                    text = "Performance Metrics",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                MetricsGrid(metrics = metrics)
                
                Spacer(modifier = Modifier.height(16.dp))
                
                // VPN Status
                if (metrics.ping.isConnected || isDemoMode) {
                    VpnStatusSection(ping = metrics.ping)
                    Spacer(modifier = Modifier.height(16.dp))
                }
                
                // Recommendations
                if (recommendations.isNotEmpty()) {
                    Text(
                        text = "Recommendations",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    recommendations.take(3).forEach { recommendation ->
                        RecommendationCard(recommendation = recommendation)
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                    
                    if (recommendations.size > 3) {
                        Text(
                            text = "+${recommendations.size - 3} more recommendations",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Footer with timestamp
                Text(
                    text = "Updated: ${java.text.SimpleDateFormat("HH:mm:ss").format(java.util.Date(metrics.timestamp))}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }
        }
    }
}

/**
 * Header section with controls
 */
@Composable
fun OverlayHeader(
    isDemoMode: Boolean,
    onToggleDemo: () -> Unit,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.MonitorHeart,
                contentDescription = "Performance Monitor",
                tint = Color.White,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Perf Monitor",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
        }
        
        Row {
            IconButton(
                onClick = onToggleDemo,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = if (isDemoMode) Icons.Default.PlayArrow else Icons.Default.Pause,
                    contentDescription = if (isDemoMode) "Demo Mode" else "Live Mode",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
            
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Grid layout for performance metrics
 */
@Composable
fun MetricsGrid(metrics: PerformanceMetrics) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.heightIn(max = 200.dp)
    ) {
        item {
            MetricCard(
                title = "CPU",
                value = "${metrics.cpuUsage.toInt()}%",
                icon = Icons.Default.Memory,
                color = getCpuColor(metrics.cpuUsage)
            )
        }
        
        item {
            MetricCard(
                title = "GPU",
                value = "${metrics.gpuUsage.toInt()}%",
                icon = Icons.Default.Games,
                color = getGpuColor(metrics.gpuUsage)
            )
        }
        
        item {
            MetricCard(
                title = "Memory",
                value = "${metrics.memoryUsage.toInt()}%",
                icon = Icons.Default.Storage,
                color = getMemoryColor(metrics.memoryUsage)
            )
        }
        
        item {
            MetricCard(
                title = "FPS",
                value = "${metrics.fps.toInt()}",
                icon = Icons.Default.Speed,
                color = getFpsColor(metrics.fps)
            )
        }
        
        item {
            MetricCard(
                title = "Temp",
                value = "${metrics.temperature.toInt()}°C",
                icon = Icons.Default.DeviceThermostat,
                color = getTemperatureColor(metrics.temperature)
            )
        }
        
        item {
            MetricCard(
                title = "Ping",
                value = "${metrics.ping.latency}ms",
                icon = Icons.Default.NetworkCheck,
                color = getPingColor(metrics.ping.latency),
                subtitle = metrics.ping.serverName
            )
        }
    }
}

/**
 * Individual metric card component
 */
@Composable
fun MetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    subtitle: String? = null
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x66000000)
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = color,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
            
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 1
                )
            }
        }
    }
}

/**
 * VPN status section
 */
@Composable
fun VpnStatusSection(ping: PingResult) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x66000000)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.VpnLock,
                contentDescription = "VPN Status",
                tint = if (ping.isConnected) Color.Green else Color.Red,
                modifier = Modifier.size(20.dp)
            )
            
            Spacer(modifier = Modifier.width(8.dp))
            
            Column {
                Text(
                    text = "VPN Status",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
                
                Text(
                    text = if (ping.isConnected) {
                        "Connected - ${ping.latency}ms"
                    } else {
                        "Disconnected"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (ping.isConnected) Color.Green else Color.Red
                )
            }
        }
    }
}

/**
 * Recommendation card component
 */
@Composable
fun RecommendationCard(recommendation: PerformanceRecommendation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0x66FF8800)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = RecommendationEngineHelper.getCategoryIcon(recommendation.category),
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = recommendation.title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = recommendation.description,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White
            )
        }
    }
}

// Helper functions for color coding metrics
@Composable
private fun getCpuColor(cpuUsage: Float): Color {
    return when {
        cpuUsage >= 95f -> Color.Red
        cpuUsage >= 80f -> Color(0xFFFF8800) // Orange
        cpuUsage >= 60f -> Color.Yellow
        else -> Color.Green
    }
}

@Composable
private fun getGpuColor(gpuUsage: Float): Color {
    return when {
        gpuUsage >= 95f -> Color.Red
        gpuUsage >= 85f -> Color(0xFFFF8800) // Orange
        gpuUsage >= 70f -> Color.Yellow
        else -> Color.Green
    }
}

@Composable
private fun getMemoryColor(memoryUsage: Float): Color {
    return when {
        memoryUsage >= 95f -> Color.Red
        memoryUsage >= 85f -> Color(0xFFFF8800) // Orange
        memoryUsage >= 70f -> Color.Yellow
        else -> Color.Green
    }
}

@Composable
private fun getFpsColor(fps: Float): Color {
    return when {
        fps < 15f -> Color.Red
        fps < 30f -> Color(0xFFFF8800) // Orange
        fps < 45f -> Color.Yellow
        else -> Color.Green
    }
}

@Composable
private fun getTemperatureColor(temperature: Float): Color {
    return when {
        temperature >= 55f -> Color.Red
        temperature >= 45f -> Color(0xFFFF8800) // Orange
        temperature >= 40f -> Color.Yellow
        else -> Color.Green
    }
}

@Composable
private fun getPingColor(ping: Long): Color {
    return when {
        ping >= 500L -> Color.Red
        ping >= 200L -> Color(0xFFFF8800) // Orange
        ping >= 100L -> Color.Yellow
        else -> Color.Green
    }
}

// Access recommendations engine from UI (will be injected properly)
private object RecommendationEngineHelper {
    private val recommendationEngine = com.example.perfmonitor.domain.engine.RecommendationsEngine()
    
    fun getCategoryIcon(category: RecommendationCategory): String {
        return recommendationEngine.getCategoryIcon(category)
    }
}