package com.example.perfmonitor.di

import android.content.Context
import android.content.SharedPreferences
import com.example.perfmonitor.data.collector.*
import com.example.perfmonitor.data.repository.MonitoringRepository
import com.example.perfmonitor.domain.engine.RecommendationsEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt module providing dependencies
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    
    @Provides
    @Singleton
    fun provideSharedPreferences(@ApplicationContext context: Context): SharedPreferences {
        return context.getSharedPreferences("perf_monitor_prefs", Context.MODE_PRIVATE)
    }
    
    @Provides
    @Singleton
    fun provideCpuMetricsCollector(@ApplicationContext context: Context): CpuMetricsCollector {
        return CpuMetricsCollector(context)
    }
    
    @Provides
    @Singleton
    fun provideMemoryMetricsCollector(@ApplicationContext context: Context): MemoryMetricsCollector {
        return MemoryMetricsCollector(context)
    }
    
    @Provides
    @Singleton
    fun provideTemperatureMetricsCollector(@ApplicationContext context: Context): TemperatureMetricsCollector {
        return TemperatureMetricsCollector(context)
    }
    
    @Provides
    @Singleton
    fun provideGpuMetricsCollector(@ApplicationContext context: Context): GpuMetricsCollector {
        return GpuMetricsCollector(context)
    }
    
    @Provides
    @Singleton
    fun provideFpsMetricsCollector(): FpsMetricsCollector {
        return FpsMetricsCollector()
    }
    
    @Provides
    @Singleton
    fun providePingMetricsCollector(): PingMetricsCollector {
        return PingMetricsCollector()
    }
    
    @Provides
    @Singleton
    fun provideVpnStatusCollector(@ApplicationContext context: Context): VpnStatusCollector {
        return VpnStatusCollector(context)
    }
    
    @Provides
    @Singleton
    fun provideRecommendationsEngine(): RecommendationsEngine {
        return RecommendationsEngine()
    }
    
    @Provides
    @Singleton
    fun provideMonitoringRepository(
        cpuCollector: CpuMetricsCollector,
        memoryCollector: MemoryMetricsCollector,
        temperatureCollector: TemperatureMetricsCollector,
        gpuCollector: GpuMetricsCollector,
        fpsCollector: FpsMetricsCollector,
        pingCollector: PingMetricsCollector,
        vpnCollector: VpnStatusCollector
    ): MonitoringRepository {
        return MonitoringRepository(
            cpuCollector = cpuCollector,
            memoryCollector = memoryCollector,
            temperatureCollector = temperatureCollector,
            gpuCollector = gpuCollector,
            fpsCollector = fpsCollector,
            pingCollector = pingCollector,
            vpnCollector = vpnCollector
        )
    }
}