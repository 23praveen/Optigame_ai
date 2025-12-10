package com.example.perfmonitor.presentation

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.perfmonitor.domain.model.OverlayConfig
import com.example.perfmonitor.domain.model.PerformanceMetrics
import com.example.perfmonitor.domain.model.PerformanceRecommendation
import com.example.perfmonitor.domain.model.VpnStatus
import com.example.perfmonitor.service.MonitoringForegroundService
import com.example.perfmonitor.ui.theme.PerformanceMonitorTheme
import dagger.hilt.android.AndroidEntryPoint

/**
 * Main activity for managing the performance monitoring overlay
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    
    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        // Permission result will be handled in onResume
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            PerformanceMonitorTheme {
                MainScreen()
            }
        }
    }
    
    override fun onResume() {
        super.onResume()
        // Check if overlay permission was granted
        if (hasOverlayPermission()) {
            // Permission granted, service can now show overlay
        }
    }
    
    private fun hasOverlayPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(this)
        } else {
            true
        }
    }
    
    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !hasOverlayPermission()) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            overlayPermissionLauncher.launch(intent)
        }
    }
}

@Composable
fun MainScreen() {
    val context = LocalContext.current
    val viewModel: MainViewModel = hiltViewModel()
    
    val currentMetrics by viewModel.currentMetrics.collectAsStateWithLifecycle()
    val vpnStatus by viewModel.vpnStatus.collectAsStateWithLifecycle()
    val recommendations by viewModel.recommendations.collectAsStateWithLifecycle()
    val isServiceRunning by viewModel.isServiceRunning.collectAsStateWithLifecycle()
    val overlayConfig by viewModel.overlayConfig.collectAsStateWithLifecycle()
    
    val hasOverlayPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            Settings.canDrawOverlays(context)
        } else {
            true
        }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Performance Monitor") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Service Control Section
            item {
                ServiceControlSection(
                    isServiceRunning = isServiceRunning,
                    hasOverlayPermission = hasOverlayPermission,
                    onStartService = { viewModel.startMonitoringService() },
                    onStopService = { viewModel.stopMonitoringService() },
                    onRequestPermission = {
                        val intent = Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:${context.packageName}")
                        )
                        context.startActivity(intent)
                    }
                )
            }
            
            // Current Metrics Section
            item {
                MetricsSection(
                    metrics = currentMetrics,
                    vpnStatus = vpnStatus
                )
            }
            
            // Recommendations Section
            if (recommendations.isNotEmpty()) {
                item {
                    Text(
                        text = "Performance Recommendations",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                items(recommendations) { recommendation ->
                    RecommendationCard(recommendation = recommendation)
                }
            }
            
            // Overlay Configuration Section
            item {
                OverlayConfigSection(
                    config = overlayConfig,
                    onConfigChanged = { viewModel.updateOverlayConfig(it) }
                )
            }
            
            // Demo Mode Section
            item {
                DemoModeSection(
                    onStartDemo = { viewModel.startDemoMode() },
                    onStopDemo = { viewModel.stopDemoMode() },
                    isDemoRunning = viewModel.isDemoRunning.collectAsState().value
                )
            }
        }
    }
}

@Composable
fun ServiceControlSection(
    isServiceRunning: Boolean,
    hasOverlayPermission: Boolean,
    onStartService: () -> Unit,
    onStopService: () -> Unit,
    onRequestPermission: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isServiceRunning) Color(0x66228B22) else Color(0x66444AA0)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isServiceRunning) Icons.Default.PlayCircle else Icons.Default.PauseCircle,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Performance Monitoring",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                    Text(
                        text = if (isServiceRunning) "Active" else "Inactive",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            if (!hasOverlayPermission) {
                // Permission required
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color.Yellow,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Overlay permission required",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.Yellow
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = onRequestPermission,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Grant Overlay Permission")
                    }
                }
            } else {
                // Permission granted
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isServiceRunning) {
                        OutlinedButton(
                            onClick = onStopService,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Stop")
                        }
                    } else {
                        Button(
                            onClick = onStartService,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Start")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricsSection(
    metrics: PerformanceMetrics,
    vpnStatus: VpnStatus
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Current Performance Metrics",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.heightIn(max = 120.dp)
            ) {
                item {
                    MetricSummary("CPU", "${metrics.cpuUsage.toInt()}%", getCpuColor(metrics.cpuUsage))
                }
                item {
                    MetricSummary("GPU", "${metrics.gpuUsage.toInt()}%", getGpuColor(metrics.gpuUsage))
                }
                item {
                    MetricSummary("MEM", "${metrics.memoryUsage.toInt()}%", getMemoryColor(metrics.memoryUsage))
                }
                item {
                    MetricSummary("FPS", "${metrics.fps.toInt()}", getFpsColor(metrics.fps))
                }
                item {
                    MetricSummary("TEMP", "${metrics.temperature.toInt()}°C", getTemperatureColor(metrics.temperature))
                }
                item {
                    MetricSummary("PING", "${metrics.ping.latency}ms", getPingColor(metrics.ping.latency))
                }
            }
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // VPN Status
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Default.VpnLock,
                    contentDescription = null,
                    tint = if (vpnStatus.isConnected) Color.Green else Color.Red
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "VPN: ${if (vpnStatus.isConnected) "Connected" else "Disconnected"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (vpnStatus.isConnected) Color.Green else Color.Red
                )
            }
        }
    }
}

@Composable
fun MetricSummary(label: String, value: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = color
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun RecommendationCard(recommendation: PerformanceRecommendation) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0x66FF8800))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when (recommendation.category) {
                        RecommendationCategory.CPU -> "🔧"
                        RecommendationCategory.GPU -> "🎮"
                        RecommendationCategory.MEMORY -> "💾"
                        RecommendationCategory.TEMPERATURE -> "🌡️"
                        RecommendationCategory.NETWORK -> "📶"
                        RecommendationCategory.FPS -> "⚡"
                    },
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = recommendation.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White
                    )
                    Text(
                        text = "Priority: ${recommendation.priority}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = recommendation.description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
    }
}

@Composable
fun OverlayConfigSection(
    config: OverlayConfig,
    onConfigChanged: (OverlayConfig) -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Overlay Configuration",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Enable/Disable toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Enable Overlay")
                Switch(
                    checked = config.isEnabled,
                    onCheckedChange = { onConfigChanged(config.copy(isEnabled = it)) }
                )
            }
            
            // Opacity slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Opacity: ${(config.opacity * 100).toInt()}%")
                Slider(
                    value = config.opacity,
                    onValueChange = { onConfigChanged(config.copy(opacity = it)) },
                    valueRange = 0.3f..1.0f
                )
            }
            
            // Auto hide toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Auto Hide")
                Switch(
                    checked = config.autoHide,
                    onCheckedChange = { onConfigChanged(config.copy(autoHide = it)) }
                )
            }
        }
    }
}

@Composable
fun DemoModeSection(
    onStartDemo: () -> Unit,
    onStopDemo: () -> Unit,
    isDemoRunning: Boolean
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Demo Mode",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Test the overlay with simulated performance metrics",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            if (isDemoRunning) {
                OutlinedButton(
                    onClick = onStopDemo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Stop, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Stop Demo")
                }
            } else {
                Button(
                    onClick = onStartDemo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start Demo")
                }
            }
        }
    }
}

// Color helpers (same as in OverlayView)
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