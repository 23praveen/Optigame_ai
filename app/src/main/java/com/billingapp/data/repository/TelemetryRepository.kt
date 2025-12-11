package com.billingapp.data.repository

import android.content.Context
import android.os.Build
import android.util.Log
import com.billingapp.BuildConfig
import com.billingapp.data.api.TelemetryApiService
import com.billingapp.data.local.dao.TelemetryEventDao
import com.billingapp.data.local.entity.TelemetryEventEntity
import com.billingapp.data.model.DeviceInfo
import com.billingapp.data.model.TelemetryBatchRequest
import com.billingapp.data.model.TelemetryEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TelemetryRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val apiService: TelemetryApiService,
    private val dao: TelemetryEventDao
) {
    private val tag = "TelemetryRepository"
    private val sessionId = UUID.randomUUID().toString()

    suspend fun logEvent(eventType: String, eventData: Map<String, String>) {
        val entity = TelemetryEventEntity(
            eventType = eventType,
            eventData = eventData,
            timestamp = System.currentTimeMillis(),
            sessionId = sessionId
        )
        dao.insertEvent(entity)
    }

    suspend fun uploadPendingEvents(): Boolean {
        return try {
            val pendingEvents = dao.getPendingEvents()
            
            if (pendingEvents.isEmpty()) {
                Log.d(tag, "No pending events to upload")
                return true
            }

            val telemetryEvents = pendingEvents.map { entity ->
                TelemetryEvent(
                    eventType = entity.eventType,
                    eventData = entity.eventData,
                    timestamp = entity.timestamp,
                    sessionId = entity.sessionId
                )
            }

            val deviceInfo = DeviceInfo(
                deviceId = getDeviceId(),
                osVersion = Build.VERSION.RELEASE,
                appVersion = BuildConfig.VERSION_NAME,
                deviceModel = "${Build.MANUFACTURER} ${Build.MODEL}"
            )

            val request = TelemetryBatchRequest(
                events = telemetryEvents,
                deviceInfo = deviceInfo
            )

            val response = apiService.uploadTelemetry(request)
            
            if (response.success) {
                val eventIds = pendingEvents.map { it.id }
                dao.markAsUploaded(eventIds, System.currentTimeMillis())
                Log.d(tag, "Uploaded ${response.eventsProcessed} events")
                
                val oneDayAgo = System.currentTimeMillis() - (24 * 60 * 60 * 1000)
                dao.deleteOldUploadedEvents(oneDayAgo)
            }
            
            response.success
        } catch (e: Exception) {
            Log.e(tag, "Failed to upload telemetry", e)
            false
        }
    }

    suspend fun getPendingEventCount(): Int {
        return dao.getPendingEventCount()
    }

    private fun getDeviceId(): String {
        val prefs = context.getSharedPreferences("device_prefs", Context.MODE_PRIVATE)
        var deviceId = prefs.getString("device_id", null)
        
        if (deviceId == null) {
            deviceId = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", deviceId).apply()
        }
        
        return deviceId
    }
}
