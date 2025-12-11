package com.billingapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.billingapp.data.local.converter.MapConverter

@Entity(tableName = "telemetry_events")
@TypeConverters(MapConverter::class)
data class TelemetryEventEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val eventType: String,
    val eventData: Map<String, String>,
    val timestamp: Long,
    val sessionId: String,
    val isUploaded: Boolean = false,
    val uploadedAt: Long? = null
)
