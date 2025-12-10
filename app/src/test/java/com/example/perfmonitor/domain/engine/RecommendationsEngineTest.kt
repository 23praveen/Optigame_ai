package com.example.perfmonitor.domain.engine

import com.example.perfmonitor.domain.model.*
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for the RecommendationsEngine
 */
class RecommendationsEngineTest {
    
    private val engine = RecommendationsEngine()
    
    @Test
    fun `test critical CPU usage generates recommendation`() {
        val metrics = PerformanceMetrics(cpuUsage = 96f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.CPU, recommendations[0].category)
        assertEquals(RecommendationPriority.CRITICAL, recommendations[0].priority)
        assertEquals("Critical CPU Usage", recommendations[0].title)
    }
    
    @Test
    fun `test high CPU usage generates recommendation`() {
        val metrics = PerformanceMetrics(cpuUsage = 85f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.CPU, recommendations[0].category)
        assertEquals(RecommendationPriority.HIGH, recommendations[0].priority)
        assertEquals("High CPU Usage", recommendations[0].title)
    }
    
    @Test
    fun `test normal CPU usage does not generate recommendation`() {
        val metrics = PerformanceMetrics(cpuUsage = 50f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertTrue(recommendations.isEmpty())
    }
    
    @Test
    fun `test critical GPU usage generates recommendation`() {
        val metrics = PerformanceMetrics(gpuUsage = 97f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.GPU, recommendations[0].category)
        assertEquals(RecommendationPriority.CRITICAL, recommendations[0].priority)
    }
    
    @Test
    fun `test high memory usage generates recommendation`() {
        val metrics = PerformanceMetrics(memoryUsage = 90f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.MEMORY, recommendations[0].category)
        assertEquals(RecommendationPriority.CRITICAL, recommendations[0].priority)
    }
    
    @Test
    fun `test high temperature generates recommendation`() {
        val metrics = PerformanceMetrics(temperature = 50f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.TEMPERATURE, recommendations[0].category)
        assertEquals(RecommendationPriority.HIGH, recommendations[0].priority)
    }
    
    @Test
    fun `test poor FPS generates recommendation`() {
        val metrics = PerformanceMetrics(fps = 12f)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.FPS, recommendations[0].category)
        assertEquals(RecommendationPriority.CRITICAL, recommendations[0].priority)
    }
    
    @Test
    fun `test high ping generates recommendation`() {
        val pingResult = PingResult(latency = 300L, isConnected = true, serverName = "test.server.com")
        val metrics = PerformanceMetrics(ping = pingResult)
        val recommendations = engine.analyzeMetrics(metrics)
        
        assertEquals(1, recommendations.size)
        assertEquals(RecommendationCategory.NETWORK, recommendations[0].category)
    }
    
    @Test
    fun `test combined thermal throttling scenario`() {
        val metrics = PerformanceMetrics(
            temperature = 50f,
            cpuUsage = 90f,
            gpuUsage = 85f
        )
        val recommendations = engine.analyzeMetrics(metrics)
        
        // Should have individual recommendations plus combined recommendation
        assertTrue(recommendations.size >= 3)
        
        val combinedRecommendations = recommendations.filter {
            it.category == RecommendationCategory.TEMPERATURE && it.title.contains("Thermal")
        }
        assertTrue(combinedRecommendations.isNotEmpty())
    }
    
    @Test
    fun `test memory pressure affecting performance scenario`() {
        val metrics = PerformanceMetrics(
            memoryUsage = 90f,
            fps = 25f
        )
        val recommendations = engine.analyzeMetrics(metrics)
        
        val combinedRecommendations = recommendations.filter {
            it.category == RecommendationCategory.MEMORY && it.title.contains("Memory Pressure")
        }
        assertTrue(combinedRecommendations.isNotEmpty())
    }
    
    @Test
    fun `test getPriorityColor returns correct colors`() {
        assertEquals("#FF4444", engine.getPriorityColor(RecommendationPriority.CRITICAL))
        assertEquals("#FF8800", engine.getPriorityColor(RecommendationPriority.HIGH))
        assertEquals("#FFBB00", engine.getPriorityColor(RecommendationPriority.MEDIUM))
        assertEquals("#44AA44", engine.getPriorityColor(RecommendationPriority.LOW))
    }
    
    @Test
    fun `test getCategoryIcon returns correct icons`() {
        assertEquals("🔧", engine.getCategoryIcon(RecommendationCategory.CPU))
        assertEquals("🎮", engine.getCategoryIcon(RecommendationCategory.GPU))
        assertEquals("💾", engine.getCategoryIcon(RecommendationCategory.MEMORY))
        assertEquals("🌡️", engine.getCategoryIcon(RecommendationCategory.TEMPERATURE))
        assertEquals("📶", engine.getCategoryIcon(RecommendationCategory.NETWORK))
        assertEquals("⚡", engine.getCategoryIcon(RecommendationCategory.FPS))
    }
}