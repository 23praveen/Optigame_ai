package com.billingapp.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TelemetryEvent(
    @SerialName("event_type")
    val eventType: String,
    @SerialName("event_data")
    val eventData: Map<String, String>,
    @SerialName("timestamp")
    val timestamp: Long,
    @SerialName("session_id")
    val sessionId: String
)

@Serializable
data class TelemetryBatchRequest(
    @SerialName("events")
    val events: List<TelemetryEvent>,
    @SerialName("device_info")
    val deviceInfo: DeviceInfo
)

@Serializable
data class DeviceInfo(
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("os_version")
    val osVersion: String,
    @SerialName("app_version")
    val appVersion: String,
    @SerialName("device_model")
    val deviceModel: String
)

@Serializable
data class TelemetryUploadResponse(
    @SerialName("success")
    val success: Boolean,
    @SerialName("events_processed")
    val eventsProcessed: Int,
    @SerialName("message")
    val message: String? = null
)
